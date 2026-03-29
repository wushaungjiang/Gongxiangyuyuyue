package com.shiyanshiziyuan.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 耗材预约响应DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class ConsumableReservationResponseDTO {

    /**
     * 预约ID
     */
    private Long id;

    /**
     * 预约人ID
     */
    private Long userId;

    /**
     * 预约人姓名
     */
    private String userName;

    /**
     * 耗材ID
     */
    private Long consumableId;

    /**
     * 耗材名称
     */
    private String consumableName;

    /**
     * 耗材编号
     */
    private String consumableCode;

    /**
     * 规格型号
     */
    private String specification;

    /**
     * 计量单位
     */
    private String unit;

    /**
     * 预约数量
     */
    private Integer quantity;

    /**
     * 所属院系ID
     */
    private Long deptId;

    /**
     * 院系名称
     */
    private String deptName;

    /**
     * 预约用途
     */
    private String purpose;

    /**
     * 预约状态（0待审批 1已通过 2已驳回 3已取消 4已完成）
     */
    private String status;

    /**
     * 预约状态名称
     */
    private String statusName;

    /**
     * 预计使用时间
     */
    private LocalDateTime expectedUseTime;

    /**
     * 实际领用时间
     */
    private LocalDateTime actualPickupTime;

    /**
     * 实际归还时间
     */
    private LocalDateTime actualReturnTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 备注
     */
    private String remark;

    /**
     * 取消原因
     */
    private String cancelReason;

    /**
     * 取消时间
     */
    private LocalDateTime cancelTime;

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
     * 审批意见
     */
    private String approvalComment;

}