package com.shiyanshiziyuan.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 使用登记VO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class UsageRecordVO {

    /**
     * 登记ID
     */
    private Long id;

    /**
     * 使用人ID
     */
    private Long userId;

    /**
     * 使用人姓名
     */
    private String userName;

    /**
     * 资源类型（1场地 2设备）
     */
    private String resourceType;

    /**
     * 资源类型名称
     */
    private String resourceTypeName;

    /**
     * 资源ID
     */
    private Long resourceId;

    /**
     * 资源名称
     */
    private String resourceName;

    /**
     * 使用开始时间
     */
    private LocalDateTime startTime;

    /**
     * 使用结束时间
     */
    private LocalDateTime endTime;

    /**
     * 使用内容
     */
    private String usageContent;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

}