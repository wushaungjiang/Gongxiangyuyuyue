package com.shiyanshiziyuan.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 设备损耗VO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class EquipmentDamageVO {

    /**
     * 损耗ID
     */
    private Long id;

    /**
     * 设备ID
     */
    private Long equipmentId;

    /**
     * 设备名称
     */
    private String equipmentName;

    /**
     * 上报人ID
     */
    private Long reporterId;

    /**
     * 上报人姓名
     */
    private String reporterName;

    /**
     * 损坏程度（1轻微 2中度 3严重 4报废）
     */
    private String damageDegree;

    /**
     * 损耗描述
     */
    private String damageDesc;

    /**
     * 损耗图片路径
     */
    private String imageUrl;

    /**
     * 处理状态（0待处理 1已处理）
     */
    private String status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

}