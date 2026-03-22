package com.shiyanshiziyuan.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 资源分类数据传输对象
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class CategoryDTO {

    /**
     * 分类名称
     */
    @NotBlank(message = "分类名称不能为空")
    private String categoryName;

    /**
     * 资源类型（LAB-场地, EQUIPMENT-设备, CONSUMABLE-耗材）
     */
    @NotBlank(message = "资源类型不能为空")
    private String type;

    /**
     * 显示顺序
     */
    private Integer sortOrder;
}