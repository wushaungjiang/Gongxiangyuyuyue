package com.shiyanshiziyuan.interceptor.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 资源分类标签实体类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "t_resource_category")
public class ResourceCategoryDO extends BaseEntity {

    /**
     * 分类ID（继承自BaseEntity，无需重复定义）
     */

    /**
     * 分类名称
     */
    @Column(name = "category_name", nullable = false, length = 50)
    private String categoryName;

    /**
     * 资源类型（1场地 2设备 3耗材）
     */
    @Column(name = "resource_type", nullable = false, length = 1)
    private String resourceType;

    /**
     * 显示顺序
     */
    @Column(name = "sort_order")
    private Integer sortOrder;

}