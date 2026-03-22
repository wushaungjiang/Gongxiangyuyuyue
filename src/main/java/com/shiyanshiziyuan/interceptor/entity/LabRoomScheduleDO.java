package com.shiyanshiziyuan.interceptor.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalTime;

/**
 * 实验室开放时间设置实体类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "t_lab_room_schedule")
public class LabRoomScheduleDO extends BaseEntity {

    /**
     * 场地ID
     */
    @Column(name = "room_id", nullable = false)
    private Long roomId;

    /**
     * 星期几（1-7对应周一到周日）
     */
    @Column(name = "week_day", nullable = false)
    private Integer weekDay;

    /**
     * 开放开始时间
     */
    @Column(name = "open_start_time")
    private LocalTime openStartTime;

    /**
     * 开放结束时间
     */
    @Column(name = "open_end_time")
    private LocalTime openEndTime;

    /**
     * 是否开放（0否 1是）
     */
    @Column(name = "is_open", length = 1)
    private String isOpen;

    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;
}
