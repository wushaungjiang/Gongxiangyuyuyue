package com.shiyanshiziyuan.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户视图对象
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserVO {

    /**
     * 用户ID
     */
    private Long id;

    /**
     * 账号（学号/工号）
     */
    private String userName;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 性别（0男 1女 2未知）
     */
    private String gender;

    /**
     * 手机号码
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 院系ID
     */
    private Long deptId;

    /**
     * 院系名称
     */
    private String deptName;

    /**
     * 帐号状态（0正常 1停用）
     */
    private String status;

    /**
     * 头像路径
     */
    private String avatar;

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

    /**
     * 身份证号
     */
    private String idCard;

    /**
     * 实名认证状态（0未认证 1待审核 2已认证 3认证失败）
     */
    private String authStatus;

    /**
     * 实名认证时间
     */
    private LocalDateTime authTime;

    /**
     * 最后登录时间
     */
    private LocalDateTime lastLoginTime;

    /**
     * 角色列表
     */
    private List<RoleVO> roles;

    /**
     * 角色视图对象
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RoleVO {
        /**
         * 角色ID
         */
        private Long id;

        /**
         * 角色名称
         */
        private String roleName;

        /**
         * 角色权限字符
         */
        private String roleKey;
    }

}