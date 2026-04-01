package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.dto.ReminderMessageDTO;

/**
 * 通知服务接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
public interface NotificationService {
    
    /**
     * 发送通知给指定用户
     */
    void sendNotification(Long userId, String title, String content, String type);
    
    /**
     * 发送提醒给指定用户
     */
    void sendReminder(Long userId, ReminderMessageDTO reminder);
    
    /**
     * 发送系统公告给所有用户
     */
    void sendAnnouncement(String title, String content);
    
    /**
     * 获取在线用户数
     */
    int getOnlineUserCount();
    
    /**
     * 判断用户是否在线
     */
    boolean isUserOnline(Long userId);

    /**
     * 发送站内通知
     */
    void sendInAppNotification(Long userId, String title, String content, String type);

    /**
     * 发送邮件通知
     */
    void sendEmailNotification(String email, String title, String content);

    /**
     * 判断邮件通知是否启用
     */
    boolean isEmailEnabled();

    /**
     * 发送库存预警通知
     *
     * @param userId 用户ID
     * @param userName 用户名
     * @param email 邮箱
     * @param phone 手机号
     * @param consumableId 耗材ID
     * @param consumableName 耗材名称
     * @param currentStock 当前库存
     * @param threshold 预警阈值
     * @param unit 单位
     * @param warningLevel 预警级别
     * @param enableWebSocket 是否启用WebSocket通知
     * @param enableEmail 是否启用邮件通知
     * @param enableSms 是否启用短信通知
     * @return 发送结果
     */
    java.util.Map<String, Object> sendStockWarning(Long userId, String userName, String email, String phone,
            Long consumableId, String consumableName, Integer currentStock, Integer threshold,
            String unit, String warningLevel, boolean enableWebSocket, boolean enableEmail, boolean enableSms);
}