package com.shiyanshiziyuan.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 设备更新DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class EquipmentUpdateDTO {

    /**
     * 设备ID
     */
    private Long id;

    /**
     * 设备名称
     */
    @Size(max = 100, message = "设备名称长度不能超过100个字符")
    private String equipmentName;

    /**
     * 设备编号
     */
    @Size(max = 50, message = "设备编号长度不能超过50个字符")
    private String equipmentNo;

    /**
     * 设备分类
     */
    @Size(max = 50, message = "设备分类长度不能超过50个字符")
    private String category;

    /**
     * 所属实验室ID
     */
    private Long labRoomId;

    /**
     * 所属实验室名称
     */
    @Size(max = 100, message = "实验室名称长度不能超过100个字符")
    private String labRoomName;

    /**
     * 规格参数
     */
    @Size(max = 200, message = "规格参数长度不能超过200个字符")
    private String specification;

    /**
     * 供应商
     */
    @Size(max = 100, message = "供应商长度不能超过100个字符")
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
     * 设备图片路径
     */
    @Size(max = 255, message = "图片路径长度不能超过255个字符")
    private String imageUrl;

    /**
     * 所属院系ID
     */
    private Long deptId;

}