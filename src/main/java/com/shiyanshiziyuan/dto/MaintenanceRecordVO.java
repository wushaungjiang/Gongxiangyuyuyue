package com.shiyanshiziyuan.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 维护记录VO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class MaintenanceRecordVO {

    /**
     * 记录ID
     */
    private Long id;

    /**
     * 关联计划ID
     */
    private Long planId;

    /**
     * 资源类型（1场地 2设备）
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

    /**
     * 执行人ID
     */
    private Long executorId;

    /**
     * 执行人姓名
     */
    private String executorName;

    /**
     * 维护开始时间
     */
    private LocalDateTime startTime;

    /**
     * 维护结束时间
     */
    private LocalDateTime endTime;

    /**
     * 维护结果
     */
    private String result;

    /**
     * 维护费用
     */
    private BigDecimal cost;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

}