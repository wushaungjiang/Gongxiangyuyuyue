package com.shiyanshiziyuan.interceptor.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 超时提醒实体类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "t_overtime_reminder")
public class OvertimeReminderDO extends BaseEntity {

    /**
     * 预约ID
     */
    @Column(name = "reservation_id", nullable = false)
    private Long reservationId;

    /**
     * 用户ID
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * 用户姓名
     */
    @Column(name = "user_name", length = 50)
    private String userName;

    /**
     * 资源类型（1场地 2设备 3耗材）
     */
    @Column(name = "resource_type", length = 1)
    private String resourceType;

    /**
     * 资源ID
     */
    @Column(name = "resource_id")
    private Long resourceId;

    /**
     * 资源名称
     */
    @Column(name = "resource_name", length = 100)
    private String resourceName;

    /**
     * 提醒类型（1即将到期 2已超时）
     */
    @Column(name = "reminder_type", length = 1)
    private String reminderType;

    /**
     * 提醒内容
     */
    @Column(name = "reminder_content", length = 500)
    private String reminderContent;

    /**
     * 提醒时间
     */
    @Column(name = "reminder_time")
    private LocalDateTime reminderTime;

    /**
     * 是否已读（0未读 1已读）
     */
    @Column(name = "is_read", length = 1)
    private String isRead;

    /**
     * 阅读时间
     */
    @Column(name = "read_time")
    private LocalDateTime readTime;

    /**
     * 状态（0有效 1已处理）
     */
    @Column(name = "status", length = 1)
    private String status;
}
