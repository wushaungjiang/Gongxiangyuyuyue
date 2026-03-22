package com.shiyanshiziyuan.interceptor.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 实验设备实体类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "t_equipment")
public class EquipmentDO extends BaseEntity {

    /**
     * 设备ID（继承自BaseEntity，无需重复定义）
     */

    /**
     * 设备名称
     */
    @Column(name = "equipment_name", nullable = false, length = 100)
    private String equipmentName;

    /**
     * 设备编号
     */
    @Column(name = "equipment_no", length = 50)
    private String equipmentNo;

    /**
     * 设备分类
     */
    @Column(name = "category", length = 50)
    private String category;

    /**
     * 所属实验室ID
     */
    @Column(name = "lab_room_id")
    private Long labRoomId;

    /**
     * 所属实验室名称
     */
    @Column(name = "lab_room_name", length = 100)
    private String labRoomName;

    /**
     * 规格参数
     */
    @Column(name = "specification", length = 200)
    private String specification;

    /**
     * 供应商
     */
    @Column(name = "supplier", length = 100)
    private String supplier;

    /**
     * 购买价格
     */
    @Column(name = "purchase_price", precision = 10, scale = 2)
    private BigDecimal purchasePrice;

    /**
     * 数量
     */
    @Column(name = "quantity")
    private Integer quantity = 1;

    /**
     * 可用数量
     */
    @Column(name = "available_quantity")
    private Integer availableQuantity = 1;

    /**
     * 设备描述
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * 状态（0正常 1维修中 2已报废）
     */
    @Column(name = "status", length = 1)
    private String status = "0";

    /**
     * 设备图片路径
     */
    @Column(name = "image_url", length = 255)
    private String imageUrl;

    /**
     * 所属院系ID
     */
    @Column(name = "dept_id")
    private Long deptId;

    /**
     * 是否支持跨院系预约（0否 1是）
     */
    @Column(name = "is_cross_dept", length = 1)
    private String isCrossDept;

    /**
     * 负责人ID
     */
    @Column(name = "manager_id")
    private Long managerId;

}