package com.shiyanshiziyuan.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 设备损耗上报DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class DamageReportDTO {

    /**
     * 设备ID
     */
    @NotNull(message = "设备ID不能为空")
    private Long equipmentId;

    /**
     * 损坏程度（1轻微 2中度 3严重 4报废）
     */
    @NotBlank(message = "损坏程度不能为空")
    private String damageDegree;

    /**
     * 损耗描述
     */
    @NotBlank(message = "损耗描述不能为空")
    private String damageDesc;

    /**
     * 损耗图片路径
     */
    private String imageUrl;

}