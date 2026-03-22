package com.shiyanshiziyuan.interceptor.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 设备报修实体类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "t_equipment_repair")
public class EquipmentRepairDO extends BaseEntity {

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
     * 报修人ID
     */
    @Column(name = "reporter_id", nullable = false)
    private Long reporterId;

    /**
     * 报修人姓名
     */
    @Column(name = "reporter_name", length = 50)
    private String reporterName;

    /**
     * 故障类型（1硬件故障 2软件故障 3网络故障 4其他）
     */
    @Column(name = "fault_type", length = 1)
    private String faultType;

    /**
     * 故障描述
     */
    @Column(name = "fault_desc", length = 500)
    private String faultDesc;

    /**
     * 故障图片（JSON数组）
     */
    @Column(name = "fault_images", length = 1000)
    private String faultImages;

    /**
     * 紧急程度（1一般 2紧急 3非常紧急）
     */
    @Column(name = "urgency", length = 1)
    private String urgency;

    /**
     * 状态（0待处理 1处理中 2已完成 3已关闭）
     */
    @Column(name = "status", length = 1)
    private String status;

    /**
     * 处理人ID
     */
    @Column(name = "handler_id")
    private Long handlerId;

    /**
     * 处理人姓名
     */
    @Column(name = "handler_name", length = 50)
    private String handlerName;

    /**
     * 处理时间
     */
    @Column(name = "handle_time")
    private LocalDateTime handleTime;

    /**
     * 处理结果
     */
    @Column(name = "handle_result", length = 500)
    private String handleResult;

    /**
     * 删除标志（0未删除 1已删除）
     */
    @Column(name = "del_flag", length = 1)
    private String delFlag;
}