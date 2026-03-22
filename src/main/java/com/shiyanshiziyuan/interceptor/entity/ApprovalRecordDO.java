package com.shiyanshiziyuan.interceptor.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 预约审批记录实体类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "t_approval_record")
public class ApprovalRecordDO extends BaseEntity {

    /**
     * 预约申请ID
     */
    @Column(name = "reservation_id", nullable = false)
    private Long reservationId;

    /**
     * 审批人ID
     */
    @Column(name = "approver_id", nullable = false)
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
     * 审批结果（1通过 2驳回）
     */
    @Column(name = "status", nullable = false, length = 1)
    private String status;

    /**
     * 审批批注
     */
    @Column(name = "comment", length = 500)
    private String comment;

}