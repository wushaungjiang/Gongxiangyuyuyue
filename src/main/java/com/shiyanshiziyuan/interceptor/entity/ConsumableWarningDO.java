package com.shiyanshiziyuan.interceptor.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 耗材库存预警记录实体类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@Entity
@Table(name = "t_consumable_warning")
public class ConsumableWarningDO {

    /**
     * 预警ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /**
     * 耗材ID
     */
    @Column(name = "consumable_id", nullable = false)
    private Long consumableId;

    /**
     * 耗材名称
     */
    @Column(name = "consumable_name", length = 100)
    private String consumableName;

    /**
     * 当前库存
     */
    @Column(name = "current_stock")
    private Integer currentStock;

    /**
     * 预警阈值
     */
    @Column(name = "threshold")
    private Integer threshold;

    /**
     * 单位
     */
    @Column(name = "unit", length = 20)
    private String unit;

    /**
     * 预警时间
     */
    @Column(name = "warning_time")
    private LocalDateTime warningTime;

    /**
     * 通知状态（PENDING-待发送, SENT-已发送, FAILED-发送失败）
     */
    @Column(name = "notification_status", length = 20)
    private String notificationStatus;

    /**
     * 处理状态（0未处理 1已处理）
     */
    @Column(name = "status", length = 1)
    private String status = "0";

    /**
     * 创建者
     */
    @Column(name = "create_by", length = 64)
    private String createBy;

    /**
     * 创建时间
     */
    @Column(name = "create_time")
    private LocalDateTime createTime;

    /**
     * 保存前设置创建时间
     */
    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        warningTime = LocalDateTime.now();
    }

}