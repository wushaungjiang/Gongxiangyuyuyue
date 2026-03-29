
package com.shiyanshiziyuan.controller;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.common.util.UserContextUtil;
import com.shiyanshiziyuan.dto.*;
import com.shiyanshiziyuan.interceptor.entity.MaintenanceReminderDO;
import com.shiyanshiziyuan.service.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import com.shiyanshiziyuan.dto.ApiResponse;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 维护管理模块控制器
 * 包含：设备维护计划制定、维护记录录入、维护提醒推送、耗材库存预警
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@RestController
@RequestMapping("/api/maintenance-manage")
public class MaintenanceManageController {

    @Autowired
    private MaintenanceService maintenanceService;

    @Autowired
    private MaintenanceReminderService maintenanceReminderService;

    @Autowired
    private ConsumableService consumableService;

    // ==================== 设备维护计划制定 ====================

    /**
     * 创建维护计划
     */
    @PostMapping("/plan")
    public ResponseEntity<ApiResponse<Long>> createMaintenancePlan(@Valid @RequestBody MaintenancePlanDTO dto) {
        Long userId = UserContextUtil.getCurrentUserId();
        String userName = UserContextUtil.getCurrentUsername();
        Long id = maintenanceService.createPlan(dto, userId, userName);
        return ResponseEntity.ok(ApiResponse.success(id));
    }

    /**
     * 更新维护计划
     */
    @PutMapping("/plan/{id}")
    public ResponseEntity<ApiResponse<Void>> updateMaintenancePlan(@PathVariable Long id, @Valid @RequestBody MaintenancePlanDTO dto) {
        maintenanceService.updatePlan(id, dto);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    /**
     * 删除维护计划
     */
    @DeleteMapping("/plan/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteMaintenancePlan(@PathVariable Long id) {
        maintenanceService.deletePlan(id);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    /**
     * 获取维护计划详情
     */
    @GetMapping("/plan/{id}")
    public ResponseEntity<ApiResponse<MaintenancePlanVO>> getMaintenancePlanDetail(@PathVariable Long id) {
        MaintenancePlanVO vo = maintenanceService.getPlanById(id);
        return ResponseEntity.ok(ApiResponse.success(vo));
    }

    /**
     * 分页查询维护计划
     */
    @GetMapping("/plan")
    public ResponseEntity<ApiResponse<PageResult<MaintenancePlanVO>>> listMaintenancePlans(
            @RequestParam(required = false) Long equipmentId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<MaintenancePlanVO> result = maintenanceService.listPlans(equipmentId, status, pageNum, pageSize);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    // ==================== 维护记录录入 ====================

    /**
     * 创建维护记录
     */
    @PostMapping("/record")
    public ResponseEntity<ApiResponse<Long>> createMaintenanceRecord(@Valid @RequestBody MaintenanceRecordDTO dto) {
        Long userId = UserContextUtil.getCurrentUserId();
        String userName = UserContextUtil.getCurrentUsername();
        Long id = maintenanceService.createRecord(dto, userId, userName);
        return ResponseEntity.ok(ApiResponse.success(id));
    }

    /**
     * 更新维护记录
     */
    @PutMapping("/record/{id}")
    public ResponseEntity<ApiResponse<Void>> updateMaintenanceRecord(@PathVariable Long id, @Valid @RequestBody MaintenanceRecordDTO dto) {
        maintenanceService.updateRecord(id, dto);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    /**
     * 获取维护记录详情
     */
    @GetMapping("/record/{id}")
    public ResponseEntity<ApiResponse<MaintenanceRecordVO>> getMaintenanceRecordDetail(@PathVariable Long id) {
        MaintenanceRecordVO vo = maintenanceService.getRecordById(id);
        return ResponseEntity.ok(ApiResponse.success(vo));
    }

    /**
     * 分页查询维护记录
     */
    @GetMapping("/record")
    public ResponseEntity<ApiResponse<PageResult<MaintenanceRecordVO>>> listMaintenanceRecords(
            @RequestParam(required = false) Long equipmentId,
            @RequestParam(required = false) Long planId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<MaintenanceRecordVO> result = maintenanceService.listRecords(equipmentId, planId, pageNum, pageSize);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    // ==================== 维护提醒推送 ====================

    /**
     * 创建维护提醒
     */
    @PostMapping("/reminder")
    public ResponseEntity<ApiResponse<Long>> createMaintenanceReminder(@Valid @RequestBody MaintenanceReminderDTO dto) {
        MaintenanceReminderDTO result = maintenanceReminderService.createReminder(dto);
        return ResponseEntity.ok(ApiResponse.success(result.getId()));
    }

    /**
     * 发送维护提醒
     */
    @PostMapping("/reminder/{id}/send")
    public ResponseEntity<ApiResponse<Void>> sendMaintenanceReminder(@PathVariable Long id) {
        maintenanceReminderService.sendReminder(id);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    /**
     * 批量发送提醒
     */
    @PostMapping("/reminder/batch-send")
    public ResponseEntity<ApiResponse<Void>> batchSendReminders(@RequestBody Map<String, Object> params) {
        Long planId = Long.valueOf(params.get("planId").toString());
        maintenanceReminderService.batchSendReminders(planId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    /**
     * 确认提醒
     */
    @PutMapping("/reminder/{id}/confirm")
    public ResponseEntity<ApiResponse<Void>> confirmReminder(@PathVariable Long id) {
        maintenanceReminderService.confirmReminder(id);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    /**
     * 分页查询维护提醒
     */
    @GetMapping("/reminder")
    public ResponseEntity<ApiResponse<PageResult<MaintenanceReminderDTO>>> listMaintenanceReminders(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<MaintenanceReminderDTO> result = maintenanceReminderService.listReminders(type, status, pageNum, pageSize);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    // ==================== 耗材库存预警 ====================

    /**
     * 获取库存预警列表
     */
    @GetMapping("/stock-warning")
    public ResponseEntity<ApiResponse<PageResult<ConsumableWarningVO>>> listStockWarnings(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<ConsumableWarningVO> result = consumableService.listLowStockConsumables(pageNum, pageSize);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    /**
     * 获取库存预警统计
     */
    @GetMapping("/stock-warning/statistics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStockWarningStatistics() {
        Map<String, Object> statistics = consumableService.getStockWarningStatistics();
        return ResponseEntity.ok(ApiResponse.success(statistics));
    }

    /**
     * 忽略预警
     */
    @PutMapping("/stock-warning/{id}/ignore")
    public ResponseEntity<ApiResponse<Void>> ignoreStockWarning(@PathVariable Long id) {
        consumableService.ignoreStockWarning(id);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    /**
     * 补货操作
     */
    @PostMapping("/stock-warning/restock")
    public ResponseEntity<ApiResponse<Void>> restockConsumable(@RequestBody Map<String, Object> params) {
        Long consumableId = Long.valueOf(params.get("consumableId").toString());
        Integer quantity = Integer.valueOf(params.get("quantity").toString());
        consumableService.restockConsumable(consumableId, quantity);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
