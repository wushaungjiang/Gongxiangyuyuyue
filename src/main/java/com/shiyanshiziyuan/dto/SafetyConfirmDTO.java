package com.shiyanshiziyuan.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 安全须知确认DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class SafetyConfirmDTO {
    
    private Long id;
    
    private Long userId;
    
    private String userName;
    
    private String safetyType;
    
    private String safetyTypeText;
    
    private String safetyVersion;
    
    private LocalDateTime confirmTime;
    
    private LocalDateTime expireTime;
    
    private String ipAddress;
    
    private Boolean isValid;
    
    private Boolean isExpired;
    
    private LocalDateTime createTime;
}