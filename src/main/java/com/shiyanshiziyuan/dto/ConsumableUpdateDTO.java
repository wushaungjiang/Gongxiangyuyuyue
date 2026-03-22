package com.shiyanshiziyuan.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 耗材更新DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class ConsumableUpdateDTO {

    /**
     * 耗材ID
     */
    @NotNull(message = "耗材ID不能为空")
    private Long id;

    /**
     * 耗材名称
     */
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
    private Integer stockQuantity;

    /**
     * 库存预警阈值
     */
    private Integer warningThreshold;

    /**
     * 状态（0正常 1缺货）
     */
    private String status;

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