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

    private Long id;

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
     * 计划类型（daily日常 weekly周度 monthly月度 quarterly季度 yearly年度）
     */
    private String planType;

    /**
     * 计划维护时间
     */
    @NotNull(message = "计划维护时间不能为空")
    private LocalDateTime planTime;

    /**
     * 维护内容
     */
    private String content;

    /**
     * 负责人ID
     */
    private Long managerId;

    /**
     * 负责人姓名
     */
    private String managerName;

    /**
     * 状态（pending待执行 executing执行中 completed已完成 cancelled已取消）
     */
    private String status;

    /**
     * 创建人ID
     */
    private Long creatorId;

    /**
     * 创建人姓名
     */
    private String creatorName;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}