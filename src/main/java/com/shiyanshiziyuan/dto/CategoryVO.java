package com.shiyanshiziyuan.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 资源分类视图对象
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class CategoryVO {

    /**
     * 分类ID
     */
    private Long id;

    /**
     * 分类名称
     */
    private String categoryName;

    /**
     * 资源类型（LAB-场地, EQUIPMENT-设备, CONSUMABLE-耗材）
     */
    private String type;

    /**
     * 显示顺序
     */
    private Integer sortOrder;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}