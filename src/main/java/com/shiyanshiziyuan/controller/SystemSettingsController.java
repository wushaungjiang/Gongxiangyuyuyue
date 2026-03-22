package com.shiyanshiziyuan.controller;

import com.shiyanshiziyuan.common.Result;
import com.shiyanshiziyuan.dto.SystemSettingsDTO;
import com.shiyanshiziyuan.service.SystemSettingsService;
import com.shiyanshiziyuan.annotation.RequireRole;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 系统设置Controller
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@RestController
@RequestMapping("/api/system-settings")
public class SystemSettingsController {

    @Autowired
    private SystemSettingsService systemSettingsService;

    /**
     * 获取所有设置（管理员）
     */
    @GetMapping
    @RequireRole("ADMIN")
    public Result<List<SystemSettingsDTO>> getAllSettings() {
        List<SystemSettingsDTO> result = systemSettingsService.getAllSettings();
        return Result.success(result);
    }

    /**
     * 根据分组获取设置
     */
    @GetMapping("/group/{groupName}")
    @RequireRole("ADMIN")
    public Result<List<SystemSettingsDTO>> getSettingsByGroup(@PathVariable String groupName) {
        List<SystemSettingsDTO> result = systemSettingsService.getSettingsByGroup(groupName);
        return Result.success(result);
    }

    /**
     * 根据key获取设置
     */
    @GetMapping("/key/{key}")
    public Result<SystemSettingsDTO> getByKey(@PathVariable String key) {
        SystemSettingsDTO result = systemSettingsService.getByKey(key);
        return Result.success(result);
    }

    /**
     * 获取设置值
     */
    @GetMapping("/value/{key}")
    public Result<String> getValue(@PathVariable String key) {
        String value = systemSettingsService.getValue(key);
        return Result.success(value);
    }

    /**
     * 保存设置（管理员）
     */
    @PostMapping
    @RequireRole("ADMIN")
    public Result<SystemSettingsDTO> saveSetting(@RequestBody SystemSettingsDTO dto) {
        SystemSettingsDTO result = systemSettingsService.saveSetting(dto);
        return Result.success(result);
    }

    /**
     * 批量保存设置（管理员）
     */
    @PostMapping("/batch")
    @RequireRole("ADMIN")
    public Result<Void> saveSettings(@RequestBody Map<String, String> settings) {
        systemSettingsService.saveSettings(settings);
        return Result.success(null);
    }

    /**
     * 删除设置（管理员）
     */
    @DeleteMapping("/key/{key}")
    @RequireRole("ADMIN")
    public Result<Void> deleteSetting(@PathVariable String key) {
        systemSettingsService.deleteSetting(key);
        return Result.success(null);
    }

    /**
     * 初始化默认设置（管理员）
     */
    @PostMapping("/init-defaults")
    @RequireRole("ADMIN")
    public Result<Void> initDefaultSettings() {
        systemSettingsService.initDefaultSettings();
        return Result.success(null);
    }
}