package com.shiyanshiziyuan.controller;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.dto.ApiResponse;
import com.shiyanshiziyuan.dto.BackupRequestDTO;
import com.shiyanshiziyuan.dto.DatabaseBackupDTO;
import com.shiyanshiziyuan.service.DatabaseBackupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 数据库备份控制器
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@RestController
@RequestMapping("/api/system/backup")
@Tag(name = "数据库备份管理", description = "数据库备份与恢复相关接口")
public class DatabaseBackupController {

    @Autowired
    private DatabaseBackupService backupService;

    /**
     * 创建数据库备份
     */
    @PostMapping("/create")
    @Operation(summary = "创建数据库备份", description = "创建数据库全量或增量备份")
    public ApiResponse<DatabaseBackupDTO> createBackup(@RequestBody BackupRequestDTO dto) {
        DatabaseBackupDTO backup = backupService.createBackup(dto);
        return ApiResponse.success("备份创建成功", backup);
    }

    /**
     * 获取备份列表
     */
    @GetMapping("/list")
    @Operation(summary = "获取备份列表", description = "分页查询数据库备份列表")
    public ApiResponse<PageResult<DatabaseBackupDTO>> getBackupList(
            @RequestParam(required = false) String backupType,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        PageResult<DatabaseBackupDTO> result = backupService.getBackupList(backupType, page, size);
        return ApiResponse.success(result);
    }

    /**
     * 获取备份详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取备份详情", description = "根据ID查询备份详情")
    public ApiResponse<DatabaseBackupDTO> getBackupById(@PathVariable Long id) {
        DatabaseBackupDTO backup = backupService.getBackupById(id);
        return ApiResponse.success(backup);
    }

    /**
     * 删除备份
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除备份", description = "删除指定的备份文件和记录")
    public ApiResponse<Boolean> deleteBackup(@PathVariable Long id) {
        boolean success = backupService.deleteBackup(id);
        return ApiResponse.success("删除成功", success);
    }

    /**
     * 下载备份文件
     */
    @GetMapping("/{id}/download")
    @Operation(summary = "下载备份文件", description = "下载指定的备份文件")
    public void downloadBackup(@PathVariable Long id, HttpServletResponse response) {
        backupService.downloadBackup(id, response);
    }

    /**
     * 恢复数据库
     */
    @PostMapping("/{id}/restore")
    @Operation(summary = "恢复数据库", description = "使用指定备份恢复数据库")
    public ApiResponse<Boolean> restoreDatabase(@PathVariable Long id) {
        boolean success = backupService.restoreDatabase(id);
        return ApiResponse.success("数据库恢复成功", success);
    }

    /**
     * 获取最近的备份列表
     */
    @GetMapping("/recent")
    @Operation(summary = "获取最近的备份", description = "获取最近的备份记录")
    public ApiResponse<List<DatabaseBackupDTO>> getRecentBackups(
            @RequestParam(defaultValue = "5") Integer limit) {
        List<DatabaseBackupDTO> backups = backupService.getRecentBackups(limit);
        return ApiResponse.success(backups);
    }

    /**
     * 清理过期备份
     */
    @DeleteMapping("/clean")
    @Operation(summary = "清理过期备份", description = "清理指定天数前的备份")
    public ApiResponse<Integer> cleanExpiredBackups(
            @RequestParam(defaultValue = "30") Integer days) {
        int count = backupService.cleanExpiredBackups(days);
        return ApiResponse.success("清理完成，共清理" + count + "个备份", count);
    }

    /**
     * 检查备份状态
     */
    @GetMapping("/{id}/status")
    @Operation(summary = "检查备份状态", description = "检查指定备份的状态")
    public ApiResponse<String> checkBackupStatus(@PathVariable Long id) {
        String status = backupService.checkBackupStatus(id);
        return ApiResponse.success(status);
    }
}