package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.dto.EquipmentMaintenanceDTO;
import com.shiyanshiziyuan.interceptor.entity.EquipmentMaintenanceDO;
import com.shiyanshiziyuan.repository.EquipmentMaintenanceRepository;
import com.shiyanshiziyuan.service.EquipmentMaintenanceService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 设备维护Service实现
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Service
public class EquipmentMaintenanceServiceImpl implements EquipmentMaintenanceService {

    @Autowired
    private EquipmentMaintenanceRepository equipmentMaintenanceRepository;

    @Override
    @Transactional
    public EquipmentMaintenanceDO createMaintenancePlan(EquipmentMaintenanceDTO dto) {
        EquipmentMaintenanceDO maintenanceDO = new EquipmentMaintenanceDO();
        BeanUtils.copyProperties(dto, maintenanceDO);
        maintenanceDO.setStatus("PENDING");
        maintenanceDO.setCreateTime(LocalDateTime.now());
        maintenanceDO.setUpdateTime(LocalDateTime.now());
        return equipmentMaintenanceRepository.save(maintenanceDO);
    }

    @Override
    @Transactional
    public EquipmentMaintenanceDO updateMaintenancePlan(Long id, EquipmentMaintenanceDTO dto) {
        EquipmentMaintenanceDO maintenanceDO = equipmentMaintenanceRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("维护计划不存在"));
        BeanUtils.copyProperties(dto, maintenanceDO, "id", "createTime", "status");
        maintenanceDO.setUpdateTime(LocalDateTime.now());
        return equipmentMaintenanceRepository.save(maintenanceDO);
    }

    @Override
    @Transactional
    public void deleteMaintenancePlan(Long id) {
        equipmentMaintenanceRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void completeMaintenance(Long id, String result, Long maintainerId) {
        EquipmentMaintenanceDO maintenanceDO = equipmentMaintenanceRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("维护计划不存在"));
        maintenanceDO.setStatus("2"); // 已完成
        maintenanceDO.setActualDate(LocalDate.now());
        maintenanceDO.setResult(result);
        maintenanceDO.setMaintainerId(maintainerId);
        maintenanceDO.setUpdateTime(LocalDateTime.now());
        equipmentMaintenanceRepository.save(maintenanceDO);
    }

    @Override
    public List<EquipmentMaintenanceDO> getMaintenanceByEquipmentId(Long equipmentId) {
        return equipmentMaintenanceRepository.findByEquipmentIdOrderByPlanDateDesc(equipmentId);
    }

    @Override
    public List<EquipmentMaintenanceDO> getPendingMaintenance() {
        return equipmentMaintenanceRepository.findByStatusOrderByPlanDateAsc("PENDING");
    }

    @Override
    public List<EquipmentMaintenanceDO> getUpcomingMaintenance() {
        LocalDate today = LocalDate.now();
        LocalDate endDate = today.plusDays(7);
        return equipmentMaintenanceRepository.findByStatusAndPlanDateBetweenOrderByPlanDateAsc("PENDING", today, endDate);
    }

    @Override
    public EquipmentMaintenanceDO getMaintenanceById(Long id) {
        return equipmentMaintenanceRepository.findById(id).orElse(null);
    }

    @Override
    public List<EquipmentMaintenanceDO> getMaintenanceByDateRange(LocalDate startDate, LocalDate endDate) {
        return equipmentMaintenanceRepository.findByPlanDateBetweenOrderByPlanDateAsc(startDate, endDate);
    }

    @Override
    @Transactional
    public void sendMaintenanceReminder() {
        // 发送维护提醒
        List<EquipmentMaintenanceDO> upcoming = getUpcomingMaintenance();
        // 这里可以集成消息推送服务
        // 简化实现，实际项目中需要完善
    }

    @Override
    public List<EquipmentMaintenanceDO> getMaintenanceByMaintainer(Long maintainerId) {
        return equipmentMaintenanceRepository.findByMaintainerIdOrderByPlanDateDesc(maintainerId);
    }
}