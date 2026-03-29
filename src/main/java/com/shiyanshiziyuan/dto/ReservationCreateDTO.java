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
     * 资源类型（1场地 2设备 3耗材）
     */
    @NotBlank(message = "资源类型不能为空")
    private String resourceType;

    /**
     * 资源ID
     */
    @NotNull(message = "资源ID不能为空")
    private Long resourceId;

    /**
     * 预约日期（yyyy-MM-dd格式）
     */
    private String reservationDate;

    /**
     * 开始时间（yyyy-MM-dd HH:mm:ss格式）
     */
    private String startTime;

    /**
     * 结束时间（yyyy-MM-dd HH:mm:ss格式）
     */
    private String endTime;

    /**
     * 预约原因/使用目的
     */
    private String reason;

    /**
     * 参与人数
     */
    private Integer participantCount;

    /**
     * 联系人
     */
    private String contactPerson;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 预约数量（耗材预约时使用）
     */
    private Integer quantity;

    /**
     * 备注
     */
    private String remark;

}