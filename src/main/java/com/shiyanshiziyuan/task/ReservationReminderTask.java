package com.shiyanshiziyuan.task;

import com.shiyanshiziyuan.dto.ReminderMessageDTO;
import com.shiyanshiziyuan.interceptor.entity.ConsumableReservationDO;
import com.shiyanshiziyuan.interceptor.entity.ReservationDO;
import com.shiyanshiziyuan.repository.ConsumableReservationRepository;
import com.shiyanshiziyuan.repository.ReservationRepository;
import com.shiyanshiziyuan.service.WebSocketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * 预约提醒定时任务
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ReservationReminderTask {
    
    private final ReservationRepository reservationRepository;
    private final ConsumableReservationRepository consumableReservationRepository;
    private final WebSocketService webSocketService;
    
    /**
     * 每5分钟检查即将开始的预约
     */
    @Scheduled(cron = "0 */5 * * * ?")
    public void checkUpcomingReservations() {
        log.info("检查即将开始的预约...");
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime reminderTime = now.plusMinutes(30); // 提前30分钟提醒
        
        // 检查场地和设备预约
        checkUpcomingReservations(now, reminderTime);
        
        // 检查耗材预约
        checkUpcomingConsumableReservations(now, reminderTime);
    }
    
    /**
     * 每10分钟检查超时的预约
     */
    @Scheduled(cron = "0 */10 * * * ?")
    public void checkOverdueReservations() {
        log.info("检查超时预约...");
        
        LocalDateTime now = LocalDateTime.now();
        
        // 检查超时的场地和设备预约
        checkOverdueReservations(now);
    }
    
    /**
     * 每天早上8点发送当日预约提醒
     */
    @Scheduled(cron = "0 0 8 * * ?")
    public void sendDailyReminder() {
        log.info("发送当日预约提醒...");
        
        LocalDateTime startOfDay = LocalDateTime.now().truncatedTo(ChronoUnit.DAYS);
        LocalDateTime endOfDay = startOfDay.plusDays(1);
        
        // 发送当日场地和设备预约提醒
        sendDailyReminders(startOfDay, endOfDay);
    }
    
    private void checkUpcomingReservations(LocalDateTime now, LocalDateTime reminderTime) {
        // 查询即将开始且未提醒过的场地和设备预约
        List<ReservationDO> reservations = reservationRepository
                .findByStatusAndStartTimeBetween("1", now, reminderTime);
        
        for (ReservationDO reservation : reservations) {
            try {
                String resourceType = "1".equals(reservation.getResourceType()) ? "场地" : "设备";
                String type = "1".equals(reservation.getResourceType()) ? "VENUE" : "EQUIPMENT";
                
                ReminderMessageDTO message = ReminderMessageDTO.builder()
                        .type("UPCOMING")
                        .message(resourceType + "预约即将开始")
                        .reservationId(reservation.getId())
                        .reservationType(type)
                        .createTime(now)
                        .build();
                
                webSocketService.sendToUser(reservation.getUserId(), message);
                
                log.info("已发送{}预约提醒: userId={}, reservationId={}", 
                        resourceType, reservation.getUserId(), reservation.getId());
            } catch (Exception e) {
                log.error("发送预约提醒失败: reservationId={}", reservation.getId(), e);
            }
        }
    }
    
    private void checkUpcomingConsumableReservations(LocalDateTime now, LocalDateTime reminderTime) {
        List<ConsumableReservationDO> reservations = consumableReservationRepository
                .findAllByStatus("1"); // 已通过状态
        
        for (ConsumableReservationDO reservation : reservations) {
            try {
                ReminderMessageDTO message = ReminderMessageDTO.builder()
                        .type("UPCOMING")
                        .message("耗材预约已审批通过")
                        .reservationId(reservation.getId())
                        .reservationType("CONSUMABLE")
                        .createTime(now)
                        .build();
                
                webSocketService.sendToUser(reservation.getUserId(), message);
                
                log.info("已发送耗材预约提醒: userId={}, reservationId={}", 
                        reservation.getUserId(), reservation.getId());
            } catch (Exception e) {
                log.error("发送耗材预约提醒失败: reservationId={}", reservation.getId(), e);
            }
        }
    }
    
    private void checkOverdueReservations(LocalDateTime now) {
        // 查询已超时未结束的场地和设备预约（状态为使用中）
        List<ReservationDO> reservations = reservationRepository
                .findAllByStatus("5"); // 使用中状态
        
        for (ReservationDO reservation : reservations) {
            if (reservation.getEndTime().isBefore(now)) {
                try {
                    String resourceType = "1".equals(reservation.getResourceType()) ? "场地" : "设备";
                    String type = "1".equals(reservation.getResourceType()) ? "VENUE" : "EQUIPMENT";
                    
                    // 发送超时提醒
                    ReminderMessageDTO message = ReminderMessageDTO.builder()
                            .type("OVERDUE")
                            .message(resourceType + "使用超时提醒")
                            .reservationId(reservation.getId())
                            .reservationType(type)
                            .createTime(now)
                            .build();
                    
                    webSocketService.sendToUser(reservation.getUserId(), message);
                    
                    log.info("已发送{}超时提醒: userId={}, reservationId={}", 
                            resourceType, reservation.getUserId(), reservation.getId());
                } catch (Exception e) {
                    log.error("发送超时提醒失败: reservationId={}", reservation.getId(), e);
                }
            }
        }
    }
    
    private void sendDailyReminders(LocalDateTime startOfDay, LocalDateTime endOfDay) {
        // 查询当日的场地和设备预约
        List<ReservationDO> reservations = reservationRepository
                .findByStatusAndStartTimeBetween("1", startOfDay, endOfDay);
        
        for (ReservationDO reservation : reservations) {
            try {
                String resourceType = "1".equals(reservation.getResourceType()) ? "场地" : "设备";
                String type = "1".equals(reservation.getResourceType()) ? "VENUE" : "EQUIPMENT";
                
                ReminderMessageDTO message = ReminderMessageDTO.builder()
                        .type("DAILY")
                        .message("今日" + resourceType + "预约提醒")
                        .reservationId(reservation.getId())
                        .reservationType(type)
                        .createTime(LocalDateTime.now())
                        .build();
                
                webSocketService.sendToUser(reservation.getUserId(), message);
            } catch (Exception e) {
                log.error("发送每日预约提醒失败: reservationId={}", reservation.getId(), e);
            }
        }
    }
}