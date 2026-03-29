package com.shiyanshiziyuan.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 创建违规记录DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class ViolationCreateDTO {
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    private String userName;

    private String userType;

    /**
     * 资源类型: lab, equipment, consumable
     */
    private String resourceType;

    /**
     * 资源ID
     */
    private Long resourceId;

    /**
     * 资源名称
     */
    private String resourceName;

    @NotBlank(message = "违规类型不能为空")
    private String violationType;

    @NotBlank(message = "违规描述不能为空")
    private String violationDesc;

    /**
     * 处罚类型: warning, ban, score
     */
    private String penaltyType;

    /**
     * 禁用天数
     */
    private Integer penaltyDays;

    /**
     * 扣分分数
     */
    private Integer penaltyScore;
}