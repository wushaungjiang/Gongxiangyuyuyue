package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.dto.EquipmentMaintenanceDTO;
import com.shiyanshiziyuan.interceptor.entity.EquipmentDO;
import com.shiyanshiziyuan.interceptor.entity.EquipmentMaintenanceDO;
import com.shiyanshiziyuan.repository.EquipmentMaintenanceRepository;
import com.shiyanshiziyuan.repository.EquipmentRepository;
import com.shiyanshiziyuan.service.EquipmentMaintenanceService;
import lombok.extern.slf4j.Slf4j;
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
@Slf4j
@Service
public class EquipmentMaintenanceServiceImpl implements EquipmentMaintenanceService {

    @Autowired
    private EquipmentMaintenanceRepository equipmentMaintenanceRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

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
        
        log.info("完成维护任务，ID: {}, 设备：{}, 结果：{}", id, maintenanceDO.getEquipmentName(), result);
    }

    @Override
    @Transactional
    public EquipmentMaintenanceDO recordMaintenanceDetail(Long id, EquipmentMaintenanceDTO dto) {
        EquipmentMaintenanceDO maintenanceDO = equipmentMaintenanceRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("维护记录不存在"));
        
        BeanUtils.copyProperties(dto, maintenanceDO, "id", "createTime", "status", "equipmentId", "equipmentName");
        maintenanceDO.setUpdateTime(LocalDateTime.now());
        
        return equipmentMaintenanceRepository.save(maintenanceDO);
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

    @Override
    @Transactional
    public EquipmentMaintenanceDO executeMaintenance(EquipmentMaintenanceDTO dto) {
        // 创建维护记录
        EquipmentMaintenanceDO maintenanceDO = new EquipmentMaintenanceDO();
        BeanUtils.copyProperties(dto, maintenanceDO);
        maintenanceDO.setStatus("2"); // 已完成
        maintenanceDO.setActualDate(dto.getActualDate() != null ? dto.getActualDate() : LocalDate.now());
        maintenanceDO.setCreateTime(LocalDateTime.now());
        maintenanceDO.setUpdateTime(LocalDateTime.now());
        
        EquipmentMaintenanceDO saved = equipmentMaintenanceRepository.save(maintenanceDO);
        
        // 如果维护结果是正常的，更新设备状态为可用
        if ("1".equals(dto.getResult())) {
            equipmentRepository.findById(dto.getEquipmentId()).ifPresent(equipment -> {
                equipment.setStatus("0"); // 可用
                equipment.setUpdateTime(LocalDateTime.now());
                equipmentRepository.save(equipment);
                log.info("维护完成，设备 {} 状态已更新为可用", equipment.getEquipmentName());
            });
        }
        
        log.info("执行维护记录，设备：{}, 类型：{}, 结果：{}", 
                dto.getEquipmentName(), dto.getMaintenanceType(), dto.getResult());
        
        return saved;
    }
}