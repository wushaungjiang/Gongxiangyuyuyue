package com.shiyanshiziyuan.interceptor.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 设备损耗实体类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "t_equipment_damage")
public class EquipmentDamageDO extends BaseEntity {

    /**
     * 设备ID
     */
    @Column(name = "equipment_id", nullable = false)
    private Long equipmentId;

    /**
     * 设备名称
     */
    @Column(name = "equipment_name", length = 100)
    private String equipmentName;

    /**
     * 上报人ID
     */
    @Column(name = "reporter_id", nullable = false)
    private Long reporterId;

    /**
     * 上报人姓名
     */
    @Column(name = "reporter_name", length = 50)
    private String reporterName;

    /**
     * 损坏程度（1轻微 2中度 3严重 4报废）
     */
    @Column(name = "damage_degree", length = 1)
    private String damageDegree;

    /**
     * 损耗描述
     */
    @Column(name = "damage_desc", length = 1000)
    private String damageDesc;

    /**
     * 损耗图片路径
     */
    @Column(name = "image_url", length = 500)
    private String imageUrl;

    /**
     * 处理状态（0待处理 1已处理）
     */
    @Column(name = "status", length = 1)
    private String status;

    /**
     * 处理结果
     */
    @Column(name = "handle_result", length = 500)
    private String handleResult;

    /**
     * 处理备注
     */
    @Column(name = "handle_comment", length = 500)
    private String handleComment;

}