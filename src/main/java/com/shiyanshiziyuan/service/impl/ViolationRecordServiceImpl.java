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
        VIOLATION_TYPE_MAP.put("1", "超时使用");
        VIOLATION_TYPE_MAP.put("2", "设备损坏");
        VIOLATION_TYPE_MAP.put("3", "未按规定使用");
        VIOLATION_TYPE_MAP.put("4", "其他");

        STATUS_MAP.put("0", "待处理");
        STATUS_MAP.put("1", "已处理");
    }

    @Override
    @Transactional
    public ViolationRecordDTO createViolation(ViolationRecordDTO dto) {
        ViolationRecordDO entity = new ViolationRecordDO();
        BeanUtils.copyProperties(dto, entity);
        entity.setStatus("0"); // 待处理
        
        ViolationRecordDO saved = violationRecordRepository.save(entity);
        return convertToDTO(saved);
    }

    @Override
    @Transactional
    public ViolationRecordDTO updateViolation(Long id, ViolationRecordDTO dto) {
        ViolationRecordDO entity = violationRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("违规记录不存在"));

        if (dto.getDescription() != null) {
            entity.setViolationDesc(dto.getDescription());
        }
        if (dto.getPenalty() != null) {
            entity.setPenaltyType(dto.getPenalty());
        }
        if (dto.getPenaltyScore() != null) {
            entity.setPenaltyDays(dto.getPenaltyScore());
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
    public PageResult<ViolationRecordDTO> search(Long userId, String userType, String violationType,
                                                  String status, LocalDateTime startTime, LocalDateTime endTime,
                                                  Pageable pageable) {
        Page<ViolationRecordDO> page = violationRecordRepository.search(
                userId, userType, violationType, status, startTime, endTime, pageable);
        List<ViolationRecordDTO> list = page.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return new PageResult<>(list, page.getTotalElements(), pageable.getPageNumber() + 1, pageable.getPageSize());
    }

    @Override
    @Transactional
    public ViolationRecordDTO confirmViolation(Long id) {
        ViolationRecordDO entity = violationRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("违规记录不存在"));
        entity.setStatus("1"); // 已处理
        ViolationRecordDO updated = violationRecordRepository.save(entity);
        return convertToDTO(updated);
    }

    @Override
    @Transactional
    public ViolationRecordDTO submitAppeal(Long id, String appealContent) {
        ViolationRecordDO entity = violationRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("违规记录不存在"));
        entity.setViolationDesc(entity.getViolationDesc() + "\n申诉内容：" + appealContent);
        // 保持原状态，仅追加申诉内容
        ViolationRecordDO updated = violationRecordRepository.save(entity);
        return convertToDTO(updated);
    }

    @Override
    @Transactional
    public ViolationRecordDTO handleAppeal(Long id, String appealResult, boolean accept) {
        ViolationRecordDO entity = violationRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("违规记录不存在"));
        entity.setViolationDesc(entity.getViolationDesc() + "\n申诉结果：" + appealResult);
        entity.setStatus("1"); // 已处理
        if (accept) {
            entity.setPenaltyDays(0);
            entity.setPenaltyType("1"); // 警告
        }
        ViolationRecordDO updated = violationRecordRepository.save(entity);
        return convertToDTO(updated);
    }

    @Override
    public Long countUserViolations(Long userId) {
        return violationRecordRepository.countByUserIdAndStatus(userId, "1");
    }

    @Override
    public Integer sumUserPenaltyScore(Long userId) {
        Integer score = violationRecordRepository.sumPenaltyScoreByUserId(userId);
        return score != null ? score : 0;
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