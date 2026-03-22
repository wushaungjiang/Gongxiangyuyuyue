package com.shiyanshiziyuan.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 超时提醒DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class OvertimeReminderDTO {

    /**
     * 提醒ID
     */
    private Long id;

    /**
     * 预约ID
     */
    private Long reservationId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户姓名
     */
    private String userName;

    /**
     * 资源类型（1场地 2设备 3耗材）
     */
    private String resourceType;

    /**
     * 资源ID
     */
    private Long resourceId;

    /**
     * 资源名称
     */
    private String resourceName;

    /**
     * 提醒类型（1即将到期 2已超时）
     */
    private String reminderType;

    /**
     * 提醒内容
     */
    private String reminderContent;

    /**
     * 提醒时间
     */
    private LocalDateTime reminderTime;

    /**
     * 是否已读（0未读 1已读）
     */
    private String isRead;

    /**
     * 状态（0有效 1已处理）
     */
    private String status;
}