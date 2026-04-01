package com.shiyanshiziyuan.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 维修记录DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class RepairRecordDTO {
    private Long id;
    
    // 关联的报修工单ID
    private Long repairId;
    
    // 维修人员ID
    private Long maintainerId;
    
    // 维修人员姓名
    private String maintainerName;
    
    // 维修内容
    private String repairContent;
    
    // 更换配件
    private String replacementParts;
    
    // 维修费用
    private BigDecimal cost;
    
    // 创建时间
    private LocalDateTime createTime;
}
