package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.dto.StatisticsDTO;
import com.shiyanshiziyuan.dto.ImportRecordDTO;
import com.shiyanshiziyuan.common.PageResult;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 系统服务接口
 * 提供系统统计、配置管理、数据导入导出等功能
 * 
 * @author deqi1
 * @since 2024-01-01
 */
public interface SystemService {
    /**
     * 获取统计数据
     */
    StatisticsDTO getStatistics();
    
    /**
     * 获取指定时间段的统计数据
     */
    StatisticsDTO getStatisticsByPeriod(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 导出数据
     */
    byte[] exportData(String dataType, LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 获取系统配置
     */
    String getConfig(String key);
    
    /**
     * 获取所有系统配置
     */
    Map<String, Object> getAllConfig();
    
    /**
     * 更新系统配置
     */
    void updateConfig(String key, String value);
    
    /**
     * 查询导入记录
     */
    PageResult<ImportRecordDTO> queryImportRecords(Integer pageNum, Integer pageSize);
    
    /**
     * 获取导入模板
     */
    byte[] getImportTemplate(String type);
    
    /**
     * 获取所有院系列表
     */
    List<Map<String, Object>> getDepartmentList();
}