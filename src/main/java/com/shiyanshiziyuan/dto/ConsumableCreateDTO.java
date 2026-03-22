package com.shiyanshiziyuan.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 耗材创建DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class ConsumableCreateDTO {

    /**
     * 耗材名称
     */
    @NotBlank(message = "耗材名称不能为空")
    private String consumableName;

    /**
     * 耗材编号
     */
    private String consumableCode;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 所属院系ID
     */
    @NotNull(message = "所属院系不能为空")
    private Long deptId;

    /**
     * 规格型号
     */
    private String specification;

    /**
     * 计量单位
     */
    private String unit;

    /**
     * 库存数量
     */
    private Integer stockQuantity = 0;

    /**
     * 库存预警阈值
     */
    private Integer warningThreshold = 0;

    /**
     * 耗材图片路径
     */
    private String imageUrl;

    /**
     * 负责人ID
     */
    private Long managerId;

    /**
     * 备注
     */
    private String remark;

}