package com.shiyanshiziyuan.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 设备维护DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class EquipmentMaintenanceDTO {

    /**
     * 维护ID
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
     * 维护类型（1日常保养 2定期维护 3故障维修 4校准检测）
     */
    private String maintenanceType;

    /**
     * 维护内容
     */
    private String maintenanceContent;

    /**
     * 计划维护日期
     */
    private LocalDate planDate;

    /**
     * 实际维护日期
     */
    private LocalDate actualDate;

    /**
     * 维护人ID
     */
    private Long maintainerId;

    /**
     * 维护人姓名
     */
    private String maintainerName;

    /**
     * 维护结果（1正常 2需维修 3已维修 4报废）
     */
    private String result;

    /**
     * 维护说明
     */
    private String resultDesc;

    /**
     * 状态（0待维护 1维护中 2已完成）
     */
    private String status;

    /**
     * 下次维护日期
     */
    private LocalDate nextMaintenanceDate;
}