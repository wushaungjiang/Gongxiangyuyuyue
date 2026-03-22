package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.annotation.RequireRole;
import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.constant.SystemConstants;
import com.shiyanshiziyuan.dto.*;
import com.shiyanshiziyuan.interceptor.entity.ViolationRecordDO;
import com.shiyanshiziyuan.repository.ViolationRecordRepository;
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
    
    @Override
    public PageResult<ViolationRecordDTO> queryPage(ViolationRecordDTO queryDTO, Integer pageNum, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.DESC, "createTime"));
        
        Page<ViolationRecordDO> page = violationRecordRepository.search(
                queryDTO.getUserId(),
                queryDTO.getUserType(),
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
        violationRecordRepository.save(record);
    }
    
    @Override
    @Transactional
    public void handleViolation(Long id, String handleResult) {
        ViolationRecordDO record = violationRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("违规记录不存在"));
        record.setStatus("RESOLVED");
        record.setViolationDesc(record.getViolationDesc() + "\n处理结果：" + handleResult);
        record.setHandlerName(handleResult);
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
        return dto;
    }
}