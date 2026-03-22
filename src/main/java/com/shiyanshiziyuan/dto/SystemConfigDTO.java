package com.shiyanshiziyuan.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统配置DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class SystemConfigDTO {
    private Long id;
    private String configKey;
    private String configValue;
    private String configType;
    private String description;
    private String status;
    private Long updateUserId;
    private String updateUserName;
    private LocalDateTime updateTime;
    private LocalDateTime createTime;
}