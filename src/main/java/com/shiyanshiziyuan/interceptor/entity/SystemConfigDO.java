package com.shiyanshiziyuan.interceptor.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 系统配置实体类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "t_system_config")
public class SystemConfigDO extends BaseEntity {

    /**
     * 配置ID（继承自BaseEntity，无需重复定义）
     */

    /**
     * 配置键
     */
    @Column(name = "config_key", nullable = false, length = 100, unique = true)
    private String configKey;

    /**
     * 配置值
     */
    @Column(name = "config_value", length = 500)
    private String configValue;

    /**
     * 配置描述
     */
    @Column(name = "config_desc", length = 200)
    private String configDesc;
}