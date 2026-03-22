package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.interceptor.entity.ReservationDO;
import com.shiyanshiziyuan.interceptor.entity.ReservationReminderDO;
import com.shiyanshiziyuan.interceptor.entity.UserDO;
import com.shiyanshiziyuan.repository.ReservationReminderRepository;
import com.shiyanshiziyuan.repository.ReservationRepository;
import com.shiyanshiziyuan.repository.UserRepository;
import com.shiyanshiziyuan.service.ReservationReminderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 预约提醒服务实现
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationReminderServiceImpl implements ReservationReminderService {

    private final ReservationReminderRepository reminderRepository;
    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public void sendUpcomingReminders() {
        // 查询未来30分钟内开始的预约
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime reminderTime = now.plusMinutes(30);
        
        List<ReservationDO> upcomingReservations = reservationRepository
                .findByStatusAndStartTimeBetween("approved", now, reminderTime);
        
        for (ReservationDO reservation : upcomingReservations) {
            try {
                sendReminder(reservation, "UPCOMING");
                reservation.setReminderSent(true);
                reservationRepository.save(reservation);
            } catch (Exception e) {
                log.error("发送预约提醒失败，预约ID：{}", reservation.getId(), e);
            }
        }
    }

    @Override
    @Transactional
    public void markTimeoutReservations() {
        LocalDateTime now = LocalDateTime.now();
        
        // 查询已结束但未完成的预约
        List<ReservationDO> timeoutReservations = reservationRepository
                .findOverdueReservations(now);
        
        for (ReservationDO reservation : timeoutReservations) {
            try {
                reservation.setStatus("TIMEOUT");
                reservationRepository.save(reservation);
                
                // 发送超时通知
                sendReminder(reservation, "TIMEOUT");
                
                log.info("预约已标记为超时，预约ID：{}", reservation.getId());
            } catch (Exception e) {
                log.error("标记预约超时失败，预约ID：{}", reservation.getId(), e);
            }
        }
    }

    @Override
    @Transactional
    public void cleanExpiredReminders() {
        // 删除30天前的已读提醒
        LocalDateTime expireTime = LocalDateTime.now().minusDays(30);
        reminderRepository.deleteByIsReadTrueAndCreateTimeBefore(expireTime);
        log.info("已清理过期提醒记录");
    }

    @Override
    @Transactional
    public void sendReminder(ReservationDO reservation, String reminderType) {
        UserDO user = userRepository.findById(reservation.getUserId())
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        ReservationReminderDO reminder = new ReservationReminderDO();
        reminder.setReservationId(reservation.getId());
        reminder.setUserId(reservation.getUserId());
        reminder.setReminderType(reminderType);
        reminder.setTitle(getReminderTitle(reminderType));
        reminder.setContent(getReminderContent(reservation, reminderType));
        reminder.setIsRead(false);
        reminder.setCreateTime(LocalDateTime.now());
        
        reminderRepository.save(reminder);
        
        // TODO: 可以集成短信、邮件、站内信等多种通知方式
        log.info("已发送预约提醒，用户：{}，类型：{}", user.getUserName(), reminderType);
    }

    private String getReminderTitle(String reminderType) {
        return switch (reminderType) {
            case "UPCOMING" -> "预约即将开始提醒";
            case "TIMEOUT" -> "预约超时通知";
            case "CANCEL" -> "预约取消通知";
            case "APPROVE" -> "预约审核通过通知";
            case "REJECT" -> "预约审核驳回通知";
            default -> "预约提醒";
        };
    }

    private String getReminderContent(ReservationDO reservation, String reminderType) {
        return switch (reminderType) {
            case "UPCOMING" -> String.format("您的预约将在30分钟内开始，请准时到达。预约时间：%s - %s",
                    reservation.getStartTime(), reservation.getEndTime());
            case "TIMEOUT" -> String.format("您的预约已超时，预约时间：%s - %s",
                    reservation.getStartTime(), reservation.getEndTime());
            case "CANCEL" -> String.format("您的预约已被取消，取消原因：%s", reservation.getCancelReason());
            case "APPROVE" -> String.format("您的预约已审核通过，预约时间：%s - %s",
                    reservation.getStartTime(), reservation.getEndTime());
            case "REJECT" -> String.format("您的预约已被驳回，驳回原因：%s", reservation.getRejectReason());
            default -> "";
        };
    }
}