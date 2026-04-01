package com.shiyanshiziyuan.task;

import com.shiyanshiziyuan.interceptor.entity.ConsumableDO;
import com.shiyanshiziyuan.interceptor.entity.ConsumableWarningDO;
import com.shiyanshiziyuan.interceptor.entity.EquipmentMaintenanceDO;
import com.shiyanshiziyuan.interceptor.entity.UserDO;
import com.shiyanshiziyuan.repository.ConsumableRepository;
import com.shiyanshiziyuan.repository.ConsumableWarningRepository;
import com.shiyanshiziyuan.repository.EquipmentMaintenanceRepository;
import com.shiyanshiziyuan.repository.UserRepository;
import com.shiyanshiziyuan.service.NotificationService;
import com.shiyanshiziyuan.service.SystemSettingsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 维护管理和库存预警定时任务
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@Component
public class MaintenanceTask {

    @Autowired
    private ConsumableRepository consumableRepository;

    @Autowired
    private ConsumableWarningRepository warningRepository;

    @Autowired
    private EquipmentMaintenanceRepository equipmentMaintenanceRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private SystemSettingsService systemSettingsService;

    /**
     * 每 10 分钟检查一次库存预警并发送通知
     */
    @Scheduled(fixedRate = 600000)
    public void checkStockWarning() {
        log.info("开始执行库存预警检查任务...");
        
        // 获取系统设置
        boolean enableWebSocket = systemSettingsService.getBooleanValue("stock_warning.websocket_enabled", true);
        boolean enableEmail = systemSettingsService.getBooleanValue("stock_warning.email_enabled", true);
        boolean enableSms = systemSettingsService.getBooleanValue("stock_warning.sms_enabled", false);
        String notifyRoles = systemSettingsService.getValue("stock_warning.notify_roles", "ADMIN,TEACHER");
        
        // 查询所有库存低于阈值的耗材
        List<ConsumableDO> lowStockConsumables = consumableRepository.findLowStockConsumables();
        
        if (lowStockConsumables.isEmpty()) {
            log.info("未发现低库存耗材");
            return;
        }
        
        log.info("发现{}个低库存耗材", lowStockConsumables.size());
        
        // 获取需要通知的用户（管理员和教师）
        String[] roles = notifyRoles.split(",");
        List<UserDO> notifyUsers = userRepository.findByRoleIn(Arrays.asList(roles));
        
        log.info("需要通知的用户数量：{}", notifyUsers.size());
        
        // 为每个低库存耗材创建预警记录并发送通知
        for (ConsumableDO consumable : lowStockConsumables) {
            try {
                // 检查是否已存在未处理的预警记录
                List<ConsumableWarningDO> existingWarnings = warningRepository
                        .findByConsumableIdAndStatus(consumable.getId(), "0");
                
                if (existingWarnings.isEmpty()) {
                    // 创建预警记录
                    ConsumableWarningDO warning = new ConsumableWarningDO();
                    warning.setConsumableId(consumable.getId());
                    warning.setConsumableName(consumable.getConsumableName());
                    warning.setCurrentStock(consumable.getStockQuantity());
                    warning.setThreshold(consumable.getWarningThreshold());
                    warning.setUnit(consumable.getUnit());
                    warning.setWarningTime(LocalDateTime.now());
                    warning.setStatus("0"); // 未处理
                    warning.setNotificationStatus("PENDING");
                    warningRepository.save(warning);
                    
                    log.warn("耗材库存预警：{}，当前库存：{}，阈值：{}", 
                            consumable.getConsumableName(), consumable.getStockQuantity(), consumable.getWarningThreshold());
                    
                    // 确定预警级别
                    String warningLevel = determineWarningLevel(consumable.getStockQuantity(), consumable.getWarningThreshold());
                    
                    // 为每个用户发送通知
                    for (UserDO user : notifyUsers) {
                        // 检查用户是否启用了对应的通知方式
                        boolean userEnableEmail = user.getEnableStockWarningEmail() != null && user.getEnableStockWarningEmail() == 1;
                        boolean userEnableSms = user.getEnableStockWarningSms() != null && user.getEnableStockWarningSms() == 1;
                        
                        // 发送多渠道通知
                        Map<String, Object> result = notificationService.sendStockWarning(
                                user.getId(),
                                user.getUserName(),
                                user.getEmail(),
                                user.getPhone(),
                                consumable.getId(),
                                consumable.getConsumableName(),
                                consumable.getStockQuantity(),
                                consumable.getWarningThreshold(),
                                consumable.getUnit(),
                                warningLevel,
                                enableWebSocket,
                                enableEmail && userEnableEmail,
                                enableSms && userEnableSms
                        );
                        
                        if ((Boolean) result.get("success")) {
                            log.info("库存预警通知发送成功：userId={}, username={}, consumable={}",
                                    user.getId(), user.getUserName(), consumable.getConsumableName());
                        } else {
                            log.warn("库存预警通知发送失败：userId={}, username={}, consumable={}",
                                    user.getId(), user.getUserName(), consumable.getConsumableName());
                        }
                    }
                }
            } catch (Exception e) {
                log.error("处理耗材库存预警失败：consumableId={}", consumable.getId(), e);
            }
        }
        
        log.info("库存预警检查任务执行完成");
    }

    /**
     * 确定预警级别
     */
    private String determineWarningLevel(Integer currentStock, Integer threshold) {
        if (currentStock <= threshold * 0.3) {
            return "CRITICAL"; // 严重预警
        } else if (currentStock <= threshold * 0.6) {
            return "WARNING"; // 一般预警
        } else {
            return "NORMAL"; // 普通预警
        }
    }

    /**
     * 每天早上 8 点发送即将到期的维护提醒
     */
    @Scheduled(cron = "0 0 8 * * ?")
    public void sendMaintenanceReminder() {
        log.info("开始执行维护提醒任务...");
        
        LocalDate today = LocalDate.now();
        LocalDate nextWeek = today.plusDays(7);
        
        // 查询未来 7 天内需要维护的计划
        List<EquipmentMaintenanceDO> upcomingMaintenance = 
            equipmentMaintenanceRepository.findByStatusAndPlanDateBetweenOrderByPlanDateAsc(
                "PENDING", today, nextWeek);
        
        int reminderCount = 0;
        for (EquipmentMaintenanceDO maintenance : upcomingMaintenance) {
            // TODO: 发送通知给维护人员
            // 这里可以集成消息推送服务、邮件服务等
            log.info("维护提醒：设备 [{}] 需要在 [{}] 进行维护，类型：{}", 
                    maintenance.getEquipmentName(),
                    maintenance.getPlanDate(),
                    maintenance.getMaintenanceType());
            
            reminderCount++;
        }
        
        log.info("维护提醒任务完成，共发送 {} 条提醒", reminderCount);
    }

    /**
     * 每小时检查一次超期未完成的维护计划
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void checkOverdueMaintenance() {
        log.info("开始检查超期维护计划...");
        
        LocalDate today = LocalDate.now();
        
        // 查询已过期的未完成维护计划
        List<EquipmentMaintenanceDO> overdueMaintenance = 
            equipmentMaintenanceRepository.findByStatusAndPlanDateBeforeOrderByPlanDateAsc(
                "0", today);
        
        if (!overdueMaintenance.isEmpty()) {
            log.warn("发现 {} 个超期未完成的维护计划", overdueMaintenance.size());
            for (EquipmentMaintenanceDO maintenance : overdueMaintenance) {
                log.warn("超期维护：设备 [{}] - 计划日期：[{}] - 类型：{}", 
                        maintenance.getEquipmentName(),
                        maintenance.getPlanDate(),
                        maintenance.getMaintenanceType());
            }
        }
    }
}