package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.dto.SafetyConfirmationDTO;

/**
 * 安全须知确认服务接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
public interface SafetyConfirmationService {
    /**
     * 确认安全须知
     */
    void confirm(SafetyConfirmationDTO dto);
    
    /**
     * 检查是否已确认
     */
    boolean hasConfirmed(Long userId, Long reservationId);
    
    /**
     * 获取确认记录
     */
    SafetyConfirmationDTO getConfirmation(Long userId, Long reservationId);
    
    /**
     * 获取当前用户的确认状态
     */
    SafetyConfirmationDTO.Status getCurrentUserStatus();
    
    /**
     * 获取安全须知内容
     */
    SafetyConfirmationDTO.Content getSafetyContent();
}