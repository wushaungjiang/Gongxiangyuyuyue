package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.interceptor.entity.RepairRecordDO;
import org.springframework.data.domain.Page;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 维修记录服务接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
public interface RepairRecordService {

    /**
     * 获取维修记录列表
     */
    Page<RepairRecordDO> getRepairRecordList(Long repairId, String equipmentName, String maintainerName,
                                               LocalDateTime startTime, LocalDateTime endTime,
                                               Integer pageNum, Integer pageSize);

    /**
     * 获取维修记录详情
     */
    RepairRecordDO getRepairRecordDetail(Long id);

    /**
     * 创建维修记录
     */
    RepairRecordDO createRepairRecord(RepairRecordDO repairRecord);

    /**
     * 更新维修记录
     */
    RepairRecordDO updateRepairRecord(Long id, RepairRecordDO repairRecord);

    /**
     * 删除维修记录
     */
    void deleteRepairRecord(Long id);

    /**
     * 根据设备ID获取维修历史
     */
    List<RepairRecordDO> getRepairHistoryByEquipment(Long equipmentId);

    /**
     * 根据维修人员获取维修记录
     */
    Page<RepairRecordDO> getRepairRecordsByMaintainer(Long maintainerId, Integer pageNum, Integer pageSize);

    /**
     * 获取维修统计数据
     */
    Map<String, Object> getRepairStatistics(LocalDateTime startTime, LocalDateTime endTime);
}