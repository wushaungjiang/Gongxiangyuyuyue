package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.dto.EquipmentMaintenanceDTO;
import com.shiyanshiziyuan.interceptor.entity.EquipmentMaintenanceDO;

import java.time.LocalDate;
import java.util.List;

/**
 * 设备维护Service
 * 
 * @author deqi1
 * @since 2024-01-01
 */
public interface EquipmentMaintenanceService {

    /**
     * 创建维护计划
     */
    EquipmentMaintenanceDO createMaintenancePlan(EquipmentMaintenanceDTO dto);

    /**
     * 更新维护计划
     */
    EquipmentMaintenanceDO updateMaintenancePlan(Long id, EquipmentMaintenanceDTO dto);

    /**
     * 删除维护计划
     */
    void deleteMaintenancePlan(Long id);

    /**
     * 完成维护
     */
    void completeMaintenance(Long id, String result, Long maintainerId);

    /**
     * 获取设备的维护记录
     */
    List<EquipmentMaintenanceDO> getMaintenanceByEquipmentId(Long equipmentId);

    /**
     * 获取待维护列表
     */
    List<EquipmentMaintenanceDO> getPendingMaintenance();

    /**
     * 获取即将到期的维护（7天内）
     */
    List<EquipmentMaintenanceDO> getUpcomingMaintenance();

    /**
     * 获取维护详情
     */
    EquipmentMaintenanceDO getMaintenanceById(Long id);

    /**
     * 获取指定日期范围内的维护计划
     */
    List<EquipmentMaintenanceDO> getMaintenanceByDateRange(LocalDate startDate, LocalDate endDate);

    /**
     * 发送维护提醒
     */
    void sendMaintenanceReminder();

    /**
     * 获取维护人的维护任务
     */
    List<EquipmentMaintenanceDO> getMaintenanceByMaintainer(Long maintainerId);

    /**
     * 记录维护详情（维修内容、更换耗材等）
     */
    EquipmentMaintenanceDO recordMaintenanceDetail(Long id, EquipmentMaintenanceDTO dto);

    /**
     * 执行维护记录（临时维护需求）
     */
    EquipmentMaintenanceDO executeMaintenance(EquipmentMaintenanceDTO dto);
}