package com.shiyanshiziyuan.interceptor.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 维修记录实体类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "t_repair_record")
public class RepairRecordDO extends BaseEntity {

    /**
     * 关联的报修工单ID
     */
    @Column(name = "repair_id", nullable = false)
    private Long repairId;

    /**
     * 设备ID
     */
    @Column(name = "equipment_id")
    private Long equipmentId;

    /**
     * 设备名称
     */
    @Column(name = "equipment_name", length = 100)
    private String equipmentName;

    /**
     * 维修人员ID
     */
    @Column(name = "maintainer_id")
    private Long maintainerId;

    /**
     * 维修人员姓名
     */
    @Column(name = "maintainer_name", length = 50)
    private String maintainerName;

    /**
     * 维修内容
     */
    @Column(name = "repair_content", columnDefinition = "TEXT")
    private String repairContent;

    /**
     * 使用的耗材/更换配件
     */
    @Column(name = "consumables_used", length = 500)
    private String consumablesUsed;

    /**
     * 维修费用
     */
    @Column(name = "repair_cost", precision = 10, scale = 2)
    private BigDecimal repairCost;

    /**
     * 维修开始时间
     */
    @Column(name = "repair_start_time")
    private LocalDateTime repairStartTime;

    /**
     * 维修完成时间
     */
    @Column(name = "repair_end_time")
    private LocalDateTime repairEndTime;

    /**
     * 维修结果（SUCCESS成功 PARTIAL部分修复 FAILED失败 PENDING待继续）
     */
    @Column(name = "repair_result", length = 20)
    private String repairResult;

    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;

    /**
     * 删除标志（0 未删除 1 已删除）
     */
    @Column(name = "del_flag", length = 1)
    private String delFlag;
}