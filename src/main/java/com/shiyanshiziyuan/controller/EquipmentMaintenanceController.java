package com.shiyanshiziyuan.controller;

import com.shiyanshiziyuan.common.Result;
import com.shiyanshiziyuan.dto.EquipmentMaintenanceDTO;
import com.shiyanshiziyuan.interceptor.entity.EquipmentMaintenanceDO;
import com.shiyanshiziyuan.service.EquipmentMaintenanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 设备维护Controller
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@RestController
@RequestMapping("/api/equipment-maintenance")
public class EquipmentMaintenanceController {

    @Autowired
    private EquipmentMaintenanceService equipmentMaintenanceService;

    /**
     * 创建维护计划
     */
    @PostMapping("/create")
    public Result<EquipmentMaintenanceDO> createMaintenancePlan(@RequestBody EquipmentMaintenanceDTO dto) {
        return Result.success(equipmentMaintenanceService.createMaintenancePlan(dto));
    }

    /**
     * 更新维护计划
     */
    @PutMapping("/update/{id}")
    public Result<EquipmentMaintenanceDO> updateMaintenancePlan(@PathVariable Long id, @RequestBody EquipmentMaintenanceDTO dto) {
        return Result.success(equipmentMaintenanceService.updateMaintenancePlan(id, dto));
    }

    /**
     * 删除维护计划
     */
    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteMaintenancePlan(@PathVariable Long id) {
        equipmentMaintenanceService.deleteMaintenancePlan(id);
        return Result.success();
    }

    /**
     * 完成维护
     */
    @PutMapping("/complete/{id}")
    public Result<Void> completeMaintenance(
            @PathVariable Long id,
            @RequestParam String result,
            @RequestParam Long maintainerId) {
        equipmentMaintenanceService.completeMaintenance(id, result, maintainerId);
        return Result.success();
    }

    /**
     * 获取设备的维护记录
     */
    @GetMapping("/by-equipment/{equipmentId}")
    public Result<List<EquipmentMaintenanceDO>> getMaintenanceByEquipmentId(@PathVariable Long equipmentId) {
        return Result.success(equipmentMaintenanceService.getMaintenanceByEquipmentId(equipmentId));
    }

    /**
     * 获取待处理的维护任务
     */
    @GetMapping("/pending")
    public Result<List<EquipmentMaintenanceDO>> getPendingMaintenance() {
        return Result.success(equipmentMaintenanceService.getPendingMaintenance());
    }

    /**
     * 获取即将到期的维护任务（7天内）
     */
    @GetMapping("/upcoming")
    public Result<List<EquipmentMaintenanceDO>> getUpcomingMaintenance() {
        return Result.success(equipmentMaintenanceService.getUpcomingMaintenance());
    }

    /**
     * 获取维护详情
     */
    @GetMapping("/detail/{id}")
    public Result<EquipmentMaintenanceDO> getMaintenanceById(@PathVariable Long id) {
        return Result.success(equipmentMaintenanceService.getMaintenanceById(id));
    }

    /**
     * 获取指定日期范围的维护计划
     */
    @GetMapping("/by-date-range")
    public Result<List<EquipmentMaintenanceDO>> getMaintenanceByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(equipmentMaintenanceService.getMaintenanceByDateRange(startDate, endDate));
    }

    /**
     * 获取维护人员的任务
     */
    @GetMapping("/by-maintainer/{maintainerId}")
    public Result<List<EquipmentMaintenanceDO>> getMaintenanceByMaintainer(@PathVariable Long maintainerId) {
        return Result.success(equipmentMaintenanceService.getMaintenanceByMaintainer(maintainerId));
    }

    /**
     * 记录维护详情（维修内容、更换耗材等）
     */
    @PutMapping("/record-detail/{id}")
    public Result<EquipmentMaintenanceDO> recordMaintenanceDetail(
            @PathVariable Long id,
            @RequestBody EquipmentMaintenanceDTO dto) {
        return Result.success(equipmentMaintenanceService.recordMaintenanceDetail(id, dto));
    }

    /**
     * 执行维护记录（临时维护需求）
     */
    @PostMapping("/execute")
    public Result<EquipmentMaintenanceDO> executeMaintenance(@RequestBody EquipmentMaintenanceDTO dto) {
        return Result.success(equipmentMaintenanceService.executeMaintenance(dto));
    }
}