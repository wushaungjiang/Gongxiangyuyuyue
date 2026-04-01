package com.shiyanshiziyuan.controller;

import com.shiyanshiziyuan.dto.ApiResponse;
import com.shiyanshiziyuan.dto.EquipmentRepairDTO;
import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.service.EquipmentRepairService;
import com.shiyanshiziyuan.annotation.RequireRole;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 设备报修Controller
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@RestController
@RequestMapping("/api/equipment-repair")
public class EquipmentRepairController {

    @Autowired
    private EquipmentRepairService equipmentRepairService;

    /**
     * 提交报修申请
     */
    @PostMapping
    public ApiResponse<EquipmentRepairDTO> submitRepair(@RequestBody EquipmentRepairDTO dto) {
        EquipmentRepairDTO result = equipmentRepairService.submitRepair(dto);
        return ApiResponse.success(result);
    }

    /**
     * 更新报修信息
     */
    @PutMapping("/{id}")
    public ApiResponse<EquipmentRepairDTO> updateRepair(
            @PathVariable Long id,
            @RequestBody EquipmentRepairDTO dto) {
        EquipmentRepairDTO result = equipmentRepairService.updateRepair(id, dto);
        return ApiResponse.success(result);
    }

    /**
     * 取消报修
     */
    @PostMapping("/{id}/cancel")
    public ApiResponse<Void> cancelRepair(@PathVariable Long id) {
        equipmentRepairService.cancelRepair(id);
        return ApiResponse.success(null);
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/{id}")
    public ApiResponse<EquipmentRepairDTO> getById(@PathVariable Long id) {
        EquipmentRepairDTO result = equipmentRepairService.getById(id);
        return ApiResponse.success(result);
    }

    /**
     * 查询设备的报修记录
     */
    @GetMapping("/equipment/{equipmentId}")
    public ApiResponse<PageResult<EquipmentRepairDTO>> getByEquipmentId(
            @PathVariable Long equipmentId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createTime").descending());
        PageResult<EquipmentRepairDTO> result = equipmentRepairService.getByEquipmentId(equipmentId, pageable);
        return ApiResponse.success(result);
    }

    /**
     * 查询用户的报修记录
     */
    @GetMapping("/reporter/{reporterId}")
    public ApiResponse<PageResult<EquipmentRepairDTO>> getByReporterId(
            @PathVariable Long reporterId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createTime").descending());
        PageResult<EquipmentRepairDTO> result = equipmentRepairService.getByReporterId(reporterId, pageable);
        return ApiResponse.success(result);
    }

    /**
     * 多条件搜索（教师/管理员）
     */
    @GetMapping("/search")
    @RequireRole({"TEACHER", "ADMIN"})
    public ApiResponse<PageResult<EquipmentRepairDTO>> search(
            @RequestParam(required = false) Long equipmentId,
            @RequestParam(required = false) Long reporterId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String faultType,
            @RequestParam(required = false) String urgencyLevel,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createTime").descending());
        PageResult<EquipmentRepairDTO> result = equipmentRepairService.search(
                equipmentId, reporterId, status, faultType, urgencyLevel, startTime, endTime, pageable);
        return ApiResponse.success(result);
    }

    /**
     * 获取报修列表
     */
    @GetMapping("/list")
    public ApiResponse<PageResult<EquipmentRepairDTO>> getRepairList(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String faultType,
            @RequestParam(required = false) String equipmentName,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        // 将前端传递的状态值转换为数据库存储格式
        String normalizedStatus = null;
        if (status != null && !status.isEmpty()) {
            // 转换前端状态值为数据库格式（数字字符串）
            switch (status.toLowerCase()) {
                case "pending":
                    normalizedStatus = "0";  // 待处理
                    break;
                case "processing":
                    normalizedStatus = "1";  // 处理中
                    break;
                case "completed":
                    normalizedStatus = "2";  // 已完成
                    break;
                case "closed":
                case "cancelled":
                    normalizedStatus = "3";  // 已关闭
                    break;
                default:
                    // 如果已经是数字格式，直接使用
                    normalizedStatus = status;
            }
        }
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, Sort.by("createTime").descending());
        PageResult<EquipmentRepairDTO> result = equipmentRepairService.getRepairList(normalizedStatus, faultType, equipmentName, pageable);
        return ApiResponse.success(result);
    }

    /**
     * 获取我的报修记录
     */
    @GetMapping("/my")
    public ApiResponse<PageResult<EquipmentRepairDTO>> getMyRepairs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createTime").descending());
        PageResult<EquipmentRepairDTO> result = equipmentRepairService.getMyRepairs(pageable);
        return ApiResponse.success(result);
    }

    /**
     * 开始处理报修（教师/管理员）
     */
    @PostMapping("/{id}/start")
    @RequireRole({"TEACHER", "ADMIN"})
    public ApiResponse<EquipmentRepairDTO> startHandle(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body) {
        Long handlerId = Long.valueOf(body.get("handlerId").toString());
        String handlerName = (String) body.get("handlerName");
        EquipmentRepairDTO result = equipmentRepairService.startHandle(id, handlerId, handlerName);
        return ApiResponse.success(result);
    }

    /**
     * 完成报修（教师/管理员）
     */
    @PostMapping("/{id}/complete")
    @RequireRole({"TEACHER", "ADMIN"})
    public ApiResponse<EquipmentRepairDTO> completeRepair(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body) {
        String repairResult = (String) body.get("repairResult");
        BigDecimal repairCost = body.get("repairCost") != null 
                ? new BigDecimal(body.get("repairCost").toString()) 
                : null;
        EquipmentRepairDTO result = equipmentRepairService.completeRepair(id, repairResult, repairCost);
        return ApiResponse.success(result);
    }

    /**
     * 统计待处理报修数量
     */
    @GetMapping("/count/pending")
    @RequireRole({"TEACHER", "ADMIN"})
    public ApiResponse<Long> countPendingRepairs() {
        Long count = equipmentRepairService.countPendingRepairs();
        return ApiResponse.success(count);
    }

    /**
     * 审核报修申请 - 通过（管理员/教师）
     */
    @PostMapping("/{id}/approve")
    @RequireRole({"TEACHER", "ADMIN"})
    public ApiResponse<EquipmentRepairDTO> approveRepair(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body) {
        Long auditorId = Long.valueOf(body.get("auditorId").toString());
        String auditorName = (String) body.get("auditorName");
        String remark = (String) body.get("remark");
        EquipmentRepairDTO result = equipmentRepairService.approveRepair(id, auditorId, auditorName, remark);
        return ApiResponse.success(result);
    }

    /**
     * 审核报修申请 - 驳回（管理员/教师）
     */
    @PostMapping("/{id}/reject")
    @RequireRole({"TEACHER", "ADMIN"})
    public ApiResponse<EquipmentRepairDTO> rejectRepair(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body) {
        Long auditorId = Long.valueOf(body.get("auditorId").toString());
        String auditorName = (String) body.get("auditorName");
        String reason = (String) body.get("reason");
        EquipmentRepairDTO result = equipmentRepairService.rejectRepair(id, auditorId, auditorName, reason);
        return ApiResponse.success(result);
    }

    /**
     * 录入维修详情（管理员/教师）
     */
    @PostMapping("/{id}/record")
    @RequireRole({"TEACHER", "ADMIN"})
    public ApiResponse<EquipmentRepairDTO> recordRepairDetail(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body) {
        Long maintainerId = body.get("maintainerId") != null 
                ? Long.valueOf(body.get("maintainerId").toString()) : null;
        String maintainerName = (String) body.get("maintainerName");
        String repairContent = (String) body.get("repairContent");
        String consumablesUsed = body.get("consumablesUsed") != null 
                ? body.get("consumablesUsed").toString() : null;
        EquipmentRepairDTO result = equipmentRepairService.recordRepairDetail(
                id, maintainerId, maintainerName, repairContent, consumablesUsed);
        return ApiResponse.success(result);
    }

    /**
     * 完成维修并更新设备状态（管理员/教师）
     */
    @PostMapping("/{id}/finish")
    @RequireRole({"TEACHER", "ADMIN"})
    public ApiResponse<EquipmentRepairDTO> finishRepair(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body) {
        String repairContent = (String) body.get("repairContent");
        String consumablesUsed = body.get("consumablesUsed") != null 
                ? body.get("consumablesUsed").toString() : null;
        Long maintainerId = body.get("maintainerId") != null 
                ? Long.valueOf(body.get("maintainerId").toString()) : null;
        String maintainerName = (String) body.get("maintainerName");
        EquipmentRepairDTO result = equipmentRepairService.finishRepair(
                id, repairContent, consumablesUsed, maintainerId, maintainerName);
        return ApiResponse.success(result);
    }

    /**
     * 获取报修工单详情（包含维修记录）
     */
    @GetMapping("/{id}/detail-with-records")
    public ApiResponse<EquipmentRepairDTO> getDetailWithRecords(@PathVariable Long id) {
        EquipmentRepairDTO result = equipmentRepairService.getDetailWithRecords(id);
        return ApiResponse.success(result);
    }

    /**
     * 获取待审核的报修列表（管理员/教师）
     */
    @GetMapping("/pending-approval")
    @RequireRole({"TEACHER", "ADMIN"})
    public ApiResponse<PageResult<EquipmentRepairDTO>> getPendingApprovalRepairs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("applyTime").descending());
        PageResult<EquipmentRepairDTO> result = equipmentRepairService.getPendingApprovalRepairs(pageable);
        return ApiResponse.success(result);
    }

    /**
     * 获取处理中的报修列表（管理员/教师）
     */
    @GetMapping("/in-progress")
    @RequireRole({"TEACHER", "ADMIN"})
    public ApiResponse<PageResult<EquipmentRepairDTO>> getInProgressRepairs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("applyTime").descending());
        PageResult<EquipmentRepairDTO> result = equipmentRepairService.getInProgressRepairs(pageable);
        return ApiResponse.success(result);
    }
}