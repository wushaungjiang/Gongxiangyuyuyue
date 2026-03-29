package com.shiyanshiziyuan.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 场地视图对象VO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class LabRoomVO {

    /**
     * 场地ID
     */
    private Long id;

    /**
     * 场地名称
     */
    private String roomName;

    /**
     * 场地编号
     */
    private String roomCode;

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
     * 院系名称
     */
    private String deptName;

    /**
     * 场地位置
     */
    private String location;

    /**
     * 面积(平方米)
     */
    private BigDecimal area;

    /**
     * 容纳人数
     */
    private Integer capacity;

    /**
     * 状态（0空闲 1占用 2维护中）
     */
    private String status;

    /**
     * 状态描述
     */
    private String statusDesc;

    /**
     * 是否可跨院系（0否 1是）
     */
    private String isCrossDept;

    /**
     * 是否可跨院系描述
     */
    private String isCrossDeptDesc;

    /**
     * 开放时间
     */
    private String openTime;

    /**
     * 关闭时间
     */
    private String closeTime;

    /**
     * 设施配置
     */
    private String facilities;

    /**
     * 场地描述
     */
    private String description;

    /**
     * 场地图片路径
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

}