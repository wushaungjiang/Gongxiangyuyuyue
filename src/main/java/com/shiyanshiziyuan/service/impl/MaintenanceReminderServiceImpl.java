package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.dto.MaintenanceReminderDTO;
import com.shiyanshiziyuan.interceptor.entity.ConsumableDO;
import com.shiyanshiziyuan.interceptor.entity.EquipmentDO;
import com.shiyanshiziyuan.interceptor.entity.MaintenancePlanDO;
import com.shiyanshiziyuan.interceptor.entity.MaintenanceReminderDO;
import com.shiyanshiziyuan.interceptor.entity.UserDO;
import com.shiyanshiziyuan.repository.ConsumableRepository;
import com.shiyanshiziyuan.repository.EquipmentRepository;
import com.shiyanshiziyuan.repository.MaintenancePlanRepository;
import com.shiyanshiziyuan.repository.MaintenanceReminderRepository;
import com.shiyanshiziyuan.repository.UserRepository;
import com.shiyanshiziyuan.service.MaintenanceReminderService;
import com.shiyanshiziyuan.service.OperationLogService;
import com.shiyanshiziyuan.service.WebSocketService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 维护提醒服务实现类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Service
@RequiredArgsConstructor
public class MaintenanceReminderServiceImpl implements MaintenanceReminderService {

    private final MaintenanceReminderRepository reminderRepository;
    private final MaintenancePlanRepository planRepository;
    private final UserRepository userRepository;
    private final ConsumableRepository consumableRepository;
    private final EquipmentRepository equipmentRepository;
    private final WebSocketService webSocketService;
    private final OperationLogService operationLogService;

    @Override
    @Transactional
    public MaintenanceReminderDTO createReminder(MaintenanceReminderDTO dto) {
        MaintenanceReminderDO entity = convertToEntity(dto);
        entity.setCreateTime(LocalDateTime.now());
        entity.setUpdateTime(LocalDateTime.now());
        
        MaintenanceReminderDO saved = reminderRepository.save(entity);
        return convertToDTO(saved);
    }

    @Override
    @Transactional
    public void batchSendReminders(Long planId) {
        // 根据维护计划ID批量发送提醒
        List<MaintenanceReminderDO> reminders = reminderRepository.findByPlanIdAndReminderStatus(planId, "pending");
        
        for (MaintenanceReminderDO reminder : reminders) {
            reminder.setReminderStatus("sent");
            reminder.setSendTime(LocalDateTime.now());
            
            // 发送WebSocket通知
            webSocketService.sendSystemNotice(
                reminder.getReceiverId(),
                "维护提醒",
                reminder.getReminderContent()
            );
        }
        
        reminderRepository.saveAll(reminders);
    }

    @Override
    @Transactional
    public void confirmReminder(Long id) {
        Optional<MaintenanceReminderDO> existingOpt = reminderRepository.findById(id);
        if (existingOpt.isEmpty()) {
            throw new RuntimeException("提醒记录不存在");
        }
        
        MaintenanceReminderDO entity = existingOpt.get();
        entity.setReminderStatus("confirmed");
        reminderRepository.save(entity);
    }

    @Override
    @Transactional
    public void sendNotification(Long id) {
        sendReminder(id);
    }

    @Override
    @Transactional
    public MaintenanceReminderDTO update(MaintenanceReminderDTO dto) {
        Optional<MaintenanceReminderDO> existingOpt = reminderRepository.findById(dto.getId());
        if (existingOpt.isEmpty()) {
            throw new RuntimeException("提醒记录不存在");
        }
        
        MaintenanceReminderDO entity = existingOpt.get();
        updateEntity(entity, dto);
        entity.setUpdateTime(LocalDateTime.now());
        
        MaintenanceReminderDO saved = reminderRepository.save(entity);
        return convertToDTO(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Optional<MaintenanceReminderDO> existingOpt = reminderRepository.findById(id);
        if (existingOpt.isPresent()) {
            reminderRepository.delete(existingOpt.get());
        }
    }

    @Override
    public PageResult<MaintenanceReminderDTO> listReminders(String reminderType, String reminderStatus, Integer pageNum, Integer pageSize) {
        return list(pageNum, pageSize, reminderType, reminderStatus);
    }

    @Override
    public MaintenanceReminderDTO getById(Long id) {
        Optional<MaintenanceReminderDO> entityOpt = reminderRepository.findById(id);
        return entityOpt.map(this::convertToDTO).orElse(null);
    }

    @Override
    public PageResult<MaintenanceReminderDTO> list(Integer page, Integer size, String type, String status) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createTime"));
        
        Specification<MaintenanceReminderDO> spec = (root, query, cb) -> {
            jakarta.persistence.criteria.Predicate predicate = cb.conjunction();
            
            if (type != null && !type.isEmpty()) {
                predicate = cb.and(predicate, cb.equal(root.get("reminderType"), type));
            }
            if (status != null && !status.isEmpty()) {
                predicate = cb.and(predicate, cb.equal(root.get("reminderStatus"), status));
            }
            
            return predicate;
        };
        
        Page<MaintenanceReminderDO> pageResult = reminderRepository.findAll(spec, pageable);
        
        return new PageResult<>(
            pageResult.getContent().stream().map(this::convertToDTO).toList(),
            pageResult.getTotalElements(),
            pageResult.getTotalPages()
        );
    }

    @Override
    @Transactional
    public void sendReminder(Long id) {
        Optional<MaintenanceReminderDO> existingOpt = reminderRepository.findById(id);
        if (existingOpt.isEmpty()) {
            throw new RuntimeException("提醒记录不存在");
        }
        
        MaintenanceReminderDO entity = existingOpt.get();
        entity.setReminderStatus("sent");
        entity.setSendTime(LocalDateTime.now());
        reminderRepository.save(entity);
        
        // 发送WebSocket通知
        webSocketService.sendSystemNotice(
            entity.getReceiverId(),
            "维护提醒",
            entity.getReminderContent()
        );
    }

    @Override
    @Transactional
    public void markAsRead(Long id) {
        Optional<MaintenanceReminderDO> existingOpt = reminderRepository.findById(id);
        if (existingOpt.isEmpty()) {
            throw new RuntimeException("提醒记录不存在");
        }
        
        MaintenanceReminderDO entity = existingOpt.get();
        entity.setReminderStatus("read");
        reminderRepository.save(entity);
    }

    @Override
    @Transactional
    public void checkMaintenanceReminders() {
        // 查询即将到期的维护计划（未来7天内）
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime endDate = now.plusDays(7);
        
        List<MaintenancePlanDO> plans = planRepository.findByPlanTimeBetween(now, endDate);
        
        for (MaintenancePlanDO plan : plans) {
            // 检查是否已存在提醒
            List<MaintenanceReminderDO> existing = reminderRepository.findByPlanIdAndReminderStatus(
                plan.getId(), "pending"
            );
            
            if (existing.isEmpty()) {
                // 创建新的维护提醒
                MaintenanceReminderDO reminder = new MaintenanceReminderDO();
                reminder.setPlanId(plan.getId());
                reminder.setResourceType(plan.getResourceType());
                reminder.setResourceId(plan.getResourceId());
                reminder.setPlanTime(plan.getPlanTime());
                reminder.setReminderType("maintenance");
                reminder.setReminderTime(plan.getPlanTime().minusDays(1)); // 提前一天提醒
                reminder.setReminderContent("设备维护计划即将到期，请及时安排维护工作");
                reminder.setReminderStatus("pending");
                reminder.setCreateTime(LocalDateTime.now());
                reminder.setUpdateTime(LocalDateTime.now());
                
                // 获取资源名称
                if ("2".equals(plan.getResourceType())) {
                    Optional<EquipmentDO> equipmentOpt = equipmentRepository.findById(plan.getResourceId());
                    equipmentOpt.ifPresent(e -> reminder.setResourceName(e.getEquipmentName()));
                }
                
                reminderRepository.save(reminder);
            }
        }
    }

    @Override
    @Transactional
    public void checkStockWarnings() {
        // 查询库存低于预警阈值的耗材
        List<ConsumableDO> consumables = consumableRepository.findAll();
        
        for (ConsumableDO consumable : consumables) {
            if (consumable.getStock() != null && consumable.getWarningThreshold() != null
                && consumable.getStock() < consumable.getWarningThreshold()) {
                
                // 检查是否已存在预警
                List<MaintenanceReminderDO> existing = reminderRepository.findByResourceIdAndReminderTypeAndReminderStatus(
                    consumable.getId(), "warning", "pending"
                );
                
                if (existing.isEmpty()) {
                    // 创建库存预警
                    MaintenanceReminderDO reminder = new MaintenanceReminderDO();
                    reminder.setResourceType("3"); // 耗材
                    reminder.setResourceId(consumable.getId());
                    reminder.setResourceName(consumable.getConsumableName());
                    reminder.setReminderType("warning");
                    reminder.setReminderTime(LocalDateTime.now());
                    reminder.setReminderContent(String.format(
                        "耗材【%s】库存不足，当前库存：%d，预警阈值：%d",
                        consumable.getConsumableName(),
                        consumable.getStock(),
                        consumable.getWarningThreshold()
                    ));
                    reminder.setReminderStatus("pending");
                    reminder.setCreateTime(LocalDateTime.now());
                    reminder.setUpdateTime(LocalDateTime.now());
                    
                    reminderRepository.save(reminder);
                }
            }
        }
    }

    private MaintenanceReminderDO convertToEntity(MaintenanceReminderDTO dto) {
        MaintenanceReminderDO entity = new MaintenanceReminderDO();
        entity.setId(dto.getId());
        entity.setPlanId(dto.getPlanId());
        entity.setResourceType(dto.getResourceType());
        entity.setResourceId(dto.getResourceId());
        entity.setResourceName(dto.getResourceName());
        entity.setPlanTime(dto.getPlanTime());
        entity.setReminderType(dto.getReminderType());
        entity.setReminderTime(dto.getReminderTime());
        entity.setReminderContent(dto.getReminderContent());
        entity.setReminderStatus(dto.getReminderStatus() != null ? dto.getReminderStatus() : "pending");
        entity.setSendTime(dto.getSendTime());
        entity.setReceiverId(dto.getReceiverId());
        entity.setReceiverName(dto.getReceiverName());
        return entity;
    }

    private void updateEntity(MaintenanceReminderDO entity, MaintenanceReminderDTO dto) {
        if (dto.getPlanId() != null) entity.setPlanId(dto.getPlanId());
        if (dto.getResourceType() != null) entity.setResourceType(dto.getResourceType());
        if (dto.getResourceId() != null) entity.setResourceId(dto.getResourceId());
        if (dto.getResourceName() != null) entity.setResourceName(dto.getResourceName());
        if (dto.getPlanTime() != null) entity.setPlanTime(dto.getPlanTime());
        if (dto.getReminderType() != null) entity.setReminderType(dto.getReminderType());
        if (dto.getReminderTime() != null) entity.setReminderTime(dto.getReminderTime());
        if (dto.getReminderContent() != null) entity.setReminderContent(dto.getReminderContent());
        if (dto.getReminderStatus() != null) entity.setReminderStatus(dto.getReminderStatus());
        if (dto.getSendTime() != null) entity.setSendTime(dto.getSendTime());
        if (dto.getReceiverId() != null) entity.setReceiverId(dto.getReceiverId());
        if (dto.getReceiverName() != null) entity.setReceiverName(dto.getReceiverName());
    }

    private MaintenanceReminderDTO convertToDTO(MaintenanceReminderDO entity) {
        MaintenanceReminderDTO dto = new MaintenanceReminderDTO();
        dto.setId(entity.getId());
        dto.setPlanId(entity.getPlanId());
        dto.setResourceType(entity.getResourceType());
        dto.setResourceId(entity.getResourceId());
        dto.setResourceName(entity.getResourceName());
        dto.setPlanTime(entity.getPlanTime());
        dto.setReminderType(entity.getReminderType());
        dto.setReminderTime(entity.getReminderTime());
        dto.setReminderContent(entity.getReminderContent());
        dto.setReminderStatus(entity.getReminderStatus());
        dto.setSendTime(entity.getSendTime());
        dto.setReceiverId(entity.getReceiverId());
        dto.setReceiverName(entity.getReceiverName());
        dto.setCreateTime(entity.getCreateTime());
        dto.setUpdateTime(entity.getUpdateTime());
        return dto;
    }
}