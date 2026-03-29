package com.shiyanshiziyuan.controller;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.common.Result;
import com.shiyanshiziyuan.dto.StatisticsDTO;
import com.shiyanshiziyuan.service.StatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * 统计分析Controller
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {
    
    private final StatisticsService statisticsService;
    
    /**
     * 获取统计数据
     */
    @GetMapping
    public Result<StatisticsDTO> getStatistics(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        
        if (startDate == null) {
            startDate = LocalDate.now().minusMonths(1);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        
        StatisticsDTO statistics = statisticsService.getStatistics(startDate, endDate);
        return Result.success(statistics);
    }
    
    /**
     * 获取概览数据
     */
    @GetMapping("/overview")
    public Result<StatisticsDTO.Overview> getOverview() {
        StatisticsDTO.Overview overview = statisticsService.getOverview();
        return Result.success(overview);
    }
    
    /**
     * 获取预约趋势
     */
    @GetMapping("/trend")
    public Result<StatisticsDTO.Trend> getReservationTrend(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        
        if (startDate == null) {
            startDate = LocalDate.now().minusMonths(1);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        
        StatisticsDTO.Trend trend = statisticsService.getReservationTrend(startDate, endDate);
        return Result.success(trend);
    }
    
    /**
     * 获取资源使用率
     */
    @GetMapping("/usage-rate")
    public Result<PageResult<StatisticsDTO.UsageRate>> getResourceUsageRate(
            @RequestParam(required = false) String resourceType,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        
        PageResult<StatisticsDTO.UsageRate> result = statisticsService.getResourceUsageRate(resourceType, page, size);
        return Result.success(result);
    }
    
    /**
     * 导出统计数据
     */
    @GetMapping("/export")
    @Operation(summary = "导出统计数据", description = "导出统计数据到Excel")
    public void exportStatistics(
            @Parameter(description = "开始日期") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @Parameter(description = "结束日期") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            HttpServletResponse response) {
        if (startDate == null) {
            startDate = LocalDate.now().minusMonths(1);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        statisticsService.exportStatistics(startDate, endDate, response);
    }

    /**
     * 获取预约成功率统计
     */
    @GetMapping("/reservation-success-rate")
    @Operation(summary = "获取预约成功率统计", description = "统计预约的成功率、失败率等数据")
    public Result<StatisticsDTO.SuccessRateStats> getReservationSuccessRate(
            @Parameter(description = "开始日期") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @Parameter(description = "结束日期") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        if (startDate == null) {
            startDate = LocalDate.now().minusMonths(1);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        StatisticsDTO.SuccessRateStats stats = statisticsService.getReservationSuccessRate(startDate, endDate);
        return Result.success(stats);
    }

    /**
     * 获取资源使用率深度分析
     */
    @GetMapping("/resource-usage-analysis")
    @Operation(summary = "获取资源使用率深度分析", description = "分析资源使用率趋势、同比环比数据")
    public Result<StatisticsDTO.UsageAnalysis> getResourceUsageAnalysis(
            @Parameter(description = "资源类型") @RequestParam String resourceType,
            @Parameter(description = "开始日期") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @Parameter(description = "结束日期") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        if (startDate == null) {
            startDate = LocalDate.now().minusMonths(1);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        StatisticsDTO.UsageAnalysis analysis = statisticsService.getResourceUsageAnalysis(resourceType, startDate, endDate);
        return Result.success(analysis);
    }

    /**
     * 获取设备损耗数据统计
     */
    @GetMapping("/equipment-damage-stats")
    @Operation(summary = "获取设备损耗数据统计", description = "统计设备损耗情况、损耗趋势等")
    public Result<StatisticsDTO.EquipmentDamageStats> getEquipmentDamageStats(
            @Parameter(description = "开始日期") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @Parameter(description = "结束日期") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        if (startDate == null) {
            startDate = LocalDate.now().minusMonths(1);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        StatisticsDTO.EquipmentDamageStats stats = statisticsService.getEquipmentDamageStats(startDate, endDate);
        return Result.success(stats);
    }
}