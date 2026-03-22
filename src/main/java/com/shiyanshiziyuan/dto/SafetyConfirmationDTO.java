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
public class SafetyConfirmationDTO {
    private Long id;
    private Long userId;
    private String userName;
    private Long reservationId;
    private String resourceType;
    private Long resourceId;
    private String resourceName;
    private String confirmContent;
    private LocalDateTime confirmTime;
    private LocalDateTime createTime;
    
    /**
     * 确认状态
     */
    @Data
    public static class Status {
        private Boolean confirmed;
        private LocalDateTime lastConfirmTime;
        private Integer totalConfirmations;
    }
    
    /**
     * 安全须知内容
     */
    @Data
    public static class Content {
        private String title;
        private String content;
        private String version;
        private LocalDateTime updateTime;
    }
}