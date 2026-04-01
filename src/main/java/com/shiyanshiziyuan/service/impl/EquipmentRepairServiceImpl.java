package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.dto.EquipmentRepairDTO;
import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.interceptor.entity.EquipmentRepairDO;
import com.shiyanshiziyuan.repository.EquipmentRepairRepository;
import com.shiyanshiziyuan.service.EquipmentRepairService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 设备报修服务实现
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Service
public class EquipmentRepairServiceImpl implements EquipmentRepairService {

    @Autowired
    private EquipmentRepairRepository equipmentRepairRepository;

    private static final Map<String, String> FAULT_TYPE_MAP = new HashMap<>();
    private static final Map<String, String> URGENCY_LEVEL_MAP = new HashMap<>();
    private static final Map<String, String> STATUS_MAP = new HashMap<>();

    static {
        // 故障类型映射（数据库存储数字字符串）
        FAULT_TYPE_MAP.put("1", "硬件故障");
        FAULT_TYPE_MAP.put("2", "软件故障");
        FAULT_TYPE_MAP.put("3", "网络故障");
        FAULT_TYPE_MAP.put("4", "其他");
        // 兼容旧格式
        FAULT_TYPE_MAP.put("HARDWARE", "硬件故障");
        FAULT_TYPE_MAP.put("SOFTWARE", "软件故障");
        FAULT_TYPE_MAP.put("NETWORK", "网络故障");
        FAULT_TYPE_MAP.put("OTHER", "其他");

        // 紧急程度映射（数据库存储数字字符串）
        URGENCY_LEVEL_MAP.put("1", "一般");
        URGENCY_LEVEL_MAP.put("2", "紧急");
        URGENCY_LEVEL_MAP.put("3", "非常紧急");
        // 兼容旧格式
        URGENCY_LEVEL_MAP.put("URGENT", "紧急");
        URGENCY_LEVEL_MAP.put("HIGH", "高");
        URGENCY_LEVEL_MAP.put("NORMAL", "普通");
        URGENCY_LEVEL_MAP.put("LOW", "低");

        // 状态映射（数据库存储数字字符串）
        STATUS_MAP.put("0", "待处理");
        STATUS_MAP.put("1", "处理中");
        STATUS_MAP.put("2", "已完成");
        STATUS_MAP.put("3", "已关闭");
        STATUS_MAP.put("4", "已驳回");
        // 兼容旧格式
        STATUS_MAP.put("PENDING", "待处理");
        STATUS_MAP.put("PROCESSING", "处理中");
        STATUS_MAP.put("COMPLETED", "已完成");
        STATUS_MAP.put("CANCELLED", "已取消");
        STATUS_MAP.put("REJECTED", "已驳回");
    }

    @Override
    @Transactional
    public EquipmentRepairDTO submitRepair(EquipmentRepairDTO dto) {
        EquipmentRepairDO entity = new EquipmentRepairDO();
        BeanUtils.copyProperties(dto, entity);
        entity.setStatus("0");  // 0-待处理
        
        EquipmentRepairDO saved = equipmentRepairRepository.save(entity);
        return convertToDTO(saved);
    }

    @Override
    @Transactional
    public EquipmentRepairDTO updateRepair(Long id, EquipmentRepairDTO dto) {
        EquipmentRepairDO entity = equipmentRepairRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("报修记录不存在"));

        if (dto.getFaultDescription() != null) {
            entity.setFaultDesc(dto.getFaultDescription());
        }
        if (dto.getFaultImages() != null) {
            entity.setFaultImages(dto.getFaultImages());
        }
        if (dto.getUrgencyLevel() != null) {
            entity.setUrgency(dto.getUrgencyLevel());
        }

        EquipmentRepairDO updated = equipmentRepairRepository.save(entity);
        return convertToDTO(updated);
    }

    @Override
    @Transactional
    public void cancelRepair(Long id) {
        EquipmentRepairDO entity = equipmentRepairRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("报修记录不存在"));
        
        if (!"0".equals(entity.getStatus())) {
            throw new RuntimeException("只能取消待处理的报修申请");
        }
        
        entity.setStatus("3");  // 3-已关闭
        equipmentRepairRepository.save(entity);
    }

    @Override
    public EquipmentRepairDTO getById(Long id) {
        EquipmentRepairDO entity = equipmentRepairRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("报修记录不存在"));
        return convertToDTO(entity);
    }

    @Override
    public PageResult<EquipmentRepairDTO> getByEquipmentId(Long equipmentId, Pageable pageable) {
        Page<EquipmentRepairDO> page = equipmentRepairRepository.findByEquipmentId(equipmentId, pageable);
        List<EquipmentRepairDTO> list = page.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return new PageResult<>(list, page.getTotalElements(), page.getTotalPages());
    }

    @Override
    public PageResult<EquipmentRepairDTO> getByReporterId(Long reporterId, Pageable pageable) {
        Page<EquipmentRepairDO> page = equipmentRepairRepository.findByReporterId(reporterId, pageable);
        List<EquipmentRepairDTO> list = page.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return new PageResult<>(list, page.getTotalElements(), page.getTotalPages());
    }

    @Override
    public PageResult<EquipmentRepairDTO> search(Long equipmentId, Long reporterId, String status,
                                                   String faultType, String urgencyLevel,
                                                   LocalDateTime startTime, LocalDateTime endTime,
                                                   Pageable pageable) {
        Page<EquipmentRepairDO> page = equipmentRepairRepository.search(
                equipmentId, reporterId, status, faultType, urgencyLevel, null, startTime, endTime, pageable);
        List<EquipmentRepairDTO> list = page.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return new PageResult<>(list, page.getTotalElements(), page.getTotalPages());
    }

    @Override
    @Transactional
    public EquipmentRepairDTO startHandle(Long id, Long handlerId, String handlerName) {
        EquipmentRepairDO entity = equipmentRepairRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("报修记录不存在"));

        if (!"0".equals(entity.getStatus())) {
            throw new RuntimeException("报修申请已被处理");
        }

        entity.setStatus("1");  // 1-处理中
        entity.setHandlerId(handlerId);
        entity.setHandlerName(handlerName);
        entity.setHandleTime(LocalDateTime.now());

        EquipmentRepairDO updated = equipmentRepairRepository.save(entity);
        return convertToDTO(updated);
    }

    @Override
    @Transactional
    public EquipmentRepairDTO completeRepair(Long id, String repairResult, BigDecimal repairCost) {
        EquipmentRepairDO entity = equipmentRepairRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("报修记录不存在"));

        if (!"1".equals(entity.getStatus())) {
            throw new RuntimeException("报修申请未在处理中");
        }

        entity.setStatus("2");  // 2-已完成
        entity.setHandleResult(repairResult);
        // 注意：实体类缺少 repairCost 和 completeTime 字段

        EquipmentRepairDO updated = equipmentRepairRepository.save(entity);
        return convertToDTO(updated);
    }

    @Override
    public Long countPendingRepairs() {
        return equipmentRepairRepository.countByStatus("0");  // 0-待处理
    }

    @Override
    public PageResult<EquipmentRepairDTO> getRepairList(String status, String faultType, String equipmentName, Pageable pageable) {
        Page<EquipmentRepairDO> page = equipmentRepairRepository.search(
                null, null, status, faultType, null, equipmentName, null, null, pageable);
        List<EquipmentRepairDTO> list = page.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return new PageResult<>(list, page.getTotalElements(), page.getTotalPages());
    }

    @Override
    public PageResult<EquipmentRepairDTO> getMyRepairs(Pageable pageable) {
        Long userId = com.shiyanshiziyuan.common.util.UserContextUtil.getCurrentUserId();
        if (userId == null) {
            return new PageResult<>(List.of(), 0L, 0);
        }
        Page<EquipmentRepairDO> page = equipmentRepairRepository.findByReporterId(userId, pageable);
        List<EquipmentRepairDTO> list = page.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return new PageResult<>(list, page.getTotalElements(), page.getTotalPages());
    }

    @Override
    @Transactional
    public EquipmentRepairDTO approveRepair(Long id, Long auditorId, String auditorName, String remark) {
        EquipmentRepairDO entity = equipmentRepairRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("报修记录不存在"));
        
        if (!"0".equals(entity.getStatus())) {
            throw new RuntimeException("只能审核待处理的报修申请");
        }
        
        entity.setStatus("1");  // 审核通过，状态流转为处理中
        entity.setAuditorId(auditorId);
        entity.setAuditorName(auditorName);
        entity.setAuditTime(LocalDateTime.now());
        entity.setAuditRemark(remark);
        
        EquipmentRepairDO updated = equipmentRepairRepository.save(entity);
        return convertToDTO(updated);
    }

    @Override
    @Transactional
    public EquipmentRepairDTO rejectRepair(Long id, Long auditorId, String auditorName, String reason) {
        EquipmentRepairDO entity = equipmentRepairRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("报修记录不存在"));
        
        if (!"0".equals(entity.getStatus())) {
            throw new RuntimeException("只能审核待处理的报修申请");
        }
        
        entity.setStatus("4");  // 4-已驳回
        entity.setAuditorId(auditorId);
        entity.setAuditorName(auditorName);
        entity.setAuditTime(LocalDateTime.now());
        entity.setAuditRemark(reason);
        
        EquipmentRepairDO updated = equipmentRepairRepository.save(entity);
        return convertToDTO(updated);
    }

    @Override
    @Transactional
    public EquipmentRepairDTO recordRepairDetail(Long id, Long maintainerId, String maintainerName,
                                                  String repairContent, String consumablesUsed) {
        EquipmentRepairDO entity = equipmentRepairRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("报修记录不存在"));
        
        // 只有处理中(1)的状态才能录入维修记录
        if (!"1".equals(entity.getStatus())) {
            throw new RuntimeException("只能录入处理中的维修记录");
        }
        
        entity.setMaintainerId(maintainerId);
        entity.setMaintainerName(maintainerName);
        entity.setRepairContent(repairContent);
        entity.setConsumablesUsed(consumablesUsed);
        entity.setRepairStartTime(LocalDateTime.now());
        
        EquipmentRepairDO updated = equipmentRepairRepository.save(entity);
        return convertToDTO(updated);
    }

    @Override
    @Transactional
    public EquipmentRepairDTO finishRepair(Long id, String repairContent, String consumablesUsed,
                                            Long maintainerId, String maintainerName) {
        EquipmentRepairDO entity = equipmentRepairRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("报修记录不存在"));
        
        // 只有处理中(1)的状态才能完成
        if (!"1".equals(entity.getStatus())) {
            throw new RuntimeException("只能完成处理中的报修工单");
        }
        
        entity.setStatus("2");  // 2-已完成
        entity.setRepairContent(repairContent);
        entity.setConsumablesUsed(consumablesUsed);
        entity.setMaintainerId(maintainerId);
        entity.setMaintainerName(maintainerName);
        entity.setRepairEndTime(LocalDateTime.now());
        
        EquipmentRepairDO updated = equipmentRepairRepository.save(entity);
        
        // TODO: 更新设备状态为可用（需要注入 EquipmentService）
        // equipmentService.updateStatus(entity.getEquipmentId(), "AVAILABLE");
        
        return convertToDTO(updated);
    }

    @Override
    public PageResult<EquipmentRepairDTO> getPendingApprovalRepairs(Pageable pageable) {
        Page<EquipmentRepairDO> page = equipmentRepairRepository.findByStatus("0", pageable);
        List<EquipmentRepairDTO> list = page.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return new PageResult<>(list, page.getTotalElements(), page.getTotalPages());
    }

    @Override
    public PageResult<EquipmentRepairDTO> getInProgressRepairs(Pageable pageable) {
        Page<EquipmentRepairDO> page = equipmentRepairRepository.findByStatus("1", pageable);
        List<EquipmentRepairDTO> list = page.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return new PageResult<>(list, page.getTotalElements(), page.getTotalPages());
    }

    @Override
    public EquipmentRepairDTO getDetailWithRecords(Long id) {
        EquipmentRepairDO entity = equipmentRepairRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("报修记录不存在"));
        return convertToDTO(entity);
    }

    private EquipmentRepairDTO convertToDTO(EquipmentRepairDO entity) {
        EquipmentRepairDTO dto = new EquipmentRepairDTO();
        BeanUtils.copyProperties(entity, dto);
        dto.setFaultTypeText(FAULT_TYPE_MAP.getOrDefault(entity.getFaultType(), entity.getFaultType()));
        dto.setUrgencyLevelText(URGENCY_LEVEL_MAP.getOrDefault(entity.getUrgency(), entity.getUrgency()));
        dto.setStatusText(STATUS_MAP.getOrDefault(entity.getStatus(), entity.getStatus()));
        // 映射实体字段到DTO
        dto.setFaultDescription(entity.getFaultDesc());
        dto.setUrgencyLevel(entity.getUrgency());
        dto.setRepairResult(entity.getHandleResult());
        return dto;
    }
}