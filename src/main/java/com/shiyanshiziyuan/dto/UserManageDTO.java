package com.shiyanshiziyuan.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户管理DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserManageDTO {
    
    /**
     * 用户ID
     */
    private Long id;
    
    /**
     * 用户名
     */
    private String username;

    /**
     * 真实姓名
     */
    private String realName;
    
    /**
     * 学号/工号
     */
    private String studentNo;

    /**
     * 学号/工号（前端字段别名）
     */
    private String userNo;
    
    /**
     * 邮箱
     */
    private String email;
    
    /**
     * 手机号
     */
    private String phone;
    
    /**
     * 院系ID
     */
    private Long deptId;
    
    /**
     * 院系名称
     */
    private String deptName;
    
    /**
     * 角色ID
     */
    private Long roleId;

    /**
     * 角色标识（如student、teacher、admin）
     */
    private String roleKey;

    /**
     * 角色名称
     */
    private String roleName;
    
    /**
     * 状态：0-禁用，1-正常
     */
    private Integer status;
    
    /**
     * 是否实名认证
     */
    private Boolean verified;
    
    /**
     * 违规次数
     */
    private Integer violationCount;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 创建时间（前端字段别名）
     */
    private LocalDateTime createdAt;
    
    /**
     * 最后登录时间
     */
    private LocalDateTime lastLoginTime;
    
    /**
     * 备注
     */
    private String remark;

    /**
     * 密码（创建用户时使用）
     */
    private String password;
}