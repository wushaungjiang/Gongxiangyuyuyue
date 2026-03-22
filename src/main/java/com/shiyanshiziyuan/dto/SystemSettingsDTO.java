package com.shiyanshiziyuan.dto;

import lombok.Data;

/**
 * 系统设置DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class SystemSettingsDTO {
    private Long id;
    
    private String settingKey;
    private String settingValue;
    private String settingType;
    private String description;
    private String groupName;
    
    private String createTime;
    private String updateTime;
}