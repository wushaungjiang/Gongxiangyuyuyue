package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.interceptor.entity.EquipmentRepairDO;
import com.shiyanshiziyuan.interceptor.entity.RepairRecordDO;
import com.shiyanshiziyuan.repository.EquipmentRepairRepository;
import com.shiyanshiziyuan.repository.RepairRecordRepository;
import com.shiyanshiziyuan.service.RepairRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 维修记录服务实现
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@Service
public class RepairRecordServiceImpl implements RepairRecordService {

    @Autowired
    private RepairRecordRepository repairRecordRepository;

    @Autowired
    private EquipmentRepairRepository equipmentRepairRepository;

    @Override
    public Page<RepairRecordDO> getRepairRecordList(Long repairId, String equipmentName, String maintainerName,
                                                      LocalDateTime startTime, LocalDateTime endTime,
                                                      Integer pageNum, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize);
        return repairRecordRepository.findByConditions(repairId, equipmentName, maintainerName, startTime, endTime, pageable);
    }

    @Override
    public RepairRecordDO getRepairRecordDetail(Long id) {
        return repairRecordRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public RepairRecordDO createRepairRecord(RepairRecordDO repairRecord) {
        repairRecord.setDelFlag("0");
        RepairRecordDO saved = repairRecordRepository.save(repairRecord);
        
        // 更新报修工单状态为已完成
        if (repairRecord.getRepairId() != null) {
            EquipmentRepairDO repair = equipmentRepairRepository.findById(repairRecord.getRepairId()).orElse(null);
            if (repair != null) {
                repair.setStatus("2"); // 已完成
                repair.setRepairContent(repairRecord.getRepairContent());
                repair.setConsumablesUsed(repairRecord.getConsumablesUsed());
                repair.setRepairEndTime(repairRecord.getRepairEndTime());
                equipmentRepairRepository.save(repair);
            }
        }
        
        return saved;
    }

    @Override
    @Transactional
    public RepairRecordDO updateRepairRecord(Long id, RepairRecordDO repairRecord) {
        RepairRecordDO existing = repairRecordRepository.findById(id).orElse(null);
        if (existing == null) {
            throw new RuntimeException("维修记录不存在");
        }
        
        existing.setMaintainerId(repairRecord.getMaintainerId());
        existing.setMaintainerName(repairRecord.getMaintainerName());
        existing.setRepairContent(repairRecord.getRepairContent());
        existing.setConsumablesUsed(repairRecord.getConsumablesUsed());
        existing.setRepairCost(repairRecord.getRepairCost());
        existing.setRepairStartTime(repairRecord.getRepairStartTime());
        existing.setRepairEndTime(repairRecord.getRepairEndTime());
        existing.setRepairResult(repairRecord.getRepairResult());
        existing.setRemark(repairRecord.getRemark());
        
        return repairRecordRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteRepairRecord(Long id) {
        RepairRecordDO record = repairRecordRepository.findById(id).orElse(null);
        if (record != null) {
            record.setDelFlag("1");
            repairRecordRepository.save(record);
        }
    }

    @Override
    public List<RepairRecordDO> getRepairHistoryByEquipment(Long equipmentId) {
        return repairRecordRepository.findByEquipmentIdOrderByRepairStartTimeDesc(equipmentId);
    }

    @Override
    public Page<RepairRecordDO> getRepairRecordsByMaintainer(Long maintainerId, Integer pageNum, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize);
        return repairRecordRepository.findByMaintainerIdOrderByRepairStartTimeDesc(maintainerId, pageable);
    }

    @Override
    public Map<String, Object> getRepairStatistics(LocalDateTime startTime, LocalDateTime endTime) {
        Map<String, Object> statistics = new HashMap<>();
        
        Long totalRepairs = repairRecordRepository.countByRepairTimeBetween(startTime, endTime);
        Double totalCost = repairRecordRepository.sumRepairCostByTimeBetween(startTime, endTime);
        
        statistics.put("totalRepairs", totalRepairs != null ? totalRepairs : 0);
        statistics.put("totalCost", totalCost != null ? totalCost : 0.0);
        statistics.put("startTime", startTime);
        statistics.put("endTime", endTime);
        
        return statistics;
    }
}