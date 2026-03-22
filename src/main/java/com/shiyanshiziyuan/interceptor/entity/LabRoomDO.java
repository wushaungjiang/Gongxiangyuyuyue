package com.shiyanshiziyuan.interceptor.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 实验室场地实体类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "t_lab_room")
public class LabRoomDO extends BaseEntity {

    /**
     * 场地名称
     */
    @Column(name = "room_name", nullable = false, length = 100)
    private String roomName;

    /**
     * 场地编号
     */
    @Column(name = "room_code", length = 50)
    private String roomCode;

    /**
     * 分类ID
     */
    @Column(name = "category_id")
    private Long categoryId;

    /**
     * 所属院系ID
     */
    @Column(name = "dept_id")
    private Long deptId;

    /**
     * 场地位置
     */
    @Column(name = "location", length = 200)
    private String location;

    /**
     * 面积(平方米)
     */
    @Column(name = "area", precision = 10, scale = 2)
    private BigDecimal area;

    /**
     * 容纳人数
     */
    @Column(name = "capacity")
    private Integer capacity;

    /**
     * 状态（0空闲 1占用 2维护中）
     */
    @Column(name = "status", length = 1)
    private String status;

    /**
     * 是否可跨院系（0否 1是）
     */
    @Column(name = "is_cross_dept", length = 1)
    private String isCrossDept;

    /**
     * 场地图片路径
     */
    @Column(name = "image_url", length = 500)
    private String imageUrl;

    /**
     * 负责人ID
     */
    @Column(name = "manager_id")
    private Long managerId;

}