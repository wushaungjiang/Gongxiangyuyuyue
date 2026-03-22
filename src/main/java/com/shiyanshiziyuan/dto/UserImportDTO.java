package com.shiyanshiziyuan.dto;

import lombok.Data;

import java.util.List;

/**
 * 用户批量导入DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class UserImportDTO {
    private String username;
    private String password;
    private String realName;
    private String phone;
    private String email;
    private String userType; // student-学生 teacher-教师
    private String studentNo; // 学号
    private String teacherNo; // 工号
    private Long departmentId;
    private String departmentName;
    private String major; // 专业
    private String className; // 班级
}