package com.shiyanshiziyuan.interceptor.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户实体类
 * 对应数据库表：t_user
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "t_user")
public class UserDO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID（继承自BaseEntity，无需重复定义）
     */

    /**
     * 账号（学号/工号）
     */
    @Column(name = "user_name", nullable = false, length = 50, unique = true)
    private String userName;

    /**
     * 真实姓名
     */
    @Column(name = "real_name", length = 50)
    private String realName;

    /**
     * 密码（加密存储）
     */
    @Column(name = "password", nullable = false, length = 200)
    private String password;

    /**
     * 性别（0男 1女 2未知）
     */
    @Column(name = "gender", length = 1)
    private String gender;

    /**
     * 手机号码
     */
    @Column(name = "phone", length = 20)
    private String phone;

    /**
     * 邮箱
     */
    @Column(name = "email", length = 100)
    private String email;

    /**
     * 院系ID
     */
    @Column(name = "dept_id")
    private Long deptId;

    /**
     * 帐号状态（0正常 1停用）
     */
    @Column(name = "status", length = 1)
    private String status;

    /**
     * 头像路径
     */
    @Column(name = "avatar", length = 255)
    private String avatar;

    /**
     * 删除标志（0未删除 1已删除）
     */
    @Column(name = "del_flag", length = 1)
    private String delFlag;

    /**
     * 最后登录时间
     */
    @Column(name = "last_login_time")
    private LocalDateTime lastLoginTime;

    /**
     * 身份证号
     */
    @Column(name = "id_card", length = 18)
    private String idCard;

    /**
     * 实名认证状态（0未认证 1待审核 2已认证 3认证失败）
     */
    @Column(name = "auth_status", length = 1)
    private String authStatus;

    /**
     * 实名认证时间
     */
    @Column(name = "auth_time")
    private LocalDateTime authTime;

    /**
     * 学生/教师类型（1学生 2教师）
     */
    @Column(name = "user_type", length = 1)
    private String userType;

}