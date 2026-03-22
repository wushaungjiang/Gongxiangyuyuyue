package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.interceptor.entity.OperationLogDO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

/**
 * 操作日志服务接口
 */
public interface OperationLogService {
    
    /**
     * 记录操作日志
     */
    void log(Long userId, String username, String operationType, String operationDesc, 
             String method, String requestUrl, String requestParams, 
             String responseResult, String ip, Integer status, String errorMsg, Long duration);
    
    /**
     * 分页查询操作日志
     */
    Page<OperationLogDO> getOperationLogList(String username, String operationType, String module,
                                              LocalDateTime startTime, LocalDateTime endTime, 
                                              Pageable pageable);
    
    /**
     * 获取操作日志详情
     */
    OperationLogDO getOperationLogById(Long id);
    
    /**
     * 删除操作日志
     */
    void deleteOperationLog(Long id);
    
    /**
     * 批量删除操作日志
     */
    void batchDeleteOperationLogs(Long[] ids);
}