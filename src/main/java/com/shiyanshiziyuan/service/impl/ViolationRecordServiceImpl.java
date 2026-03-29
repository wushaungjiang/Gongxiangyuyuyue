package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.common.Result;
import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.dto.ViolationRecordDTO;
import com.shiyanshiziyuan.interceptor.entity.ViolationRecordDO;
import com.shiyanshiziyuan.repository.ViolationRecordRepository;
import com.shiyanshiziyuan.service.ViolationRecordService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 违规记录服务实现
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Service
public class ViolationRecordServiceImpl implements ViolationRecordService {

    @Autowired
    private ViolationRecordRepository violationRecordRepository;

    private static final Map<String, String> VIOLATION_TYPE_MAP = new HashMap<>();
    private static final Map<String, String> STATUS_MAP = new HashMap<>();

    static {
        VIOLATION_TYPE_MAP.put("OVERTIME", "超时使用");
        VIOLATION_TYPE_MAP.put("DAMAGE", "设备损坏");
        VIOLATION_TYPE_MAP.put("LOSS", "设备丢失");
        VIOLATION_TYPE_MAP.put("OTHER", "其他");

        STATUS_MAP.put("PENDING", "待处理");
        STATUS_MAP.put("PROCESSING", "处理中");
        STATUS_MAP.put("COMPLETED", "已处理");
        STATUS_MAP.put("APPEALED", "申诉中");
    }

    @Override
    @Transactional
    public ViolationRecordDTO createViolation(ViolationRecordDTO dto) {
        ViolationRecordDO entity = new ViolationRecordDO();
        BeanUtils.copyProperties(dto, entity);
        entity.setStatus("PENDING"); // 待处理
        
        ViolationRecordDO saved = violationRecordRepository.save(entity);
        return convertToDTO(saved);
    }

    @Override
    @Transactional
    public ViolationRecordDTO updateViolation(Long id, ViolationRecordDTO dto) {
        ViolationRecordDO entity = violationRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("违规记录不存在"));

        if (dto.getViolationDesc() != null) {
            entity.setViolationDesc(dto.getViolationDesc());
        }
        if (dto.getPenaltyType() != null) {
            entity.setPenaltyType(dto.getPenaltyType());
        }
        if (dto.getPenaltyDays() != null) {
            entity.setPenaltyDays(dto.getPenaltyDays());
        }
        if (dto.getPenaltyScore() != null) {
            entity.setPenaltyScore(dto.getPenaltyScore());
        }
        if (dto.getHandleComment() != null) {
            entity.setHandleComment(dto.getHandleComment());
        }

        ViolationRecordDO updated = violationRecordRepository.save(entity);
        return convertToDTO(updated);
    }

    @Override
    @Transactional
    public void deleteViolation(Long id) {
        violationRecordRepository.deleteById(id);
    }

    @Override
    public ViolationRecordDTO getById(Long id) {
        ViolationRecordDO entity = violationRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("违规记录不存在"));
        return convertToDTO(entity);
    }

    @Override
    public PageResult<ViolationRecordDTO> getUserViolations(Long userId, Pageable pageable) {
        Page<ViolationRecordDO> page = violationRecordRepository.findByUserId(userId, pageable);
        List<ViolationRecordDTO> list = page.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return new PageResult<>(list, page.getTotalElements(), pageable.getPageNumber() + 1, pageable.getPageSize());
    }

    @Override
    public PageResult<ViolationRecordDTO> search(Long userId, String userName, String userType,
                                                   String violationType, String status,
                                                   LocalDateTime startTime, LocalDateTime endTime,
                                                   Pageable pageable) {
        System.out.println("========== ViolationRecordServiceImpl.search ==========");
        System.out.println("参数: userId=" + userId + ", userName=" + userName + ", userType=" + userType +
                ", violationType=" + violationType + ", status=" + status +
                ", page=" + pageable.getPageNumber() + ", size=" + pageable.getPageSize());
        
        Page<ViolationRecordDO> pageResult = violationRecordRepository.search(
                userId, userName, userType, violationType, status, startTime, endTime, pageable);
        
        System.out.println("查询结果总数: " + pageResult.getTotalElements());
        System.out.println("查询结果列表大小: " + pageResult.getContent().size());
        
        List<ViolationRecordDTO> list = pageResult.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        System.out.println("转换后的DTO列表大小: " + list.size());
        
        return new PageResult<>(list, pageResult.getTotalElements(), pageable.getPageNumber() + 1, pageable.getPageSize());
    }

    @Override
    @Transactional
    public ViolationRecordDTO confirmViolation(Long id) {
        ViolationRecordDO entity = violationRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("违规记录不存在"));
        entity.setStatus("COMPLETED"); // 已处理
        ViolationRecordDO updated = violationRecordRepository.save(entity);
        return convertToDTO(updated);
    }

    @Override
    @Transactional
    public ViolationRecordDTO submitAppeal(Long id, String appealContent) {
        ViolationRecordDO entity = violationRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("违规记录不存在"));
        // 申诉内容可以存储在处理意见字段中，或添加新字段
        entity.setHandleComment("申诉内容: " + appealContent);
        entity.setStatus("APPEALED"); // 申诉中
        ViolationRecordDO updated = violationRecordRepository.save(entity);
        return convertToDTO(updated);
    }

    @Override
    @Transactional
    public ViolationRecordDTO handleAppeal(Long id, String appealResult, boolean accept) {
        ViolationRecordDO entity = violationRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("违规记录不存在"));
        entity.setHandleComment(entity.getHandleComment() + " | 处理结果: " + appealResult);
        entity.setStatus("COMPLETED"); // 已处理
        if (accept) {
            entity.setPenaltyType("warning"); // 警告
            entity.setPenaltyDays(0);
            entity.setPenaltyScore(0);
        }
        ViolationRecordDO updated = violationRecordRepository.save(entity);
        return convertToDTO(updated);
    }

    @Override
    public Long countUserViolations(Long userId) {
        return violationRecordRepository.countByUserIdAndStatus(userId, "COMPLETED");
    }

    @Override
    public Integer sumUserPenaltyScore(Long userId) {
        // 返回违规次数作为统计
        return violationRecordRepository.countByUserId(userId).intValue();
    }

    @Override
    public List<Object[]> getViolationTypeStatistics(LocalDateTime start, LocalDateTime end) {
        List<ViolationRecordDO> records = violationRecordRepository.
                 findByCreateTimeBetween(start, end);
        return records.stream()
                .collect(Collectors.groupingBy(ViolationRecordDO::getViolationType, Collectors.counting()))
                .entrySet().stream()
                .map(e -> new Object[]{e.getKey(), e.getValue()})
                .collect(Collectors.toList());
    }

    private ViolationRecordDTO convertToDTO(ViolationRecordDO entity) {
        ViolationRecordDTO dto = new ViolationRecordDTO();
        BeanUtils.copyProperties(entity, dto);
        dto.setViolationTypeText(VIOLATION_TYPE_MAP.getOrDefault(entity.getViolationType(), entity.getViolationType()));
        dto.setStatusText(STATUS_MAP.getOrDefault(entity.getStatus(), entity.getStatus()));
        return dto;
    }
}