package com.shiyanshiziyuan.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 预约申请查询DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class ReservationQueryDTO {

    /**
     * 页码
     */
    private Integer pageNum = 1;

    /**
     * 每页数量
     */
    private Integer pageSize = 10;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户姓名（模糊查询）
     */
    private String userName;

    /**
     * 资源类型（1场地 2设备）
     */
    private String resourceType;

    /**
     * 资源ID
     */
    private Long resourceId;

    /**
     * 资源名称（模糊查询）
     */
    private String resourceName;

    /**
     * 院系ID
     */
    private Long deptId;

    /**
     * 预约状态（0待审批 1已通过 2已驳回 3已取消 4已完成）
     */
    private String status;

    /**
     * 开始时间（查询范围起始）
     */
    private LocalDateTime startTime;

    /**
     * 结束时间（查询范围结束）
     */
    private LocalDateTime endTime;

}