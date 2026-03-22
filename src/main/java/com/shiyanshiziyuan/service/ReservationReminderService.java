package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.interceptor.entity.ReservationDO;

/**
 * 预约提醒服务接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
public interface ReservationReminderService {

    /**
     * 发送即将开始的预约提醒
     */
    void sendUpcomingReminders();

    /**
     * 标记超时预约
     */
    void markTimeoutReservations();

    /**
     * 清理过期提醒
     */
    void cleanExpiredReminders();

    /**
     * 发送提醒
     * 
     * @param reservation 预约信息
     * @param reminderType 提醒类型
     */
    void sendReminder(ReservationDO reservation, String reminderType);
}