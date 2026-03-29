package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.dto.UsageArchiveDTO;

import java.time.LocalDate;
import java.util.List;

/**
 * 使用记录归档服务接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
public interface UsageArchiveService {

    /**
     * 创建归档记录
     * 
     * @param archiveName 归档名称
     * @param resourceType 资源类型
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param operatorId 操作人ID
     * @param operatorName 操作人姓名
     * @return 归档记录DTO
     */
    UsageArchiveDTO createArchive(String archiveName, String resourceType, LocalDate startDate, LocalDate endDate, Long operatorId, String operatorName);

    /**
     * 归档使用记录
     * 
     * @param recordIds 使用记录ID列表
     */
    void archiveRecords(List<Long> recordIds);

    /**
     * 分页查询归档记录
     * 
     * @param resourceType 资源类型
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 归档记录分页列表
     */
    PageResult<UsageArchiveDTO> listArchiveRecords(String resourceType, String startTime, String endTime, Integer pageNum, Integer pageSize);

    /**
     * 根据ID获取归档记录
     * 
     * @param id 归档ID
     * @return 归档DTO
     */
    UsageArchiveDTO getById(Long id);

    /**
     * 删除归档记录
     * 
     * @param id 归档记录ID
     */
    void deleteArchive(Long id);

}