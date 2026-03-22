package com.shiyanshiziyuan.interceptor.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 违规记录实体类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "t_violation_record")
public class ViolationRecordDO extends BaseEntity {

    /**
     * 用户ID
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * 用户类型（1学生 2教师）
     */
    @Column(name = "user_type", length = 1)
    private String userType;

    /**
     * 用户姓名
     */
    @Column(name = "user_name", length = 50)
    private String userName;

    /**
     * 资源类型（1场地 2设备 3耗材）
     */
    @Column(name = "resource_type", length = 1)
    private String resourceType;

    /**
     * 资源ID
     */
    @Column(name = "resource_id")
    private Long resourceId;

    /**
     * 资源名称
     */
    @Column(name = "resource_name", length = 100)
    private String resourceName;

    /**
     * 违规类型（1超时使用 2设备损坏 3未按规定使用 4其他）
     */
    @Column(name = "violation_type", length = 1, nullable = false)
    private String violationType;

    /**
     * 违规描述
     */
    @Column(name = "violation_desc", length = 500)
    private String violationDesc;

    /**
     * 处罚类型（1警告 2限制预约 3禁止使用）
     */
    @Column(name = "penalty_type", length = 1)
    private String penaltyType;

    /**
     * 处罚天数
     */
    @Column(name = "penalty_days")
    private Integer penaltyDays;

    /**
     * 处罚分数
     */
    @Column(name = "penalty_score")
    private Integer penaltyScore;

    /**
     * 处罚截止日期
     */
    @Column(name = "penalty_end_date")
    private LocalDate penaltyEndDate;

    /**
     * 处理人ID
     */
    @Column(name = "handler_id")
    private Long handlerId;

    /**
     * 处理人姓名
     */
    @Column(name = "handler_name", length = 50)
    private String handlerName;

    /**
     * 状态（0待处理 1已处理）
     */
    @Column(name = "status", length = 1)
    private String status;

    /**
     * 删除标志（0未删除 1已删除）
     */
    @Column(name = "del_flag", length = 1)
    private String delFlag;
}