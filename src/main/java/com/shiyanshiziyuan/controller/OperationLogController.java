package com.shiyanshiziyuan.controller;

import com.shiyanshiziyuan.interceptor.entity.OperationLogDO;
import com.shiyanshiziyuan.service.OperationLogService;
import com.shiyanshiziyuan.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/**
 * 操作日志控制器
 */
@RestController
@RequestMapping("/api/operation-logs")
public class OperationLogController {
    
    @Autowired
    private OperationLogService operationLogService;
    
    /**
     * 分页查询操作日志（根路径）
     */
    @GetMapping
    public Result<Page<OperationLogDO>> getOperationLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) String operationType,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<OperationLogDO> logPage = operationLogService.getOperationLogList(
                userName, operationType, module, startTime, endTime, pageable);
        
        return Result.success(logPage);
    }
    
    /**
     * 分页查询操作日志
     */
    @GetMapping("/list")
    public Result<Page<OperationLogDO>> getOperationLogList(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String userName,
            @RequestParam(required = false) String operationType,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<OperationLogDO> logPage = operationLogService.getOperationLogList(
                userName, operationType, module, startTime, endTime, pageable);
        
        return Result.success(logPage);
    }
    
    /**
     * 获取操作日志详情
     */
    @GetMapping("/{id}")
    public Result<OperationLogDO> getOperationLogById(@PathVariable Long id) {
        OperationLogDO log = operationLogService.getOperationLogById(id);
        if (log == null) {
            return Result.error("日志不存在");
        }
        return Result.success(log);
    }
    
    /**
     * 删除操作日志
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteOperationLog(@PathVariable Long id) {
        operationLogService.deleteOperationLog(id);
        return Result.success();
    }
    
    /**
     * 批量删除操作日志
     */
    @DeleteMapping("/batch")
    public Result<Void> batchDeleteOperationLogs(@RequestBody Long[] ids) {
        operationLogService.batchDeleteOperationLogs(ids);
        return Result.success();
    }
}