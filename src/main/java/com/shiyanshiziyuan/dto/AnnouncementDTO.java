package com.shiyanshiziyuan.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 公告DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class AnnouncementDTO {
    
    private Long id;
    
    private String title;
    
    private String content;
    
    private String type;
    
    private String typeText;
    
    private Integer priority;
    
    private String status;
    
    private String statusText;
    
    private Boolean isTop;
    
    private Long publisherId;
    
    private String publisherName;
    
    private LocalDateTime publishTime;
    
    private LocalDateTime expireTime;
    
    private Integer viewCount;
    
    private String targetRoles;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
}