package com.shiyanshiziyuan.interceptor.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 维护记录实体类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "t_maintenance_record")
public class MaintenanceRecordDO extends BaseEntity {

    /**
     * 关联计划ID
     */
    @Column(name = "plan_id")
    private Long planId;

    /**
     * 资源类型（1场地 2设备）
     */
    @Column(name = "resource_type", nullable = false, length = 1)
    private String resourceType;

    /**
     * 资源ID
     */
    @Column(name = "resource_id", nullable = false)
    private Long resourceId;

    /**
     * 资源名称
     */
    @Column(name = "resource_name", length = 100)
    private String resourceName;

    /**
     * 执行人ID
     */
    @Column(name = "executor_id", nullable = false)
    private Long executorId;

    /**
     * 执行人姓名
     */
    @Column(name = "executor_name", length = 50)
    private String executorName;

    /**
     * 维护开始时间
     */
    @Column(name = "start_time")
    private LocalDateTime startTime;

    /**
     * 维护结束时间
     */
    @Column(name = "end_time")
    private LocalDateTime endTime;

    /**
     * 维护结果
     */
    @Column(name = "result", length = 1000)
    private String result;

    /**
     * 维护费用
     */
    @Column(name = "cost", precision = 10, scale = 2)
    private BigDecimal cost;

}