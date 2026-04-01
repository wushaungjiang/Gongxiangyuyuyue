package com.shiyanshiziyuan.dto;

import lombok.Data;

/**
 * 通知数据传输对象
 */
@Data
public class NotificationDTO {
    
    /**
     * 通知 ID
     */
    private Long id;
    
    /**
     * 通知类型：STOCK_WARNING, RESERVATION_REMINDER, APPROVAL_RESULT, MAINTENANCE_REMINDER, SYSTEM
     */
    private String type;
    
    /**
     * 通知渠道：IN_APP, EMAIL, SMS, WEBSOCKET
     */
    private String channel;
    
    /**
     * 接收人 ID
     */
    private Long receiverId;
    
    /**
     * 接收人（邮箱/手机号）
     */
    private String receiver;
    
    /**
     * 通知标题
     */
    private String title;
    
    /**
     * 通知内容
     */
    private String content;
    
    /**
     * 发送状态：SENDING, SUCCESS, FAILED
     */
    private String status;
    
    /**
     * 发送时间
     */
    private java.time.LocalDateTime sendTime;
    
    /**
     * 阅读时间
     */
    private java.time.LocalDateTime readTime;
    
    /**
     * 失败原因
     */
    private String errorMessage;
    
    /**
     * 重试次数
     */
    private Integer retryCount;
}
