package com.shiyanshiziyuan.controller;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.common.util.UserContextUtil;
import com.shiyanshiziyuan.dto.*;
import com.shiyanshiziyuan.interceptor.entity.ConsumablePickupDO;
import com.shiyanshiziyuan.interceptor.entity.UsageArchiveDO;
import com.shiyanshiziyuan.service.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.multipart.MultipartFile;
import com.shiyanshiziyuan.dto.ApiResponse;

import java.util.List;
import java.util.Map;

/**
 * 使用管理模块控制器
 * 包含：实验室使用登记、设备损耗上报、耗材领用登记、使用记录归档
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@RestController
@RequestMapping("/api/usage-manage")
public class UsageManageController {

    @Autowired
    private UsageRecordService usageRecordService;

    @Autowired
    private EquipmentDamageService equipmentDamageService;

    @Autowired
    private ConsumablePickupService consumablePickupService;

    @Autowired
    private UsageArchiveService usageArchiveService;

    // ==================== 实验室使用登记 ====================

    /**
     * 创建使用登记
     */
    @PostMapping("/lab-usage")
    public ResponseEntity<ApiResponse<Long>> createLabUsage(@Valid @RequestBody UsageRecordCreateDTO dto) {
        Long userId = UserContextUtil.getCurrentUserId();
        String userName = UserContextUtil.getCurrentUsername();
        Long id = usageRecordService.createUsageRecord(dto, userId, userName);
        return ResponseEntity.ok(ApiResponse.success(id));
    }

    /**
     * 更新使用登记
     */
    @PutMapping("/lab-usage/{id}")
    public ResponseEntity<ApiResponse<Void>> updateLabUsage(@PathVariable Long id, @Valid @RequestBody UsageRecordCreateDTO dto) {
        usageRecordService.updateUsageRecord(id, dto);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    /**
     * 完成使用登记
     */
    @PutMapping("/lab-usage/{id}/complete")
    public ResponseEntity<ApiResponse<Void>> completeLabUsage(@PathVariable Long id) {
        usageRecordService.completeUsageRecord(id);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    /**
     * 获取使用登记详情
     */
    @GetMapping("/lab-usage/{id}")
    public ResponseEntity<ApiResponse<UsageRecordVO>> getLabUsageDetail(@PathVariable Long id) {
        UsageRecordVO vo = usageRecordService.getUsageRecordById(id);
        return ResponseEntity.ok(ApiResponse.success(vo));
    }

    /**
     * 分页查询使用登记
     */
    @GetMapping("/lab-usage")
    public ResponseEntity<ApiResponse<PageResult<UsageRecordVO>>> listLabUsage(UsageRecordQueryDTO query,
                                                                               @RequestParam(defaultValue = "1") Integer pageNum,
                                                                               @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<UsageRecordVO> result = usageRecordService.listUsageRecords(query, pageNum, pageSize);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    /**
     * 查询当前用户的使用登记
     */
    @GetMapping("/lab-usage/my")
    public ResponseEntity<ApiResponse<PageResult<UsageRecordVO>>> listMyLabUsage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = UserContextUtil.getCurrentUserId();
        PageResult<UsageRecordVO> result = usageRecordService.listUserUsageRecords(userId, pageNum, pageSize);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    // ==================== 设备损耗上报 ====================

    /**
     * 上报设备损耗
     */
    @PostMapping("/equipment-damage")
    public ResponseEntity<ApiResponse<Long>> reportEquipmentDamage(@Valid @RequestBody DamageReportDTO dto) {
        Long userId = UserContextUtil.getCurrentUserId();
        String userName = UserContextUtil.getCurrentUsername();
        Long id = equipmentDamageService.reportDamage(dto, userId, userName);
        return ResponseEntity.ok(ApiResponse.success(id));
    }

    /**
     * 上传损耗图片
     */
    @PostMapping("/equipment-damage/{id}/image")
    public ResponseEntity<ApiResponse<String>> uploadDamageImage(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        String imageUrl = equipmentDamageService.uploadDamageImage(id, file);
        return ResponseEntity.ok(ApiResponse.success(imageUrl));
    }

    /**
     * 获取设备损耗详情
     */
    @GetMapping("/equipment-damage/{id}")
    public ResponseEntity<ApiResponse<EquipmentDamageVO>> getEquipmentDamageDetail(@PathVariable Long id) {
        EquipmentDamageVO vo = equipmentDamageService.getDamageById(id);
        return ResponseEntity.ok(ApiResponse.success(vo));
    }

    /**
     * 分页查询设备损耗
     */
    @GetMapping("/equipment-damage")
    public ResponseEntity<ApiResponse<PageResult<EquipmentDamageVO>>> listEquipmentDamage(
            @RequestParam(required = false) Long equipmentId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<EquipmentDamageVO> result = equipmentDamageService.listDamages(equipmentId, status, pageNum, pageSize);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    /**
     * 处理设备损耗
     */
    @PutMapping("/equipment-damage/{id}/handle")
    public ResponseEntity<ApiResponse<Void>> handleEquipmentDamage(@PathVariable Long id, @RequestBody Map<String, String> params) {
        String handleResult = params.get("handleResult");
        String handleComment = params.get("handleComment");
        equipmentDamageService.handleDamage(id, handleResult, handleComment);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    // ==================== 耗材领用登记 ====================

    /**
     * 创建领用申请
     */
    @PostMapping("/consumable-pickup")
    public ResponseEntity<ApiResponse<Long>> createPickupRequest(@Valid @RequestBody ConsumablePickupDTO dto) {
        Long userId = UserContextUtil.getCurrentUserId();
        String userName = UserContextUtil.getCurrentUsername();
        ConsumablePickupDTO result = consumablePickupService.createPickupRequest(dto, userId, userName);
        return ResponseEntity.ok(ApiResponse.success(result.getId()));
    }

    /**
     * 审批领用申请
     */
    @PutMapping("/consumable-pickup/{id}/approve")
    public ResponseEntity<ApiResponse<Void>> approvePickupRequest(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Long userId = UserContextUtil.getCurrentUserId();
        String userName = UserContextUtil.getCurrentUsername();
        String status = (String) params.get("status");
        String comment = (String) params.get("comment");
        consumablePickupService.approvePickupRequest(id, userId, userName, status, comment);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    /**
     * 确认领用
     */
    @PutMapping("/consumable-pickup/{id}/confirm")
    public ResponseEntity<ApiResponse<Void>> confirmPickup(@PathVariable Long id) {
        consumablePickupService.confirmPickup(id);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    /**
     * 分页查询领用记录
     */
    @GetMapping("/consumable-pickup")
    public ResponseEntity<ApiResponse<PageResult<ConsumablePickupDTO>>> listPickupRecords(
            @RequestParam(required = false) Long consumableId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<ConsumablePickupDTO> result = consumablePickupService.list(pageNum, pageSize, consumableId, null, status);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    /**
     * 查询当前用户的领用记录
     */
    @GetMapping("/consumable-pickup/my")
    public ResponseEntity<ApiResponse<PageResult<ConsumablePickupDTO>>> listMyPickupRecords(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = UserContextUtil.getCurrentUserId();
        PageResult<ConsumablePickupDTO> result = consumablePickupService.list(pageNum, pageSize, null, userId, null);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    // ==================== 使用记录归档 ====================

    /**
     * 归档使用记录
     */
    @PostMapping("/archive")
    public ResponseEntity<ApiResponse<Void>> archiveUsageRecords(@RequestBody Map<String, Object> params) {
        @SuppressWarnings("unchecked")
        List<Long> recordIds = (List<Long>) params.get("recordIds");
        usageArchiveService.archiveRecords(recordIds);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    /**
     * 分页查询归档记录
     */
    @GetMapping("/archive")
    public ResponseEntity<ApiResponse<PageResult<UsageArchiveDTO>>> listArchiveRecords(
            @RequestParam(required = false) String resourceType,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<UsageArchiveDTO> result = usageArchiveService.listArchiveRecords(resourceType, startTime, endTime, pageNum, pageSize);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    /**
     * 手动触发自动归档
     */
    @PostMapping("/archive/auto")
    public ResponseEntity<ApiResponse<Void>> triggerAutoArchive() {
        usageRecordService.autoArchiveUsageRecords();
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}