package com.shiyanshiziyuan.interceptor.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户资源收藏实体类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "t_user_favorite", 
    uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "resource_type", "resource_id"}))
public class UserFavoriteDO extends BaseEntity {

    /**
     * 用户 ID
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * 资源类型 (1:场地 2:设备 3:耗材)
     */
    @Column(name = "resource_type", nullable = false, length = 20)
    private String resourceType;

    /**
     * 资源 ID
     */
    @Column(name = "resource_id", nullable = false)
    private Long resourceId;

}
