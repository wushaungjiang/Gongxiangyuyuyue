package com.shiyanshiziyuan.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * 创建/更新公告DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class AnnouncementCreateDTO {
    private Long id;

    @NotBlank(message = "标题不能为空")
    private String title;

    @NotBlank(message = "内容不能为空")
    private String content;

    @NotBlank(message = "公告类型不能为空")
    private String type;

    private String status = "0"; // 默认草稿状态

    private Boolean isTop = false; // 是否置顶
}