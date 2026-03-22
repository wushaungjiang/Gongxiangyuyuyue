package com.shiyanshiziyuan.dto;

import lombok.Data;

/**
 * 设备查询DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class EquipmentQueryDTO {

    /**
     * 页码（默认第1页）
     */
    private Integer pageNum = 1;

    /**
     * 每页数量（默认10条）
     */
    private Integer pageSize = 10;

    /**
     * 设备名称（模糊查询）
     */
    private String equipmentName;

    /**
     * 设备编号（模糊查询）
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
     * 状态（0正常 1维修中 2已报废）
     */
    private String status;

    /**
     * 供应商
     */
    private String supplier;

}