package com.shiyanshiziyuan.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 预约申请创建DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class ReservationCreateDTO {

    /**
     * 资源类型（1场地 2设备）
     */
    @NotBlank(message = "资源类型不能为空")
    private String resourceType;

    /**
     * 资源ID
     */
    @NotNull(message = "资源ID不能为空")
    private Long resourceId;

    /**
     * 开始时间
     */
    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;

    /**
     * 预约用途
     */
    @NotBlank(message = "预约用途不能为空")
    private String purpose;

    /**
     * 备注
     */
    private String remark;

}