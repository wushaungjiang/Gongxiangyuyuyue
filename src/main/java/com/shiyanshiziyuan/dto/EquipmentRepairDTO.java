package com.shiyanshiziyuan.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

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
    
    // 审核相关字段
    private Long auditorId;
    private String auditorName;
    private LocalDateTime auditTime;
    private String auditRemark;
    
    // 维修记录相关字段
    private Long maintainerId;
    private String maintainerName;
    private String repairContent;
    private String consumablesUsed;
    private LocalDateTime repairStartTime;
    private LocalDateTime repairEndTime;
    
    private LocalDateTime reportTime;
    private LocalDateTime handleTime;
    private LocalDateTime completeTime;
    
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    // 设备编号
    private String equipmentCode;
    // 联系电话
    private String contactPhone;
    
    // 维修记录列表（用于详情展示）
    private List<RepairRecordDTO> repairRecords;
}