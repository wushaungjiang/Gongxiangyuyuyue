package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.dto.OvertimeReminderDTO;
import com.shiyanshiziyuan.interceptor.entity.OvertimeReminderDO;
import com.shiyanshiziyuan.repository.OvertimeReminderRepository;
import com.shiyanshiziyuan.service.OvertimeReminderService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 超时提醒Service实现
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Service
public class OvertimeReminderServiceImpl implements OvertimeReminderService {

    @Autowired
    private OvertimeReminderRepository overtimeReminderRepository;

    @Override
    @Transactional
    public void createReminder(OvertimeReminderDTO dto) {
        OvertimeReminderDO reminderDO = new OvertimeReminderDO();
        BeanUtils.copyProperties(dto, reminderDO);
        reminderDO.setIsRead("0");
        reminderDO.setStatus("0");
        overtimeReminderRepository.save(reminderDO);
    }

    @Override
    public List<OvertimeReminderDO> getUnreadReminders(Long userId) {
        return overtimeReminderRepository.findByUserIdAndIsReadOrderByReminderTimeDesc(userId, "0");
    }

    @Override
    public List<OvertimeReminderDO> getAllReminders(Long userId) {
        return overtimeReminderRepository.findByUserIdOrderByReminderTimeDesc(userId);
    }

    @Override
    @Transactional
    public void markAsRead(Long reminderId) {
        overtimeReminderRepository.findById(reminderId).ifPresent(reminder -> {
            reminder.setIsRead("1");
            overtimeReminderRepository.save(reminder);
        });
    }

    @Override
    @Transactional
    public void markAllAsRead(Long userId) {
        List<OvertimeReminderDO> reminders = overtimeReminderRepository.findByUserIdAndIsReadOrderByReminderTimeDesc(userId, "0");
        reminders.forEach(reminder -> {
            reminder.setIsRead("1");
        });
        overtimeReminderRepository.saveAll(reminders);
    }

    @Override
    public Long getUnreadCount(Long userId) {
        return overtimeReminderRepository.countByUserIdAndIsRead(userId, "0");
    }

    @Override
    @Transactional
    public void sendOvertimeReminder(Long reservationId, String reminderType) {
        // 根据预约ID获取预约信息并发送提醒
        // 这里需要注入ReservationRepository来获取预约详情
        // 简化实现，实际项目中需要完善
        OvertimeReminderDTO dto = new OvertimeReminderDTO();
        dto.setReservationId(reservationId);
        dto.setReminderType(reminderType);
        dto.setReminderContent("您的预约即将超时，请及时处理");
        createReminder(dto);
    }

    @Override
    @Transactional
    public void sendUsageOvertimeReminder(Long usageRecordId) {
        OvertimeReminderDTO dto = new OvertimeReminderDTO();
        dto.setReservationId(usageRecordId);
        dto.setReminderType("USAGE_OVERTIME");
        dto.setReminderContent("您的资源使用已超时，请尽快归还或续期");
        createReminder(dto);
    }

    @Override
    @Transactional
    public void deleteReminder(Long reminderId) {
        overtimeReminderRepository.deleteById(reminderId);
    }

    @Override
    @Transactional
    public void processExpiredReminders() {
        // 处理过期的提醒（超过30天已读提醒）
        LocalDateTime expireTime = LocalDateTime.now().minusDays(30);
        List<OvertimeReminderDO> expiredReminders = overtimeReminderRepository.findByIsReadAndCreateTimeBefore("1", expireTime);
        overtimeReminderRepository.deleteAll(expiredReminders);
    }
}