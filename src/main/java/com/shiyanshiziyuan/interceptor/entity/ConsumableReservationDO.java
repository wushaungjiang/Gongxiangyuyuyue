package com.shiyanshiziyuan.interceptor.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 耗材预约实体类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "t_consumable_reservation")
public class ConsumableReservationDO extends BaseEntity {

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
     * 耗材ID
     */
    @Column(name = "consumable_id", nullable = false)
    private Long consumableId;

    /**
     * 耗材名称
     */
    @Column(name = "consumable_name", length = 100)
    private String consumableName;

    /**
     * 预约数量
     */
    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    /**
     * 所属院系ID
     */
    @Column(name = "dept_id")
    private Long deptId;

    /**
     * 预约用途
     */
    @Column(name = "purpose", length = 500)
    private String purpose;

    /**
     * 预约状态（0待审批 1已通过 2已驳回 3已取消 4已完成）
     */
    @Column(name = "status", length = 1)
    private String status;

    /**
     * 预计使用时间
     */
    @Column(name = "expected_use_time")
    private LocalDateTime expectedUseTime;

    /**
     * 实际领用时间
     */
    @Column(name = "actual_pickup_time")
    private LocalDateTime actualPickupTime;

    /**
     * 实际归还时间
     */
    @Column(name = "actual_return_time")
    private LocalDateTime actualReturnTime;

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
     * 审批人ID
     */
    @Column(name = "approver_id")
    private Long approverId;

    /**
     * 审批人姓名
     */
    @Column(name = "approver_name", length = 50)
    private String approverName;

    /**
     * 审批时间
     */
    @Column(name = "approval_time")
    private LocalDateTime approvalTime;

    /**
     * 审批意见
     */
    @Column(name = "approval_comment", length = 500)
    private String approvalComment;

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
     * 是否已发送提醒
     */
    @Column(name = "reminder_sent")
    private Boolean reminderSent = false;

}