package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.dto.SafetyConfirmDTO;
import com.shiyanshiziyuan.entity.SafetyConfirmDO;

import java.util.List;

/**
 * 安全须知确认服务接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
public interface SafetyConfirmService {
    
    /**
     * 确认安全须知
     */
    SafetyConfirmDTO confirmSafety(Long userId, String userName, String safetyType, String ipAddress, String deviceInfo);
    
    /**
     * 检查用户是否有有效的安全须知确认
     */
    boolean hasValidConfirm(Long userId, String safetyType);
    
    /**
     * 获取用户最新的有效确认
     */
    SafetyConfirmDTO getLatestValidConfirm(Long userId, String safetyType);
    
    /**
     * 获取用户所有确认记录
     */
    List<SafetyConfirmDTO> getUserConfirmHistory(Long userId);
    
    /**
     * 获取用户指定类型的确认记录
     */
    List<SafetyConfirmDTO> getUserConfirmHistory(Long userId, String safetyType);
    
    /**
     * 使确认失效
     */
    void invalidateConfirm(Long confirmId);
    
    /**
     * 清理过期的确认记录
     */
    void cleanExpiredConfirms();
    
    /**
     * 获取安全须知内容
     */
    String getSafetyContent(String safetyType);
}