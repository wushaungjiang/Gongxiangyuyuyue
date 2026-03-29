package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.annotation.RequireRole;
import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.constant.SystemConstants;
import com.shiyanshiziyuan.dto.*;
import com.shiyanshiziyuan.interceptor.entity.ViolationRecordDO;
import com.shiyanshiziyuan.repository.ViolationRecordRepository;
import com.shiyanshiziyuan.service.UserService;
import com.shiyanshiziyuan.service.ViolationService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 违规记录服务实现
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Service
public class ViolationServiceImpl implements ViolationService {
    
    @Autowired
    private ViolationRecordRepository violationRecordRepository;
    
    @Autowired
    private UserService userService;
    
    @Override
    public PageResult<ViolationRecordDTO> queryPage(ViolationRecordDTO queryDTO, Integer pageNum, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.DESC, "createTime"));
        
        Page<ViolationRecordDO> page = violationRecordRepository.search(
                queryDTO.getUserId(),
                queryDTO.getUserName(),
                queryDTO.getResourceType(),
                queryDTO.getViolationType(),
                queryDTO.getStatus(),
                null,
                null,
                pageable
        );
        
        List<ViolationRecordDTO> records = page.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        return new PageResult<>(records, page.getTotalElements(), pageNum, pageSize);
    }
    
    @Override
    public PageResult<ViolationRecordDTO> queryByUserId(Long userId, Integer pageNum, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<ViolationRecordDO> page = violationRecordRepository.findByUserId(userId, pageable);
        
        List<ViolationRecordDTO> records = page.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        return new PageResult<>(records, page.getTotalElements(), pageNum, pageSize);
    }
    
    @Override
    @Transactional
    public void createViolation(ViolationCreateDTO dto) {
        ViolationRecordDO record = new ViolationRecordDO();
        BeanUtils.copyProperties(dto, record);
        record.setStatus("PENDING");
        record.setCreateTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());
        
        // 如果没有设置用户名，从用户服务获取
        if (record.getUserName() == null && dto.getUserId() != null) {
            try {
                UserVO user = userService.getUserById(dto.getUserId());
                if (user != null) {
                    record.setUserName(user.getRealName());
                }
            } catch (Exception e) {
                // 忽略获取用户信息的错误
            }
        }
        
        violationRecordRepository.save(record);
    }
    
    @Override
    @Transactional
    public void handleViolation(Long id, String handleResult, String handleComment) {
        ViolationRecordDO record = violationRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("违规记录不存在"));
        record.setStatus("RESOLVED");
        record.setHandleComment(handleComment != null ? handleComment : handleResult);
        record.setHandleTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());
        violationRecordRepository.save(record);
    }
    
    @Override
    @Transactional
    public void deleteViolation(Long id) {
        violationRecordRepository.deleteById(id);
    }
    
    @Override
    public ViolationRecordDTO getDetail(Long id) {
        ViolationRecordDO record = violationRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("违规记录不存在"));
        return convertToDTO(record);
    }
    
    private ViolationRecordDTO convertToDTO(ViolationRecordDO entity) {
        ViolationRecordDTO dto = new ViolationRecordDTO();
        BeanUtils.copyProperties(entity, dto);
        
        // 设置违规类型文本
        dto.setViolationTypeText(getViolationTypeText(entity.getViolationType()));
        
        // 设置状态文本
        dto.setStatusText(getStatusText(entity.getStatus()));
        
        // 设置资源类型文本
        dto.setResourceTypeText(getResourceTypeText(entity.getResourceType()));
        
        // 设置处罚类型文本
        dto.setPenaltyTypeText(getPenaltyTypeText(entity.getPenaltyType()));
        
        return dto;
    }
    
    private String getViolationTypeText(String type) {
        if (type == null) return "未知";
        switch (type) {
            case "damage": return "设备损坏";
            case "late_return": return "逾期归还";
            case "misuse": return "违规使用";
            case "safety": return "安全违规";
            case "other": return "其他";
            default: return type;
        }
    }
    
    private String getStatusText(String status) {
        if (status == null) return "未知";
        switch (status) {
            case "PENDING": return "待处理";
            case "RESOLVED": return "已处理";
            default: return status;
        }
    }
    
    private String getResourceTypeText(String type) {
        if (type == null) return "未知";
        switch (type) {
            case "lab": return "场地";
            case "equipment": return "设备";
            case "consumable": return "耗材";
            default: return type;
        }
    }
    
    private String getPenaltyTypeText(String type) {
        if (type == null) return "无";
        switch (type) {
            case "warning": return "警告";
            case "ban": return "禁用";
            case "score": return "扣分";
            default: return type;
        }
    }
}