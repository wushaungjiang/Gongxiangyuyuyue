package com.shiyanshiziyuan.interceptor.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 实验安全须知实体类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "t_safety_knowledge")
public class SafetyKnowledgeDO extends BaseEntity {

    /**
     * 须知标题
     */
    @Column(name = "title", nullable = false, length = 200)
    private String title;

    /**
     * 须知类型（1实验室安全 2设备操作安全 3化学品安全 4消防安全 5其他）
     */
    @Column(name = "knowledge_type", length = 1)
    private String knowledgeType;

    /**
     * 须知内容
     */
    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    /**
     * 适用资源类型（1场地 2设备 3全部）
     */
    @Column(name = "resource_type", length = 1)
    private String resourceType;

    /**
     * 适用资源ID（为空表示通用须知）
     */
    @Column(name = "resource_id")
    private Long resourceId;

    /**
     * 是否必须确认（0否 1是）
     */
    @Column(name = "is_required", length = 1)
    private String isRequired;

    /**
     * 排序号
     */
    @Column(name = "sort_order")
    private Integer sortOrder;

    /**
     * 状态（0禁用 1启用）
     */
    @Column(name = "status", length = 1)
    private String status;
}