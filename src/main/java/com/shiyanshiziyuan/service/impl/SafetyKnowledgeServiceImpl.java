package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.dto.SafetyKnowledgeDTO;
import com.shiyanshiziyuan.interceptor.entity.SafetyKnowledgeDO;
import com.shiyanshiziyuan.repository.SafetyKnowledgeRepository;
import com.shiyanshiziyuan.service.SafetyKnowledgeService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 安全须知Service实现
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Service
public class SafetyKnowledgeServiceImpl implements SafetyKnowledgeService {

    @Autowired
    private SafetyKnowledgeRepository safetyKnowledgeRepository;

    @Override
    @Transactional
    public SafetyKnowledgeDO createKnowledge(SafetyKnowledgeDTO dto) {
        SafetyKnowledgeDO knowledgeDO = new SafetyKnowledgeDO();
        BeanUtils.copyProperties(dto, knowledgeDO);
        knowledgeDO.setCreateTime(LocalDateTime.now());
        knowledgeDO.setUpdateTime(LocalDateTime.now());
        return safetyKnowledgeRepository.save(knowledgeDO);
    }

    @Override
    @Transactional
    public SafetyKnowledgeDO updateKnowledge(Long id, SafetyKnowledgeDTO dto) {
        SafetyKnowledgeDO knowledgeDO = safetyKnowledgeRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("安全须知不存在"));
        BeanUtils.copyProperties(dto, knowledgeDO, "id", "createTime");
        knowledgeDO.setUpdateTime(LocalDateTime.now());
        return safetyKnowledgeRepository.save(knowledgeDO);
    }

    @Override
    @Transactional
    public void deleteKnowledge(Long id) {
        safetyKnowledgeRepository.deleteById(id);
    }

    @Override
    public SafetyKnowledgeDO getKnowledgeById(Long id) {
        return safetyKnowledgeRepository.findById(id).orElse(null);
    }

    @Override
    public List<SafetyKnowledgeDO> getKnowledgeByResourceType(String resourceType) {
        return safetyKnowledgeRepository.findByResourceTypeAndStatusOrderBySortOrderAsc(resourceType, "1");
    }

    @Override
    public List<SafetyKnowledgeDO> getRequiredKnowledges() {
        return safetyKnowledgeRepository.findByIsRequiredAndStatusOrderBySortOrderAsc("1", "1");
    }

    @Override
    @Transactional
    public void toggleKnowledgeStatus(Long id, String status) {
        SafetyKnowledgeDO knowledgeDO = safetyKnowledgeRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("安全须知不存在"));
        knowledgeDO.setStatus(status);
        knowledgeDO.setUpdateTime(LocalDateTime.now());
        safetyKnowledgeRepository.save(knowledgeDO);
    }

    @Override
    @Transactional
    public void updateSortOrder(Long id, Integer sortOrder) {
        SafetyKnowledgeDO knowledgeDO = safetyKnowledgeRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("安全须知不存在"));
        knowledgeDO.setSortOrder(sortOrder);
        knowledgeDO.setUpdateTime(LocalDateTime.now());
        safetyKnowledgeRepository.save(knowledgeDO);
    }

    @Override
    public List<SafetyKnowledgeDO> getAllKnowledges() {
        return safetyKnowledgeRepository.findAllByOrderBySortOrderAsc();
    }

    @Override
    public boolean checkUserConfirmedAll(Long userId, String resourceType, Long resourceId) {
        // 检查用户是否已确认所有必要的安全须知
        // 这里需要查询SafetyConfirmationRepository
        // 简化实现，实际项目中需要完善
        return true;
    }
}