package com.shiyanshiziyuan.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 审批DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class ApprovalDTO {

    /**
     * 预约ID
     */
    @NotNull(message = "预约ID不能为空")
    private Long reservationId;

    /**
     * 审批结果（1通过 2驳回）
     */
    @NotBlank(message = "审批结果不能为空")
    private String status;

    /**
     * 审批批注
     */
    private String comment;

}