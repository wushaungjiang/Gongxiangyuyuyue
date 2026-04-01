package com.shiyanshiziyuan.controller;

import com.shiyanshiziyuan.interceptor.entity.EquipmentRepairDO;
import com.shiyanshiziyuan.interceptor.entity.RepairRecordDO;
import com.shiyanshiziyuan.repository.EquipmentRepairRepository;
import com.shiyanshiziyuan.service.RepairRecordService;
import com.shiyanshiziyuan.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 维修记录控制器
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@RestController
@RequestMapping("/api/repair-record")
@Tag(name = "维修记录管理", description = "维修记录相关接口")
public class RepairRecordController {

    @Autowired
    private RepairRecordService repairRecordService;

    @Autowired
    private EquipmentRepairRepository equipmentRepairRepository;

    /**
     * 获取维修记录列表
     */
    @GetMapping("/list")
    @Operation(summary = "获取维修记录列表")
    public Result<Map<String, Object>> getRepairRecordList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long repairId,
            @RequestParam(required = false) String equipmentName,
            @RequestParam(required = false) String maintainerName,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        
        Page<RepairRecordDO> page = repairRecordService.getRepairRecordList(
                repairId, equipmentName, maintainerName, startTime, endTime, pageNum, pageSize);
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", page.getContent());
        result.put("total", page.getTotalElements());
        
        return Result.success(result);
    }

    /**
     * 获取维修记录详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取维修记录详情")
    public Result<Map<String, Object>> getRepairRecordDetail(@PathVariable Long id) {
        RepairRecordDO record = repairRecordService.getRepairRecordDetail(id);
        if (record == null) {
            return Result.error("维修记录不存在");
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", record.getId());
        result.put("repairId", record.getRepairId());
        result.put("equipmentId", record.getEquipmentId());
        result.put("equipmentName", record.getEquipmentName());
        result.put("maintainerId", record.getMaintainerId());
        result.put("maintainerName", record.getMaintainerName());
        result.put("repairContent", record.getRepairContent());
        result.put("consumablesUsed", record.getConsumablesUsed());
        result.put("repairCost", record.getRepairCost());
        result.put("repairStartTime", record.getRepairStartTime());
        result.put("repairEndTime", record.getRepairEndTime());
        result.put("repairResult", record.getRepairResult());
        result.put("remark", record.getRemark());
        result.put("createTime", record.getCreateTime());
        result.put("updateTime", record.getUpdateTime());
        
        // 查询关联的报修工单信息
        if (record.getRepairId() != null) {
            EquipmentRepairDO repair = equipmentRepairRepository.findById(record.getRepairId()).orElse(null);
            if (repair != null) {
                Map<String, Object> repairOrder = new HashMap<>();
                repairOrder.put("id", repair.getId());
                repairOrder.put("reporterName", repair.getReporterName());
                repairOrder.put("faultType", repair.getFaultType());
                repairOrder.put("faultDescription", repair.getFaultDesc());
                repairOrder.put("urgency", repair.getUrgency());
                repairOrder.put("auditorName", repair.getAuditorName());
                repairOrder.put("auditTime", repair.getAuditTime());
                repairOrder.put("auditRemark", repair.getAuditRemark());
                repairOrder.put("createTime", repair.getCreateTime());
                result.put("repairOrder", repairOrder);
            }
        }
        
        return Result.success(result);
    }

    /**
     * 创建维修记录
     */
    @PostMapping
    @Operation(summary = "创建维修记录")
    public Result<RepairRecordDO> createRepairRecord(@RequestBody RepairRecordDO repairRecord) {
        try {
            RepairRecordDO created = repairRecordService.createRepairRecord(repairRecord);
            return Result.success(created);
        } catch (Exception e) {
            log.error("创建维修记录失败", e);
            return Result.error("创建维修记录失败：" + e.getMessage());
        }
    }

    /**
     * 更新维修记录
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新维修记录")
    public Result<RepairRecordDO> updateRepairRecord(@PathVariable Long id, @RequestBody RepairRecordDO repairRecord) {
        try {
            RepairRecordDO updated = repairRecordService.updateRepairRecord(id, repairRecord);
            return Result.success(updated);
        } catch (Exception e) {
            log.error("更新维修记录失败", e);
            return Result.error("更新维修记录失败：" + e.getMessage());
        }
    }

    /**
     * 删除维修记录
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除维修记录")
    public Result<Void> deleteRepairRecord(@PathVariable Long id) {
        try {
            repairRecordService.deleteRepairRecord(id);
            return Result.success();
        } catch (Exception e) {
            log.error("删除维修记录失败", e);
            return Result.error("删除维修记录失败：" + e.getMessage());
        }
    }

    /**
     * 获取待维修的工单列表
     */
    @GetMapping("/pending-repairs")
    @Operation(summary = "获取待维修的工单列表")
    public Result<List<Map<String, Object>>> getPendingRepairList() {
        // 查询状态为"处理中"(status=1)的报修工单
        List<EquipmentRepairDO> pendingRepairs = equipmentRepairRepository.findByStatusOrderByCreateTimeDesc("1");
        
        List<Map<String, Object>> result = pendingRepairs.stream().map(repair -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", repair.getId());
            map.put("equipmentName", repair.getEquipmentName());
            map.put("faultDescription", repair.getFaultDesc());
            map.put("urgency", repair.getUrgency());
            map.put("reporterName", repair.getReporterName());
            map.put("createTime", repair.getCreateTime());
            return map;
        }).collect(Collectors.toList());
        
        return Result.success(result);
    }

    /**
     * 根据设备ID获取维修历史
     */
    @GetMapping("/equipment/{equipmentId}")
    @Operation(summary = "根据设备ID获取维修历史")
    public Result<List<RepairRecordDO>> getRepairHistoryByEquipment(@PathVariable Long equipmentId) {
        List<RepairRecordDO> records = repairRecordService.getRepairHistoryByEquipment(equipmentId);
        return Result.success(records);
    }

    /**
     * 根据维修人员获取维修记录
     */
    @GetMapping("/maintainer/{maintainerId}")
    @Operation(summary = "根据维修人员获取维修记录")
    public Result<Map<String, Object>> getRepairRecordsByMaintainer(
            @PathVariable Long maintainerId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        
        Page<RepairRecordDO> page = repairRecordService.getRepairRecordsByMaintainer(maintainerId, pageNum, pageSize);
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", page.getContent());
        result.put("total", page.getTotalElements());
        
        return Result.success(result);
    }

    /**
     * 获取维修统计数据
     */
    @GetMapping("/statistics")
    @Operation(summary = "获取维修统计数据")
    public Result<Map<String, Object>> getRepairStatistics(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        
        if (startTime == null) {
            startTime = LocalDateTime.now().minusMonths(1);
        }
        if (endTime == null) {
            endTime = LocalDateTime.now();
        }
        
        Map<String, Object> statistics = repairRecordService.getRepairStatistics(startTime, endTime);
        return Result.success(statistics);
    }
}