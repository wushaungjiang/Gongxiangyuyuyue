package com.shiyanshiziyuan.interceptor.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 耗材库存流水实体类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "t_consumable_stock_log")
public class ConsumableStockLogDO extends BaseEntity {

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
     * 操作类型（1入库 2出库 3领用 4归还 5损耗）
     */
    @Column(name = "operation_type", length = 1)
    private String operationType;

    /**
     * 变更数量
     */
    @Column(name = "change_quantity", precision = 10, scale = 2)
    private BigDecimal changeQuantity;

    /**
     * 变更前库存
     */
    @Column(name = "before_quantity", precision = 10, scale = 2)
    private BigDecimal beforeQuantity;

    /**
     * 变更后库存
     */
    @Column(name = "after_quantity", precision = 10, scale = 2)
    private BigDecimal afterQuantity;

    /**
     * 关联ID（预约ID、入库单ID等）
     */
    @Column(name = "related_id")
    private Long relatedId;

    /**
     * 操作人ID
     */
    @Column(name = "operator_id")
    private Long operatorId;

    /**
     * 操作人姓名
     */
    @Column(name = "operator_name", length = 50)
    private String operatorName;

    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;
}