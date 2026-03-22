package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.dto.OvertimeReminderDTO;
import com.shiyanshiziyuan.interceptor.entity.OvertimeReminderDO;

import java.util.List;

/**
 * 超时提醒Service
 * 
 * @author deqi1
 * @since 2024-01-01
 */
public interface OvertimeReminderService {

    /**
     * 创建超时提醒
     */
    void createReminder(OvertimeReminderDTO dto);

    /**
     * 获取用户未读提醒
     */
    List<OvertimeReminderDO> getUnreadReminders(Long userId);

    /**
     * 获取用户所有提醒
     */
    List<OvertimeReminderDO> getAllReminders(Long userId);

    /**
     * 标记提醒为已读
     */
    void markAsRead(Long reminderId);

    /**
     * 标记所有提醒为已读
     */
    void markAllAsRead(Long userId);

    /**
     * 获取未读提醒数量
     */
    Long getUnreadCount(Long userId);

    /**
     * 发送预约超时提醒
     */
    void sendOvertimeReminder(Long reservationId, String reminderType);

    /**
     * 发送使用超时提醒
     */
    void sendUsageOvertimeReminder(Long usageRecordId);

    /**
     * 删除提醒
     */
    void deleteReminder(Long reminderId);

    /**
     * 处理过期提醒
     */
    void processExpiredReminders();
}