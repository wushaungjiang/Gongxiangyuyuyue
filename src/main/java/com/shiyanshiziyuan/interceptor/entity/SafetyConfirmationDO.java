package com.shiyanshiziyuan.interceptor.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 安全须知确认实体类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "t_safety_confirmation")
public class SafetyConfirmationDO extends BaseEntity {

    /**
     * 用户ID
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * 用户姓名
     */
    @Column(name = "user_name", length = 50)
    private String userName;

    /**
     * 预约ID
     */
    @Column(name = "reservation_id")
    private Long reservationId;

    /**
     * 安全须知类型（1实验室安全 2设备操作安全 3化学品安全）
     */
    @Column(name = "safety_type", length = 1)
    private String safetyType;

    /**
     * 确认时间
     */
    @Column(name = "confirm_time")
    private LocalDateTime confirmTime;
}