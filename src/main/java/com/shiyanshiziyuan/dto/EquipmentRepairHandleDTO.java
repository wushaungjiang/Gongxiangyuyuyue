package com.shiyanshiziyuan.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 处理设备报修DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class EquipmentRepairHandleDTO {
    @NotNull(message = "报修ID不能为空")
    private Long repairId;

    @NotBlank(message = "处理状态不能为空")
    private String status; // 1-处理中 2-已完成 3-无法修复

    @NotBlank(message = "处理结果不能为空")
    private String handleResult;
}