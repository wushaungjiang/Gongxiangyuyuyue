package com.shiyanshiziyuan.interceptor.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 实验室使用登记实体类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "t_usage_record")
public class UsageRecordDO extends BaseEntity {

    /**
     * 使用人ID
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * 使用人姓名
     */
    @Column(name = "user_name", length = 50)
    private String userName;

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
     * 使用开始时间
     */
    @Column(name = "start_time")
    private java.time.LocalDateTime startTime;

    /**
     * 使用结束时间
     */
    @Column(name = "end_time")
    private java.time.LocalDateTime endTime;

    /**
     * 使用内容
     */
    @Column(name = "usage_content", length = 1000)
    private String usageContent;

    /**
     * 状态（ACTIVE-进行中, COMPLETED-已完成, CANCELLED-已取消）
     */
    @Column(name = "status", length = 20)
    private String status = "ACTIVE";

    /**
     * 是否已归档
     */
    @Column(name = "is_archived")
    private Boolean archived = false;

    /**
     * 归档时间
     */
    @Column(name = "archive_time")
    private java.time.LocalDateTime archiveTime;

}