package com.shiyanshiziyuan.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * 提醒消息DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReminderMessageDTO {
    private Long id;
    private Long reservationId;
    private String reservationType; // VENUE, EQUIPMENT, CONSUMABLE
    private String resourceName;
    private String type; // UPCOMING, OVERDUE, PENDING (兼容type字段)
    private String reminderType; // UPCOMING, OVERDUE, PENDING
    private String message;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer minutesLeft; // 剩余分钟数，负数表示已超时
    private Boolean isRead;
    private LocalDateTime createTime;
    
    /**
     * 获取提醒类型（兼容type和reminderType）
     */
    public String getType() {
        return type != null ? type : reminderType;
    }
    
    /**
     * 设置提醒类型（同时设置type和reminderType）
     */
    public void setType(String type) {
        this.type = type;
        this.reminderType = type;
    }
}