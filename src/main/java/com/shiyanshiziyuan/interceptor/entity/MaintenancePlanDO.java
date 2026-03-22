package com.shiyanshiziyuan.interceptor.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 维护计划实体类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "t_maintenance_plan")
public class MaintenancePlanDO extends BaseEntity {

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
     * 计划名称
     */
    @Column(name = "plan_name", nullable = false, length = 100)
    private String planName;

    /**
     * 计划维护时间
     */
    @Column(name = "plan_time", nullable = false)
    private LocalDateTime planTime;

    /**
     * 维护范围
     */
    @Column(name = "scope", length = 500)
    private String scope;

    /**
     * 维护内容
     */
    @Column(name = "content", length = 1000)
    private String content;

    /**
     * 执行人ID
     */
    @Column(name = "executor_id")
    private Long executorId;

    /**
     * 执行人姓名
     */
    @Column(name = "executor_name", length = 50)
    private String executorName;

    /**
     * 状态（0待执行 1执行中 2已完成 3已取消）
     */
    @Column(name = "status", length = 1)
    private String status;

}