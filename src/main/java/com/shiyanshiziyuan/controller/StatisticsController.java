package com.shiyanshiziyuan.controller;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.common.Result;
import com.shiyanshiziyuan.dto.StatisticsDTO;
import com.shiyanshiziyuan.service.StatisticsService;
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
     * 导出统计报表
     */
    @GetMapping("/export")
    public void exportStatistics(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            HttpServletResponse response) {
        
        if (startDate == null) {
            startDate = LocalDate.now().minusMonths(1);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        
        statisticsService.exportStatistics(startDate, endDate, response);
    }
}