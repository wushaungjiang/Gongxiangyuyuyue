package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.dto.ConsumableStockInDTO;
import com.shiyanshiziyuan.dto.ConsumableStockLogDTO;
import com.shiyanshiziyuan.interceptor.entity.ConsumableStockLogDO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 耗材库存流水Service
 * 
 * @author deqi1
 * @since 2024-01-01
 */
public interface ConsumableStockLogService {

    /**
     * 入库操作
     */
    void stockIn(ConsumableStockInDTO dto, Long operatorId);

    /**
     * 出库操作
     */
    void stockOut(Long consumableId, Integer quantity, Long reservationId, Long operatorId);

    /**
     * 库存调整
     */
    void adjustStock(Long consumableId, Integer quantity, String reason, Long operatorId);

    /**
     * 获取耗材库存流水
     */
    List<ConsumableStockLogDO> getLogsByConsumableId(Long consumableId);

    /**
     * 获取指定时间范围的流水
     */
    List<ConsumableStockLogDO> getLogsByTimeRange(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 获取操作人的流水
     */
    List<ConsumableStockLogDO> getLogsByOperator(Long operatorId);

    /**
     * 获取耗材在指定时间范围的流水
     */
    List<ConsumableStockLogDO> getLogsByConsumableAndTimeRange(Long consumableId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 导出库存流水
     */
    byte[] exportStockLogs(LocalDateTime startTime, LocalDateTime endTime);
}