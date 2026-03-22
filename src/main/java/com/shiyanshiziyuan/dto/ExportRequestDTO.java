package com.shiyanshiziyuan.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 导出请求DTO
 */
@Data
public class ExportRequestDTO {
    /**
     * 导出类型：reservation/usage/violation/user/statistics
     */
    private String type;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * 资源类型：lab_room/equipment/consumable
     */
    private String resourceType;

    /**
     * 用户ID（可选）
     */
    private Long userId;

    /**
     * 状态（可选）
     */
    private String status;
}