package com.shiyanshiziyuan.dto;

import lombok.Data;

/**
 * 耗材查询DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class ConsumableQueryDTO {

    /**
     * 当前页码
     */
    private Integer pageNum = 1;

    /**
     * 每页数量
     */
    private Integer pageSize = 10;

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
     * 状态（0正常 1缺货）
     */
    private String status;

    /**
     * 规格型号
     */
    private String specification;

}