package com.shiyanshiziyuan.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 场地创建DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class LabRoomCreateDTO {

    /**
     * 场地名称
     */
    @NotBlank(message = "场地名称不能为空")
    @Size(max = 100, message = "场地名称长度不能超过100个字符")
    private String roomName;

    /**
     * 场地编号
     */
    @Size(max = 50, message = "场地编号长度不能超过50个字符")
    private String roomCode;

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
     * 场地位置
     */
    @Size(max = 200, message = "场地位置长度不能超过200个字符")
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
     * 是否可跨院系（0否 1是）
     */
    private String isCrossDept;

    /**
     * 场地图片路径
     */
    @Size(max = 500, message = "图片路径长度不能超过500个字符")
    private String imageUrl;

    /**
     * 负责人ID
     */
    private Long managerId;

    /**
     * 备注
     */
    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String remark;

}