package com.shiyanshiziyuan.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 批量审批DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class BatchApprovalDTO {

    /**
     * 预约ID列表
     */
    @NotEmpty(message = "预约ID列表不能为空")
    private List<Long> reservationIds;

    /**
     * 审批结果（1通过 2驳回）
     */
    @NotNull(message = "审批结果不能为空")
    private String status;

    /**
     * 审批批注
     */
    private String comment;

}