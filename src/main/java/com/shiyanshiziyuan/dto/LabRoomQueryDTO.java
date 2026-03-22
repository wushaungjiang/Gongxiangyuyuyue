package com.shiyanshiziyuan.dto;

import lombok.Data;

/**
 * 场地查询DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class LabRoomQueryDTO {

    /**
     * 场地名称（模糊查询）
     */
    private String roomName;

    /**
     * 场地编号（模糊查询）
     */
    private String roomCode;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 所属院系ID
     */
    private Long deptId;

    /**
     * 状态（0空闲 1占用 2维护中）
     */
    private String status;

    /**
     * 是否可跨院系（0否 1是）
     */
    private String isCrossDept;

    /**
     * 页码
     */
    private Integer pageNum = 1;

    /**
     * 每页大小
     */
    private Integer pageSize = 10;

}