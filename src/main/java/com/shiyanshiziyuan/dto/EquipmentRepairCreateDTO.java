package com.shiyanshiziyuan.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 创建设备报修DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class EquipmentRepairCreateDTO {
    @NotNull(message = "设备ID不能为空")
    private Long equipmentId;

    @NotBlank(message = "故障类型不能为空")
    private String faultType;

    @NotBlank(message = "故障描述不能为空")
    private String faultDesc;

    private String faultImages; // 故障图片，多个用逗号分隔
}