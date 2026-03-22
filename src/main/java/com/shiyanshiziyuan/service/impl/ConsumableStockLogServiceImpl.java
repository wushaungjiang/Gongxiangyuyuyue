package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.dto.ConsumableStockInDTO;
import com.shiyanshiziyuan.dto.ConsumableStockLogDTO;
import com.shiyanshiziyuan.interceptor.entity.ConsumableDO;
import com.shiyanshiziyuan.interceptor.entity.ConsumableStockLogDO;
import com.shiyanshiziyuan.repository.ConsumableRepository;
import com.shiyanshiziyuan.repository.ConsumableStockLogRepository;
import com.shiyanshiziyuan.service.ConsumableStockLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 耗材库存流水Service实现
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Service
public class ConsumableStockLogServiceImpl implements ConsumableStockLogService {

    @Autowired
    private ConsumableStockLogRepository consumableStockLogRepository;

    @Autowired
    private ConsumableRepository consumableRepository;

    @Override
    @Transactional
    public void stockIn(ConsumableStockInDTO dto, Long operatorId) {
        // 更新库存
        ConsumableDO consumable = consumableRepository.findById(dto.getConsumableId())
            .orElseThrow(() -> new RuntimeException("耗材不存在"));
        
        BigDecimal beforeQuantity = BigDecimal.valueOf(consumable.getStockQuantity());
        BigDecimal changeQuantity = dto.getQuantity();
        BigDecimal afterQuantity = beforeQuantity.add(changeQuantity);
        
        consumable.setStockQuantity(afterQuantity.intValue());
        consumableRepository.save(consumable);

        // 记录流水
        ConsumableStockLogDO logDO = new ConsumableStockLogDO();
        logDO.setConsumableId(dto.getConsumableId());
        logDO.setConsumableName(consumable.getConsumableName());
        logDO.setOperationType("1"); // 入库
        logDO.setChangeQuantity(changeQuantity);
        logDO.setBeforeQuantity(beforeQuantity);
        logDO.setAfterQuantity(afterQuantity);
        logDO.setRemark(dto.getRemark());
        logDO.setOperatorId(operatorId);
        consumableStockLogRepository.save(logDO);
    }

    @Override
    @Transactional
    public void stockOut(Long consumableId, Integer quantity, Long reservationId, Long operatorId) {
        // 更新库存
        ConsumableDO consumable = consumableRepository.findById(consumableId)
            .orElseThrow(() -> new RuntimeException("耗材不存在"));
        
        if (consumable.getStockQuantity() < quantity) {
            throw new RuntimeException("库存不足");
        }
        
        BigDecimal beforeQuantity = BigDecimal.valueOf(consumable.getStockQuantity());
        BigDecimal changeQuantity = BigDecimal.valueOf(quantity);
        BigDecimal afterQuantity = beforeQuantity.subtract(changeQuantity);
        
        consumable.setStockQuantity(afterQuantity.intValue());
        consumableRepository.save(consumable);

        // 记录流水
        ConsumableStockLogDO logDO = new ConsumableStockLogDO();
        logDO.setConsumableId(consumableId);
        logDO.setConsumableName(consumable.getConsumableName());
        logDO.setOperationType("2"); // 出库
        logDO.setChangeQuantity(changeQuantity);
        logDO.setBeforeQuantity(beforeQuantity);
        logDO.setAfterQuantity(afterQuantity);
        logDO.setRelatedId(reservationId);
        logDO.setRemark("预约领用");
        logDO.setOperatorId(operatorId);
        consumableStockLogRepository.save(logDO);
    }

    @Override
    @Transactional
    public void adjustStock(Long consumableId, Integer quantity, String reason, Long operatorId) {
        // 更新库存
        ConsumableDO consumable = consumableRepository.findById(consumableId)
            .orElseThrow(() -> new RuntimeException("耗材不存在"));
        
        BigDecimal beforeQuantity = BigDecimal.valueOf(consumable.getStockQuantity());
        BigDecimal changeQuantity = BigDecimal.valueOf(quantity);
        BigDecimal afterQuantity = beforeQuantity.add(changeQuantity);
        
        if (afterQuantity.compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("调整后库存不能为负数");
        }
        
        consumable.setStockQuantity(afterQuantity.intValue());
        consumableRepository.save(consumable);

        // 记录流水
        ConsumableStockLogDO logDO = new ConsumableStockLogDO();
        logDO.setConsumableId(consumableId);
        logDO.setConsumableName(consumable.getConsumableName());
        logDO.setOperationType("3"); // 调整
        logDO.setChangeQuantity(changeQuantity);
        logDO.setBeforeQuantity(beforeQuantity);
        logDO.setAfterQuantity(afterQuantity);
        logDO.setRemark(reason);
        logDO.setOperatorId(operatorId);
        consumableStockLogRepository.save(logDO);
    }

    @Override
    public List<ConsumableStockLogDO> getLogsByConsumableId(Long consumableId) {
        return consumableStockLogRepository.findByConsumableIdOrderByCreateTimeDesc(consumableId);
    }

    @Override
    public List<ConsumableStockLogDO> getLogsByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        return consumableStockLogRepository.findByTimeRange(startTime, endTime);
    }

    @Override
    public List<ConsumableStockLogDO> getLogsByOperator(Long operatorId) {
        return consumableStockLogRepository.findByOperatorIdOrderByCreateTimeDesc(operatorId);
    }

    @Override
    public List<ConsumableStockLogDO> getLogsByConsumableAndTimeRange(Long consumableId, LocalDateTime startTime, LocalDateTime endTime) {
        return consumableStockLogRepository.findByConsumableIdAndTimeRange(
            consumableId, startTime, endTime);
    }

    @Override
    public byte[] exportStockLogs(LocalDateTime startTime, LocalDateTime endTime) {
        List<ConsumableStockLogDO> logs = getLogsByTimeRange(startTime, endTime);
        
        StringBuilder csv = new StringBuilder();
        csv.append("ID,耗材ID,耗材名称,操作类型,变更数量,变更前库存,变更后库存,操作人ID,备注\n");
        
        for (ConsumableStockLogDO log : logs) {
            csv.append(String.format("%d,%d,%s,%s,%s,%s,%s,%d,%s\n",
                log.getId(),
                log.getConsumableId(),
                log.getConsumableName() != null ? log.getConsumableName() : "",
                log.getOperationType(),
                log.getChangeQuantity() != null ? log.getChangeQuantity().toString() : "0",
                log.getBeforeQuantity() != null ? log.getBeforeQuantity().toString() : "0",
                log.getAfterQuantity() != null ? log.getAfterQuantity().toString() : "0",
                log.getOperatorId(),
                log.getRemark() != null ? log.getRemark() : ""
            ));
        }
        
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }
}