package com.shiyanshiziyuan.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 耗材入库DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class ConsumableStockInDTO {

    /**
     * 耗材ID
     */
    private Long consumableId;

    /**
     * 入库数量
     */
    private BigDecimal quantity;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 供应商
     */
    private String supplier;

    /**
     * 入库日期
     */
    private String stockInDate;

    /**
     * 备注
     */
    private String remark;
}