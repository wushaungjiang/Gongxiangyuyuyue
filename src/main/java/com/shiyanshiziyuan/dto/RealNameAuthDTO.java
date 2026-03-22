package com.shiyanshiziyuan.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 实名认证DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class RealNameAuthDTO {
    private String realName;
    private String idCard; // 身份证号
    private String studentNo; // 学号（学生）
    private String teacherNo; // 工号（教师）
    private Long departmentId;
    private String departmentName;
    private String major; // 专业（学生）
    private String className; // 班级（学生）
    private String phone;
    private String email;
    private String idCardFront; // 身份证正面照
    private String idCardBack; // 身份证背面照
    private String studentCard; // 学生证照片
    private String workCard; // 工作证照片
}