package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.dto.SafetyKnowledgeDTO;
import com.shiyanshiziyuan.interceptor.entity.SafetyKnowledgeDO;

import java.util.List;

/**
 * 安全须知Service
 * 
 * @author deqi1
 * @since 2024-01-01
 */
public interface SafetyKnowledgeService {

    /**
     * 创建安全须知
     */
    SafetyKnowledgeDO createKnowledge(SafetyKnowledgeDTO dto);

    /**
     * 更新安全须知
     */
    SafetyKnowledgeDO updateKnowledge(Long id, SafetyKnowledgeDTO dto);

    /**
     * 删除安全须知
     */
    void deleteKnowledge(Long id);

    /**
     * 获取安全须知详情
     */
    SafetyKnowledgeDO getKnowledgeById(Long id);

    /**
     * 根据资源类型获取须知列表
     */
    List<SafetyKnowledgeDO> getKnowledgeByResourceType(String resourceType);

    /**
     * 获取必须确认的须知列表
     */
    List<SafetyKnowledgeDO> getRequiredKnowledges();

    /**
     * 启用/禁用须知
     */
    void toggleKnowledgeStatus(Long id, String status);

    /**
     * 更新排序
     */
    void updateSortOrder(Long id, Integer sortOrder);

    /**
     * 获取所有须知（管理端）
     */
    List<SafetyKnowledgeDO> getAllKnowledges();

    /**
     * 检查用户是否已确认所有必要须知
     */
    boolean checkUserConfirmedAll(Long userId, String resourceType, Long resourceId);
}