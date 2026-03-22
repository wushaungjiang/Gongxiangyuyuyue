package com.shiyanshiziyuan.interceptor.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 设备维护计划实体类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "t_equipment_maintenance")
public class EquipmentMaintenanceDO extends BaseEntity {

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
     * 维护类型（1日常保养 2定期维护 3故障维修 4校准检测）
     */
    @Column(name = "maintenance_type", length = 1)
    private String maintenanceType;

    /**
     * 维护内容
     */
    @Column(name = "maintenance_content", length = 1000)
    private String maintenanceContent;

    /**
     * 计划维护日期
     */
    @Column(name = "plan_date")
    private java.time.LocalDate planDate;

    /**
     * 实际维护日期
     */
    @Column(name = "actual_date")
    private java.time.LocalDate actualDate;

    /**
     * 维护人ID
     */
    @Column(name = "maintainer_id")
    private Long maintainerId;

    /**
     * 维护人姓名
     */
    @Column(name = "maintainer_name", length = 50)
    private String maintainerName;

    /**
     * 维护结果（1正常 2需维修 3已维修 4报废）
     */
    @Column(name = "result", length = 1)
    private String result;

    /**
     * 维护说明
     */
    @Column(name = "result_desc", length = 500)
    private String resultDesc;

    /**
     * 状态（0待维护 1维护中 2已完成）
     */
    @Column(name = "status", length = 1)
    private String status;

    /**
     * 下次维护日期
     */
    @Column(name = "next_maintenance_date")
    private java.time.LocalDate nextMaintenanceDate;
}