package com.shiyanshiziyuan.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 使用登记查询DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class UsageRecordQueryDTO {

    /**
     * 使用人ID
     */
    private Long userId;

    /**
     * 资源类型（1场地 2设备）
     */
    private String resourceType;

    /**
     * 资源ID
     */
    private Long resourceId;

    /**
     * 开始时间（查询范围）
     */
    private LocalDateTime startTime;

    /**
     * 结束时间（查询范围）
     */
    private LocalDateTime endTime;

}