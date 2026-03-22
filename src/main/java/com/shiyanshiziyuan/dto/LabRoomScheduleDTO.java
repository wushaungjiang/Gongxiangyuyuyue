package com.shiyanshiziyuan.dto;

import lombok.Data;

import java.time.LocalTime;

/**
 * 场地开放时间设置DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class LabRoomScheduleDTO {

    /**
     * 计划ID
     */
    private Long id;

    /**
     * 场地ID
     */
    private Long roomId;

    /**
     * 星期几（1-7对应周一到周日）
     */
    private Integer weekDay;

    /**
     * 开放开始时间
     */
    private LocalTime openStartTime;

    /**
     * 开放结束时间
     */
    private LocalTime openEndTime;

    /**
     * 是否开放（0否 1是）
     */
    private String isOpen;

    /**
     * 备注
     */
    private String remark;
}
