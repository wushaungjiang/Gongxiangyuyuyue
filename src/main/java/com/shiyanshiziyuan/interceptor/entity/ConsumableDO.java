package com.shiyanshiziyuan.interceptor.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 实验耗材实体类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "t_consumable")
public class ConsumableDO extends BaseEntity {

    /**
     * 耗材名称
     */
    @Column(name = "consumable_name", nullable = false, length = 100)
    private String consumableName;

    /**
     * 耗材编号
     */
    @Column(name = "consumable_code", length = 50)
    private String consumableCode;

    /**
     * 耗材编号（旧字段）
     */
    @Column(name = "consumable_no", length = 50)
    private String consumableNo;

    /**
     * 分类ID
     */
    @Column(name = "category_id")
    private Long categoryId;

    /**
     * 分类名称（冗余字段）
     */
    @Column(name = "category", length = 50)
    private String category;

    /**
     * 所属院系ID
     */
    @Column(name = "dept_id")
    private Long deptId;

    /**
     * 规格型号
     */
    @Column(name = "specification", length = 200)
    private String specification;

    /**
     * 计量单位
     */
    @Column(name = "unit", length = 20)
    private String unit;

    /**
     * 库存数量
     */
    @Column(name = "stock_quantity")
    private Integer stockQuantity = 0;

    /**
     * 库存预警阈值
     */
    @Column(name = "warning_threshold")
    private Integer warningThreshold = 0;

    /**
     * 预警数量（旧字段，兼容用）
     */
    @Column(name = "warning_quantity", precision = 10, scale = 2)
    private java.math.BigDecimal warningQuantity;

    /**
     * 状态（0正常 1缺货）
     */
    @Column(name = "status", length = 1)
    private String status = "0";

    /**
     * 耗材图片路径
     */
    @Column(name = "image_url", length = 500)
    private String imageUrl;

    /**
     * 负责人ID
     */
    @Column(name = "manager_id")
    private Long managerId;

    /**
     * 单价
     */
    @Column(name = "price", precision = 10, scale = 2)
    private java.math.BigDecimal price;

    /**
     * 供应商
     */
    @Column(name = "supplier", length = 100)
    private String supplier;

    /**
     * 单次最大领用数量
     */
    @Column(name = "max_reservation")
    private Integer maxReservation;

    /**
     * 每日最大领用数量
     */
    @Column(name = "daily_limit")
    private Integer dailyLimit;

    /**
     * 获取库存（兼容方法）
     */
    public Integer getStock() {
        return this.stockQuantity;
    }

    /**
     * 设置库存（兼容方法）
     */
    public void setStock(Integer stock) {
        this.stockQuantity = stock;
    }

}