package com.shiyanshiziyuan.interceptor.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 角色实体类
 * 对应数据库表：t_role
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "t_role")
public class RoleDO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 角色名称
     */
    @Column(name = "role_name", nullable = false, length = 50)
    private String roleName;

    /**
     * 角色权限字符
     */
    @Column(name = "role_key", nullable = false, length = 50, unique = true)
    private String roleKey;

    /**
     * 显示顺序
     */
    @Column(name = "sort_order")
    private Integer sortOrder;

    /**
     * 角色状态（0正常 1停用）
     */
    @Column(name = "status", length = 1)
    private String status;

}