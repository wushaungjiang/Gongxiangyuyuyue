package com.shiyanshiziyuan.interceptor.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 维护提醒实体类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@Entity
@Table(name = "t_maintenance_reminder")
public class MaintenanceReminderDO {

    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /**
     * 维护计划ID
     */
    @Column(name = "plan_id", nullable = false)
    private Long planId;

    /**
     * 资源类型（1场地 2设备）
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
     * 计划时间
     */
    @Column(name = "plan_time")
    private LocalDateTime planTime;

    /**
     * 提醒类型（maintenance-维护提醒 warning-库存预警）
     */
    @Column(name = "reminder_type", length = 20)
    private String reminderType;

    /**
     * 提醒时间
     */
    private LocalDateTime reminderTime;

    /**
     * 提醒内容
     */
    private String reminderContent;

    /**
     * 提醒状态：pending-待发送，sent-已发送，read-已读
     */
    private String reminderStatus;

    /**
     * 接收人ID
     */
    private Long receiverId;

    /**
     * 接收人姓名
     */
    private String receiverName;

    /**
     * 发送时间
     */
    private LocalDateTime sendTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}