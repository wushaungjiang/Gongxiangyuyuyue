package com.shiyanshiziyuan.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 耗材领用登记DTO
 * 用于记录耗材的领用申请与确认
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class ConsumablePickupDTO {

    private Long id;

    /**
     * 耗材ID
     */
    private Long consumableId;

    /**
     * 耗材名称
     */
    private String consumableName;

    /**
     * 领用人ID
     */
    private Long userId;

    /**
     * 领用人姓名
     */
    private String userName;

    /**
     * 领用数量
     */
    private Integer quantity;

    /**
     * 领用用途
     */
    private String purpose;

    /**
     * 状态
     */
    private String status;

    /**
     * 实际领用时间
     */
    private LocalDateTime pickupTime;

    /**
     * 确认人ID
     */
    private Long confirmerId;

    /**
     * 确认人姓名
     */
    private String confirmerName;

    /**
     * 确认时间
     */
    private LocalDateTime confirmTime;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}