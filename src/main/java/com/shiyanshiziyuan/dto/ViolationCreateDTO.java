package com.shiyanshiziyuan.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 创建违规记录DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class ViolationCreateDTO {
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @NotBlank(message = "资源类型不能为空")
    private String resourceType;

    @NotNull(message = "资源ID不能为空")
    private Long resourceId;

    @NotBlank(message = "违规类型不能为空")
    private String violationType;

    @NotBlank(message = "违规描述不能为空")
    private String violationDesc;

    @NotBlank(message = "处罚措施不能为空")
    private String penalty;

    private String remark;
}