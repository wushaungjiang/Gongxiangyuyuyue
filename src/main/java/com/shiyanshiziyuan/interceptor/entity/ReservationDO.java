package com.shiyanshiziyuan.interceptor.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 预约申请实体类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "t_reservation")
public class ReservationDO extends BaseEntity {

    /**
     * 预约人ID
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * 预约人姓名
     */
    @Column(name = "user_name", length = 50)
    private String userName;

    /**
     * 资源类型（1场地 2设备）
     */
    @Column(name = "resource_type", nullable = false, length = 1)
    private String resourceType;

    /**
     * 资源ID
     */
    @Column(name = "resource_id", nullable = false)
    private Long resourceId;

    /**
     * 资源名称
     */
    @Column(name = "resource_name", length = 100)
    private String resourceName;

    /**
     * 所属院系ID
     */
    @Column(name = "dept_id")
    private Long deptId;

    /**
     * 预约日期
     */
    @Column(name = "reservation_date", nullable = false)
    private LocalDate reservationDate;

    /**
     * 开始时间
     */
    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    /**
     * 预约用途
     */
    @Column(name = "purpose", length = 500)
    private String purpose;

    /**
     * 预约原因/使用目的
     */
    @Column(name = "reason", length = 500)
    private String reason;

    /**
     * 预约状态（0待审批 1已通过 2已驳回 3已取消 4已完成）
     */
    @Column(name = "status", length = 1)
    private String status;

    /**
     * 参与人数
     */
    @Column(name = "participant_count")
    private Integer participantCount;

    /**
     * 是否超时（0否 1是）
     */
    @Column(name = "is_overtime", length = 1)
    private String isOvertime;

    /**
     * 超时时间（分钟）
     */
    @Column(name = "overtime_minutes")
    private Integer overtimeMinutes;

    /**
     * 是否已确认安全须知（0否 1是）
     */
    @Column(name = "safety_confirmed", length = 1)
    private String safetyConfirmed;

    /**
     * 安全须知确认时间
     */
    @Column(name = "safety_confirm_time")
    private LocalDateTime safetyConfirmTime;

    /**
     * 取消原因
     */
    @Column(name = "cancel_reason", length = 500)
    private String cancelReason;

    /**
     * 取消时间
     */
    @Column(name = "cancel_time")
    private LocalDateTime cancelTime;

    /**
     * 取消人
     */
    @Column(name = "cancelled_by", length = 50)
    private String cancelledBy;
    
    /**
     * 取消人ID
     */
    @Column(name = "cancelled_by_id")
    private Long cancelledById;

    /**
     * 驳回原因
     */
    @Column(name = "reject_reason", length = 500)
    private String rejectReason;

    /**
     * 是否已发送提醒
     */
    @Column(name = "reminder_sent")
    private Boolean reminderSent = false;

    /**
     * 联系人
     */
    @Column(name = "contact_person", length = 50)
    private String contactPerson;

    /**
     * 联系电话
     */
    @Column(name = "contact_phone", length = 20)
    private String contactPhone;

}