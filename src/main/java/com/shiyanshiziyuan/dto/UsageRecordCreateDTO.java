package com.shiyanshiziyuan.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 使用登记创建DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class UsageRecordCreateDTO {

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
     * 使用开始时间
     */
    private LocalDateTime startTime;

    /**
     * 使用结束时间
     */
    private LocalDateTime endTime;

    /**
     * 使用内容
     */
    @NotBlank(message = "使用内容不能为空")
    private String usageContent;

}