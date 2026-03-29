package com.shiyanshiziyuan.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 设备视图对象VO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class EquipmentVO {

    /**
     * 设备ID
     */
    private Long id;

    /**
     * 设备名称
     */
    private String equipmentName;

    /**
     * 设备编号
     */
    private String equipmentNo;

    /**
     * 设备分类
     */
    private String category;

    /**
     * 所属实验室ID
     */
    private Long labRoomId;

    /**
     * 所属实验室名称
     */
    private String labRoomName;

    /**
     * 规格参数
     */
    private String specification;

    /**
     * 供应商
     */
    private String supplier;

    /**
     * 购买价格
     */
    private BigDecimal purchasePrice;

    /**
     * 数量
     */
    private Integer quantity;

    /**
     * 可用数量
     */
    private Integer availableQuantity;

    /**
     * 设备描述
     */
    private String description;

    /**
     * 状态（0正常 1维修中 2已报废）
     */
    private String status;

    /**
     * 状态名称
     */
    private String statusName;

    /**
     * 设备图片路径
     */
    private String imageUrl;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 所属院系ID
     */
    private Long deptId;

    /**
     * 所属院系名称
     */
    private String deptName;

    /**
     * 分类名称
     */
    private String categoryName;

}