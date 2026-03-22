package com.shiyanshiziyuan.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 安全须知确认实体
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@Entity
@Table(name = "t_safety_confirm")
public class SafetyConfirmDO {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Column(name = "user_name", length = 100)
    private String userName;
    
    @Column(name = "safety_type", length = 50, nullable = false)
    private String safetyType; // LAB, EQUIPMENT, CHEMICAL, GENERAL
    
    @Column(name = "safety_version", length = 50)
    private String safetyVersion;
    
    @Column(name = "confirm_time", nullable = false)
    private LocalDateTime confirmTime;
    
    @Column(name = "expire_time")
    private LocalDateTime expireTime;
    
    @Column(name = "ip_address", length = 50)
    private String ipAddress;
    
    @Column(name = "device_info", length = 500)
    private String deviceInfo;
    
    @Column(name = "is_valid")
    private Boolean isValid = true;
    
    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;
    
    @Column(name = "update_time")
    private LocalDateTime updateTime;
    
    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
}