package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.dto.SystemSettingsDTO;
import java.util.List;
import java.util.Map;

/**
 * 系统设置服务接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
public interface SystemSettingsService {

    /**
     * 获取所有设置
     */
    List<SystemSettingsDTO> getAllSettings();

    /**
     * 根据分组获取设置
     */
    List<SystemSettingsDTO> getSettingsByGroup(String groupName);

    /**
     * 根据key获取设置
     */
    SystemSettingsDTO getByKey(String key);

    /**
     * 获取设置值
     */
    String getValue(String key);

    /**
     * 获取设置值（带默认值）
     */
    String getValue(String key, String defaultValue);

    /**
     * 获取整数设置值
     */
    Integer getIntValue(String key, Integer defaultValue);

    /**
     * 获取布尔设置值
     */
    Boolean getBooleanValue(String key, Boolean defaultValue);

    /**
     * 保存设置
     */
    SystemSettingsDTO saveSetting(SystemSettingsDTO dto);

    /**
     * 批量保存设置
     */
    void saveSettings(Map<String, String> settings);

    /**
     * 删除设置
     */
    void deleteSetting(String key);

    /**
     * 初始化默认设置
     */
    void initDefaultSettings();
}