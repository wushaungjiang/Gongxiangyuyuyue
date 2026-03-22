package com.shiyanshiziyuan.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 耗材库存预警视图对象VO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class ConsumableWarningVO {

    /**
     * 预警ID
     */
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
     * 当前库存
     */
    private Integer currentStock;

    /**
     * 预警阈值
     */
    private Integer threshold;

    /**
     * 预警时间
     */
    private LocalDateTime warningTime;

    /**
     * 处理状态（0未处理 1已处理）
     */
    private String status;

}