
package com.shiyanshiziyuan.interceptor.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 维护计划实体类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@Entity
@Table(name = "maintenance_plan")
public class MaintenancePlanDO {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 资源类型（1实验室 2设备）
     */
    @Column(name = "resource_type", length = 1)
    private String resourceType;

    /**
     * 资源ID
     */
    @Column(name = "resource_id")
    private Long resourceId;

    /**
     * 计划名称
     */
    @Column(name = "plan_name", length = 100)
    private String planName;

    /**
     * 计划类型（daily日常 weekly周度 monthly月度 quarterly季度 yearly年度）
     */
    @Column(name = "plan_type", length = 20)
    private String planType;

    /**
     * 计划时间
     */
    @Column(name = "plan_time")
    private LocalDateTime planTime;

    /**
     * 维护内容
     */
    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    /**
     * 负责人ID
     */
    @Column(name = "manager_id")
    private Long managerId;

    /**
     * 负责人姓名
     */
    @Column(name = "manager_name", length = 50)
    private String managerName;

    /**
     * 状态（pending待执行 executing执行中 completed已完成 cancelled已取消）
     */
    @Column(name = "status", length = 20)
    private String status;

    /**
     * 创建人ID
     */
    @Column(name = "creator_id")
    private Long creatorId;

    /**
     * 创建人姓名
     */
    @Column(name = "creator_name", length = 50)
    private String creatorName;

    /**
     * 创建时间
     */
    @Column(name = "create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @Column(name = "update_time")
    private LocalDateTime updateTime;
}
