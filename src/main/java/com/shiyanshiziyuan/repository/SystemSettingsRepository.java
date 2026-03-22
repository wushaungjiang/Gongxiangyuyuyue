package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.entity.SystemSettingsDO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 系统设置Repository
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface SystemSettingsRepository extends JpaRepository<SystemSettingsDO, Long> {

    /**
     * 根据key查询设置
     */
    Optional<SystemSettingsDO> findBySettingKey(String settingKey);

    /**
     * 根据分组查询设置
     */
    List<SystemSettingsDO> findByGroupName(String groupName);

    /**
     * 根据类型查询设置
     */
    List<SystemSettingsDO> findBySettingType(String settingType);
}