package com.shiyanshiziyuan.controller;

import com.shiyanshiziyuan.annotation.RequireRole;
import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.common.Result;
import com.shiyanshiziyuan.constant.SystemConstants;
import com.shiyanshiziyuan.dto.*;
import com.shiyanshiziyuan.service.SystemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 系统管理控制器
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@RestController
@RequestMapping("/api/system")
public class SystemController {
    
    @Autowired
    private SystemService systemService;
    
    /**
     * 获取系统统计数据
     */
    @GetMapping("/statistics")
    @RequireRole({SystemConstants.ROLE_ADMIN, SystemConstants.ROLE_TEACHER})
    public Result<StatisticsDTO> getStatistics() {
        return Result.success(systemService.getStatistics());
    }
    
    /**
     * 获取指定时间段的统计数据
     */
    @GetMapping("/statistics/period")
    @RequireRole({SystemConstants.ROLE_ADMIN, SystemConstants.ROLE_TEACHER})
    public Result<StatisticsDTO> getStatisticsByPeriod(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        return Result.success(systemService.getStatisticsByPeriod(startTime, endTime));
    }
    
    /**
     * 导出数据（管理员）
     */
    @GetMapping("/export")
    @RequireRole(SystemConstants.ROLE_ADMIN)
    public void exportData(
            @RequestParam String dataType,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            HttpServletResponse response) throws IOException {
        
        byte[] data = systemService.exportData(dataType, startTime, endTime);
        
        String fileName = URLEncoder.encode(dataType + "_export.xlsx", "UTF-8");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment;filename=" + fileName);
        response.getOutputStream().write(data);
        response.getOutputStream().flush();
    }
    
    /**
     * 获取院系列表
     */
    @GetMapping("/departments")
    public Result<List<Map<String, Object>>> getDepartments() {
        return Result.success(systemService.getDepartmentList());
    }
    
    /**
     * 获取系统配置
     */
    @GetMapping("/config")
    public Result<Map<String, Object>> getConfig() {
        return Result.success(systemService.getAllConfig());
    }
    
    /**
     * 获取指定配置项
     */
    @GetMapping("/config/{key}")
    public Result<String> getConfig(@PathVariable String key) {
        return Result.success(systemService.getConfig(key));
    }
    
    /**
     * 更新系统配置（管理员）
     */
    @PutMapping("/config/{key}")
    @RequireRole(SystemConstants.ROLE_ADMIN)
    public Result<Void> updateConfig(@PathVariable String key, @RequestParam String value) {
        systemService.updateConfig(key, value);
        return Result.success();
    }
    
    /**
     * 查询导入记录
     */
    @GetMapping("/import-records")
    @RequireRole(SystemConstants.ROLE_ADMIN)
    public Result<PageResult<ImportRecordDTO>> queryImportRecords(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(systemService.queryImportRecords(pageNum, pageSize));
    }
    
    /**
     * 下载导入模板
     */
    @GetMapping("/import-template/{type}")
    @RequireRole(SystemConstants.ROLE_ADMIN)
    public void getImportTemplate(@PathVariable String type, HttpServletResponse response) throws IOException {
        byte[] data = systemService.getImportTemplate(type);
        
        String fileName = URLEncoder.encode(type + "_import_template.xlsx", "UTF-8");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment;filename=" + fileName);
        response.getOutputStream().write(data);
        response.getOutputStream().flush();
    }
}