package com.shiyanshiziyuan.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 耗材视图对象VO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class ConsumableVO {

    /**
     * 耗材ID
     */
    private Long id;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 分类名称
     */
    private String categoryName;

    /**
     * 所属院系ID
     */
    private Long deptId;

    /**
     * 所属院系名称
     */
    private String deptName;

    /**
     * 耗材名称
     */
    private String consumableName;

    /**
     * 耗材编号
     */
    private String consumableCode;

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
     * 是否库存预警
     */
    private Boolean isWarning;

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
     * 负责人姓名
     */
    private String managerName;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 备注
     */
    private String remark;

    /**
     * 单次最大领用数量
     */
    private Integer maxReservation;

    /**
     * 每日最大领用数量
     */
    private Integer dailyLimit;

}