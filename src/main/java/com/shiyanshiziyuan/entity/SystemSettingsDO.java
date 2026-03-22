package com.shiyanshiziyuan.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 系统设置实体
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@Entity
@Table(name = "t_system_settings")
public class SystemSettingsDO {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "setting_key", length = 100, unique = true, nullable = false)
    private String settingKey;

    @Column(name = "setting_value", columnDefinition = "TEXT")
    private String settingValue;

    @Column(name = "setting_type", length = 50)
    private String settingType; // STRING, NUMBER, BOOLEAN, JSON

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "group_name", length = 50)
    private String groupName; // RESERVATION, SECURITY, NOTIFICATION, etc.

    @Column(name = "create_time")
    private LocalDateTime createTime;

    @Column(name = "update_time")
    private LocalDateTime updateTime;

    @PrePersist
    public void prePersist() {
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.updateTime = LocalDateTime.now();
    }
}