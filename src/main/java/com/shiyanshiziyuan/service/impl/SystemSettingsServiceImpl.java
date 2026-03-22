package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.dto.SystemSettingsDTO;
import com.shiyanshiziyuan.entity.SystemSettingsDO;
import com.shiyanshiziyuan.repository.SystemSettingsRepository;
import com.shiyanshiziyuan.service.SystemSettingsService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 系统设置服务实现
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Service
public class SystemSettingsServiceImpl implements SystemSettingsService {

    @Autowired
    private SystemSettingsRepository systemSettingsRepository;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public List<SystemSettingsDTO> getAllSettings() {
        List<SystemSettingsDO> list = systemSettingsRepository.findAll();
        return list.stream().map(this::convertToDTO).toList();
    }

    @Override
    public List<SystemSettingsDTO> getSettingsByGroup(String groupName) {
        List<SystemSettingsDO> list = systemSettingsRepository.findByGroupName(groupName);
        return list.stream().map(this::convertToDTO).toList();
    }

    @Override
    public SystemSettingsDTO getByKey(String key) {
        return systemSettingsRepository.findBySettingKey(key)
                .map(this::convertToDTO)
                .orElse(null);
    }

    @Override
    public String getValue(String key) {
        return getValue(key, null);
    }

    @Override
    public String getValue(String key, String defaultValue) {
        return systemSettingsRepository.findBySettingKey(key)
                .map(SystemSettingsDO::getSettingValue)
                .orElse(defaultValue);
    }

    @Override
    public Integer getIntValue(String key, Integer defaultValue) {
        String value = getValue(key);
        if (value == null || value.isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    @Override
    public Boolean getBooleanValue(String key, Boolean defaultValue) {
        String value = getValue(key);
        if (value == null || value.isEmpty()) {
            return defaultValue;
        }
        return "true".equalsIgnoreCase(value) || "1".equals(value);
    }

    @Override
    @Transactional
    public SystemSettingsDTO saveSetting(SystemSettingsDTO dto) {
        SystemSettingsDO entity;
        if (dto.getId() != null) {
            entity = systemSettingsRepository.findById(dto.getId())
                    .orElse(new SystemSettingsDO());
        } else if (dto.getSettingKey() != null) {
            entity = systemSettingsRepository.findBySettingKey(dto.getSettingKey())
                    .orElse(new SystemSettingsDO());
        } else {
            entity = new SystemSettingsDO();
        }

        entity.setSettingKey(dto.getSettingKey());
        entity.setSettingValue(dto.getSettingValue());
        entity.setSettingType(dto.getSettingType());
        entity.setDescription(dto.getDescription());
        entity.setGroupName(dto.getGroupName());

        SystemSettingsDO saved = systemSettingsRepository.save(entity);
        return convertToDTO(saved);
    }

    @Override
    @Transactional
    public void saveSettings(Map<String, String> settings) {
        for (Map.Entry<String, String> entry : settings.entrySet()) {
            SystemSettingsDO entity = systemSettingsRepository.findBySettingKey(entry.getKey())
                    .orElse(new SystemSettingsDO());
            entity.setSettingKey(entry.getKey());
            entity.setSettingValue(entry.getValue());
            systemSettingsRepository.save(entity);
        }
    }

    @Override
    @Transactional
    public void deleteSetting(String key) {
        systemSettingsRepository.findBySettingKey(key)
                .ifPresent(systemSettingsRepository::delete);
    }

    @Override
    @Transactional
    public void initDefaultSettings() {
        Map<String, String[]> defaults = new LinkedHashMap<>();
        
        // 预约相关设置
        defaults.put("reservation.max_days_advance", new String[]{"30", "NUMBER", "最大提前预约天数", "RESERVATION"});
        defaults.put("reservation.max_hours_per_day", new String[]{"8", "NUMBER", "每天最大预约时长", "RESERVATION"});
        defaults.put("reservation.cancel_hours_before", new String[]{"2", "NUMBER", "提前取消预约小时数", "RESERVATION"});
        defaults.put("reservation.auto_approve", new String[]{"false", "BOOLEAN", "是否自动审批", "RESERVATION"});
        
        // 安全相关设置
        defaults.put("safety.confirm_required", new String[]{"true", "BOOLEAN", "是否需要安全须知确认", "SAFETY"});
        defaults.put("safety.confirm_validity_days", new String[]{"30", "NUMBER", "安全须知确认有效期(天)", "SAFETY"});
        
        // 提醒相关设置
        defaults.put("reminder.before_minutes", new String[]{"30", "NUMBER", "预约开始前提醒时间(分钟)", "NOTIFICATION"});
        defaults.put("reminder.overtime_minutes", new String[]{"15", "NUMBER", "超时提醒时间(分钟)", "NOTIFICATION"});
        defaults.put("reminder.email_enabled", new String[]{"true", "BOOLEAN", "是否启用邮件提醒", "NOTIFICATION"});
        defaults.put("reminder.sms_enabled", new String[]{"false", "BOOLEAN", "是否启用短信提醒", "NOTIFICATION"});
        
        // 耗材相关设置
        defaults.put("consumable.low_stock_threshold", new String[]{"10", "NUMBER", "库存预警阈值", "CONSUMABLE"});
        defaults.put("consumable.max_reservation_quantity", new String[]{"100", "NUMBER", "最大预约数量", "CONSUMABLE"});

        for (Map.Entry<String, String[]> entry : defaults.entrySet()) {
            String key = entry.getKey();
            String[] value = entry.getValue();
            
            if (systemSettingsRepository.findBySettingKey(key).isEmpty()) {
                SystemSettingsDO setting = new SystemSettingsDO();
                setting.setSettingKey(key);
                setting.setSettingValue(value[0]);
                setting.setSettingType(value[1]);
                setting.setDescription(value[2]);
                setting.setGroupName(value[3]);
                systemSettingsRepository.save(setting);
            }
        }
    }

    private SystemSettingsDTO convertToDTO(SystemSettingsDO entity) {
        SystemSettingsDTO dto = new SystemSettingsDTO();
        BeanUtils.copyProperties(entity, dto);
        if (entity.getCreateTime() != null) {
            dto.setCreateTime(entity.getCreateTime().format(FORMATTER));
        }
        if (entity.getUpdateTime() != null) {
            dto.setUpdateTime(entity.getUpdateTime().format(FORMATTER));
        }
        return dto;
    }
}