package com.shiyanshiziyuan.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 预约申请VO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class ReservationVO {

    /**
     * 预约ID
     */
    private Long id;

    /**
     * 预约人ID
     */
    private Long userId;

    /**
     * 预约人姓名
     */
    private String userName;

    /**
     * 资源类型（1场地 2设备）
     */
    private String resourceType;

    /**
     * 资源类型名称
     */
    private String resourceTypeName;

    /**
     * 资源ID
     */
    private Long resourceId;

    /**
     * 资源名称
     */
    private String resourceName;

    /**
     * 所属院系ID
     */
    private Long deptId;

    /**
     * 所属院系名称
     */
    private String deptName;

    /**
     * 预约日期
     */
    private LocalDate reservationDate;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * 预约用途
     */
    private String purpose;

    /**
     * 预约状态（0待审批 1已通过 2已驳回 3已取消 4已完成）
     */
    private String status;

    /**
     * 预约状态名称
     */
    private String statusName;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 备注
     */
    private String remark;

    /**
     * 位置
     */
    private String location;

    /**
     * 容量（场地）
     */
    private Integer capacity;

    /**
     * 库存数量（仅耗材）
     */
    private Integer stock;

    /**
     * 可用数量（仅设备）
     */
    private Integer availableQuantity;

    /**
     * 分类名称
     */
    private String categoryName;

    /**
     * 联系人
     */
    private String contactPerson;

    /**
     * 联系电话
     */
    private String contactPhone;

}