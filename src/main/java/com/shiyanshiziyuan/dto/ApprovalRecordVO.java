package com.shiyanshiziyuan.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 审批记录VO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class ApprovalRecordVO {

    /**
     * 审批ID
     */
    private Long id;

    /**
     * 预约申请ID
     */
    private Long reservationId;

    /**
     * 审批人ID
     */
    private Long approverId;

    /**
     * 审批人姓名
     */
    private String approverName;

    /**
     * 审批时间
     */
    private LocalDateTime approvalTime;

    /**
     * 审批结果（1通过 2驳回）
     */
    private String status;

    /**
     * 审批结果描述
     */
    private String statusDesc;

    /**
     * 审批批注
     */
    private String comment;

    /**
     * 资源名称
     */
    private String resourceName;

    /**
     * 预约人
     */
    private String userName;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * 预约原因
     */
    private String purpose;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

}