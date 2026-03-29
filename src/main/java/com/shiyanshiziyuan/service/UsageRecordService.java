package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.dto.UsageRecordCreateDTO;
import com.shiyanshiziyuan.dto.UsageRecordQueryDTO;
import com.shiyanshiziyuan.dto.UsageRecordVO;

/**
 * 使用登记服务接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
public interface UsageRecordService {

    /**
     * 创建使用记录
     * 
     * @param dto 使用记录创建DTO
     * @param userId 使用人ID
     * @param userName 使用人姓名
     * @return 使用记录ID
     */
    Long createUsageRecord(UsageRecordCreateDTO dto, Long userId, String userName);

    /**
     * 分页查询使用记录
     * 
     * @param query 查询条件
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 使用记录分页列表
     */
    PageResult<UsageRecordVO> listUsageRecords(UsageRecordQueryDTO query, Integer pageNum, Integer pageSize);

    /**
     * 根据ID查询使用记录详情
     * 
     * @param id 使用记录ID
     * @return 使用记录详情
     */
    UsageRecordVO getUsageRecordById(Long id);

    /**
     * 查询用户的使用记录列表
     * 
     * @param userId 用户ID
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 使用记录分页列表
     */
    PageResult<UsageRecordVO> listUserUsageRecords(Long userId, Integer pageNum, Integer pageSize);

    /**
     * 自动归档使用记录
     * 将已完成预约的使用记录自动归档
     */
    void autoArchiveUsageRecords();

    /**
     * 更新使用记录
     * 
     * @param id 使用记录ID
     * @param dto 使用记录创建DTO
     */
    void updateUsageRecord(Long id, UsageRecordCreateDTO dto);

    /**
     * 完成使用记录
     * 
     * @param id 使用记录ID
     */
    void completeUsageRecord(Long id);

}