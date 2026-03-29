
package com.shiyanshiziyuan.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 维护提醒DTO
 * 用于维护计划到期前的通知提醒
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class MaintenanceReminderDTO {

    private Long id;

    /**
     * 维护计划ID
     */
    private Long planId;

    /**
     * 资源类型（1实验室 2设备 3耗材）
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
     * 计划时间
     */
    private LocalDateTime planTime;

    /**
     * 提醒类型（maintenance维护 warning预警）
     */
    private String reminderType;

    /**
     * 提醒时间
     */
    private LocalDateTime reminderTime;

    /**
     * 提醒内容
     */
    private String reminderContent;

    /**
     * 提醒状态（pending待发送 sent已发送 read已读）
     */
    private String reminderStatus;

    /**
     * 发送时间
     */
    private LocalDateTime sendTime;

    /**
     * 接收人ID
     */
    private Long receiverId;

    /**
     * 接收人姓名
     */
    private String receiverName;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
