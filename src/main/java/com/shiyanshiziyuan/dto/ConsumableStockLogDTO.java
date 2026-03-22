package com.shiyanshiziyuan.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 耗材库存流水DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class ConsumableStockLogDTO {

    /**
     * 流水ID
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
     * 操作类型（1入库 2出库 3领用 4归还 5损耗）
     */
    private String operationType;

    /**
     * 变更数量
     */
    private BigDecimal changeQuantity;

    /**
     * 变更前库存
     */
    private BigDecimal beforeQuantity;

    /**
     * 变更后库存
     */
    private BigDecimal afterQuantity;

    /**
     * 关联ID
     */
    private Long relatedId;

    /**
     * 操作人ID
     */
    private Long operatorId;

    /**
     * 操作人姓名
     */
    private String operatorName;

    /**
     * 备注
     */
    private String remark;
}