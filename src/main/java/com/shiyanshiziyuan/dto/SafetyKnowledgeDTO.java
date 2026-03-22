package com.shiyanshiziyuan.dto;

import lombok.Data;

/**
 * 安全须知DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class SafetyKnowledgeDTO {

    /**
     * 须知ID
     */
    private Long id;

    /**
     * 须知标题
     */
    private String title;

    /**
     * 须知类型（1实验室安全 2设备操作安全 3化学品安全 4消防安全 5其他）
     */
    private String knowledgeType;

    /**
     * 须知内容
     */
    private String content;

    /**
     * 适用资源类型（1场地 2设备 3全部）
     */
    private String resourceType;

    /**
     * 适用资源ID
     */
    private Long resourceId;

    /**
     * 是否必须确认（0否 1是）
     */
    private String isRequired;

    /**
     * 排序号
     */
    private Integer sortOrder;

    /**
     * 状态（0禁用 1启用）
     */
    private String status;
}