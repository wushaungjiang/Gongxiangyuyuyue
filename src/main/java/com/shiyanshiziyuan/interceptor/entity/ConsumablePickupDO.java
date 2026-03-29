package com.shiyanshiziyuan.interceptor.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 耗材领用登记实体类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "t_consumable_pickup")
public class ConsumablePickupDO extends BaseEntity {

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
     * 领用人ID
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * 领用人姓名
     */
    @Column(name = "user_name", length = 50)
    private String userName;

    /**
     * 领用数量
     */
    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    /**
     * 领用用途
     */
    @Column(name = "purpose", length = 500)
    private String purpose;

    /**
     * 状态（pending-待确认 confirmed-已确认 cancelled-已取消）
     */
    @Column(name = "status", length = 20)
    private String status;

    /**
     * 实际领用时间
     */
    @Column(name = "pickup_time")
    private LocalDateTime pickupTime;

    /**
     * 确认人ID
     */
    @Column(name = "confirmer_id")
    private Long confirmerId;

    /**
     * 确认人姓名
     */
    @Column(name = "confirmer_name", length = 50)
    private String confirmerName;

    /**
     * 确认时间
     */
    @Column(name = "confirm_time")
    private LocalDateTime confirmTime;

    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;

    /**
     * 删除标志（0未删除 1已删除）
     */
    @Column(name = "del_flag", length = 1)
    private String delFlag;
}