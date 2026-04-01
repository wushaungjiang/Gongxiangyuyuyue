package com.shiyanshiziyuan.interceptor.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 通知日志实体类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "t_notification_log")
public class NotificationLogDO extends BaseEntity {

    /**
     * 日志ID（继承自BaseEntity，无需重复定义）
     */

    /**
     * 接收用户ID
     */
    @Column(name = "user_id")
    private Long userId;

    /**
     * 接收用户名
     */
    @Column(name = "user_name", length = 50)
    private String userName;

    /**
     * 通知类型（SYSTEM-系统通知, RESERVATION-预约通知, REMINDER-提醒通知等）
     */
    @Column(name = "type", length = 50)
    private String type;

    /**
     * 通知渠道（IN_APP-站内通知, EMAIL-邮件, SMS-短信, WEBSOCKET-WebSocket）
     */
    @Column(name = "channel", length = 20)
    private String channel;

    /**
     * 通知标题
     */
    @Column(name = "title", length = 200)
    private String title;

    /**
     * 通知内容
     */
    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    /**
     * 接收者（邮箱或手机号）
     */
    @Column(name = "receiver", length = 100)
    private String receiver;

    /**
     * 发送状态（PENDING-待发送, SENT-已发送, FAILED-发送失败）
     */
    @Column(name = "status", length = 20)
    private String status;

    /**
     * 发送时间
     */
    @Column(name = "send_time")
    private LocalDateTime sendTime;

    /**
     * 是否已读（0-未读，1-已读）
     */
    @Column(name = "is_read")
    private Integer isRead;

    /**
     * 阅读时间
     */
    @Column(name = "read_time")
    private LocalDateTime readTime;

    /**
     * 错误信息
     */
    @Column(name = "error_message", length = 500)
    private String errorMessage;
}