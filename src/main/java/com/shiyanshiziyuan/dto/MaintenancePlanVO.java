package com.shiyanshiziyuan.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 维护计划VO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class MaintenancePlanVO {

    /**
     * 计划ID
     */
    private Long id;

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
     * 计划名称
     */
    private String planName;

    /**
     * 计划维护时间
     */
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

    /**
     * 状态（0待执行 1执行中 2已完成 3已取消）
     */
    private String status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

}