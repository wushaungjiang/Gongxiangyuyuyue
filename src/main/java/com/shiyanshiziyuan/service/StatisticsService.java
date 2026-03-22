package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.dto.StatisticsDTO;
import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDate;

/**
 * 统计服务接口
 */
public interface StatisticsService {
    
    /**
     * 获取统计数据
     */
    StatisticsDTO getStatistics(LocalDate startDate, LocalDate endDate);
    
    /**
     * 获取概览数据
     */
    StatisticsDTO.Overview getOverview();
    
    /**
     * 获取预约趋势
     */
    StatisticsDTO.Trend getReservationTrend(LocalDate startDate, LocalDate endDate);
    
    /**
     * 获取资源使用率
     */
    PageResult<StatisticsDTO.UsageRate> getResourceUsageRate(String resourceType, Integer page, Integer size);
    
    /**
     * 导出统计报表
     */
    void exportStatistics(LocalDate startDate, LocalDate endDate, HttpServletResponse response);
}