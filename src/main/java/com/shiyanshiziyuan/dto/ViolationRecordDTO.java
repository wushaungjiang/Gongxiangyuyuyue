package com.shiyanshiziyuan.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 违规记录DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class ViolationRecordDTO {
    private Long id;
    private Long userId;
    private String userName;
    private String userRealName;
    private String userType; // STUDENT, TEACHER
    
    private String violationType; // LATE_RETURN, EQUIPMENT_DAMAGE, RULE_VIOLATION, OTHER
    private String violationTypeText;
    
    private Long resourceId;
    private String resourceName;
    private String resourceType; // VENUE, EQUIPMENT, CONSUMABLE
    
    private String description;
    private String penalty; // 处罚措施
    private Integer penaltyScore; // 扣分
    
    private Long reporterId; // 登记人ID
    private String reporterName;
    
    private String status; // PENDING, CONFIRMED, APPEALED, RESOLVED
    private String statusText;
    
    private LocalDateTime violationTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    // 申诉相关
    private String appealContent;
    private LocalDateTime appealTime;
    private String appealResult;
}