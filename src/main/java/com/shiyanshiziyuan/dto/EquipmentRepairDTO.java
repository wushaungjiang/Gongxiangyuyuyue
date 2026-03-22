package com.shiyanshiziyuan.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 设备报修DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class EquipmentRepairDTO {
    private Long id;
    
    private Long equipmentId;
    private String equipmentName;
    
    private Long reporterId;
    private String reporterName;
    
    private String faultType; // HARDWARE, SOFTWARE, NETWORK, OTHER
    private String faultTypeText;
    
    private String faultDescription;
    private String faultImages;
    
    private String urgencyLevel; // URGENT, HIGH, NORMAL, LOW
    private String urgencyLevelText;
    
    private String status; // PENDING, PROCESSING, COMPLETED, CANCELLED
    private String statusText;
    
    private Long handlerId;
    private String handlerName;
    
    private String repairResult;
    private BigDecimal repairCost;
    
    private LocalDateTime reportTime;
    private LocalDateTime handleTime;
    private LocalDateTime completeTime;
    
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}