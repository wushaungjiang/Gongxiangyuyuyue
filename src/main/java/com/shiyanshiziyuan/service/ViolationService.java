package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.dto.*;

/**
 * 违规记录服务接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
public interface ViolationService {
    /**
     * 分页查询违规记录
     */
    PageResult<ViolationRecordDTO> queryPage(ViolationRecordDTO queryDTO, Integer pageNum, Integer pageSize);
    
    /**
     * 根据用户ID查询违规记录
     */
    PageResult<ViolationRecordDTO> queryByUserId(Long userId, Integer pageNum, Integer pageSize);
    
    /**
     * 登记违规记录
     */
    void createViolation(ViolationCreateDTO dto);
    
    /**
     * 处理违规记录
     */
    void handleViolation(Long id, String handleResult, String handleComment);
    
    /**
     * 删除违规记录
     */
    void deleteViolation(Long id);
    
    /**
     * 获取违规详情
     */
    ViolationRecordDTO getDetail(Long id);
}