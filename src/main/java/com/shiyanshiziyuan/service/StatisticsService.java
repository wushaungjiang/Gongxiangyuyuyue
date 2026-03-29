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
     * 导出统计数据
     */
    void exportStatistics(LocalDate startDate, LocalDate endDate, HttpServletResponse response);

    /**
     * 获取预约成功率统计
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 成功率统计
     */
    StatisticsDTO.SuccessRateStats getReservationSuccessRate(LocalDate startDate, LocalDate endDate);

    /**
     * 获取资源使用率深度分析
     * 
     * @param resourceType 资源类型
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 使用率分析
     */
    StatisticsDTO.UsageAnalysis getResourceUsageAnalysis(String resourceType, LocalDate startDate, LocalDate endDate);

    /**
 * 获取设备损耗数据可视化
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 损耗数据
     */
    StatisticsDTO.EquipmentDamageStats getEquipmentDamageStats(LocalDate startDate, LocalDate endDate);
}