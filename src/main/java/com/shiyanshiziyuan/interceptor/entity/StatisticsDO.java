package com.shiyanshiziyuan.interceptor.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 数据统计实体类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "t_statistics")
public class StatisticsDO extends BaseEntity {

    /**
     * 统计ID（继承自BaseEntity，无需重复定义）
     */

    /**
     * 统计日期
     */
    @Column(name = "stat_date", nullable = false)
    private LocalDate statDate;

    /**
     * 统计类型（1场地 2设备 3耗材）
     */
    @Column(name = "stat_type", length = 1, nullable = false)
    private String statType;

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
     * 总预约次数
     */
    @Column(name = "total_reservations")
    private Integer totalReservations;

    /**
     * 总使用时长（小时）
     */
    @Column(name = "total_hours", precision = 10, scale = 2)
    private BigDecimal totalHours;

    /**
     * 使用人数
     */
    @Column(name = "total_users")
    private Integer totalUsers;

    /**
     * 利用率（%）
     */
    @Column(name = "utilization_rate", precision = 5, scale = 2)
    private BigDecimal utilizationRate;
}