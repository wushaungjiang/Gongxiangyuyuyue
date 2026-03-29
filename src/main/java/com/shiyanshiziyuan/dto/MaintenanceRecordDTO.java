package com.shiyanshiziyuan.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 维护记录DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class MaintenanceRecordDTO {

    private Long id;

    /**
     * 关联计划ID
     */
    private Long planId;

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
     * 资源名称
     */
    private String resourceName;

    /**
     * 维护日期
     */
    private LocalDateTime maintenanceDate;

    /**
     * 维护内容
     */
    private String maintenanceContent;

    /**
     * 维护结果
     */
    private String maintenanceResult;

    /**
     * 维护费用
     */
    private BigDecimal cost;

    /**
     * 维护人ID
     */
    private Long maintainerId;

    /**
     * 维护人姓名
     */
    private String maintainerName;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}