package com.shiyanshiziyuan.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 耗材预约请求DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class ConsumableReservationRequestDTO {

    /**
     * 耗材ID
     */
    private Long consumableId;

    /**
     * 预约数量
     */
    private Integer quantity;

    /**
     * 预约用途
     */
    private String purpose;

    /**
     * 预计使用时间
     */
    private LocalDateTime expectedUseTime;

    /**
     * 备注
     */
    private String remark;

}