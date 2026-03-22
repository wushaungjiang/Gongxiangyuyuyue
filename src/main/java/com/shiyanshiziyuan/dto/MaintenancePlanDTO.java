package com.shiyanshiziyuan.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 维护计划DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class MaintenancePlanDTO {

    /**
     * 资源类型（1场地 2设备）
     */
    @NotBlank(message = "资源类型不能为空")
    private String resourceType;

    /**
     * 资源ID
     */
    @NotNull(message = "资源ID不能为空")
    private Long resourceId;

    /**
     * 计划名称
     */
    @NotBlank(message = "计划名称不能为空")
    private String planName;

    /**
     * 计划维护时间
     */
    @NotNull(message = "计划维护时间不能为空")
    private LocalDateTime planTime;

    /**
     * 维护范围
     */
    private String scope;

    /**
     * 维护内容
     */
    private String content;

    /**
     * 执行人ID
     */
    private Long executorId;

    /**
     * 执行人姓名
     */
    private String executorName;

}