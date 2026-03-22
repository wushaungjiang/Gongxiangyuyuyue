package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.interceptor.entity.SafetyKnowledgeDO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 安全须知Repository
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface SafetyKnowledgeRepository extends JpaRepository<SafetyKnowledgeDO, Long> {

    /**
     * 根据资源类型查询启用的须知
     */
    List<SafetyKnowledgeDO> findByResourceTypeAndStatusOrderBySortOrderAsc(String resourceType, String status);

    /**
     * 根据资源类型和资源ID查询
     */
    List<SafetyKnowledgeDO> findByResourceTypeAndResourceIdAndStatusOrderBySortOrderAsc(String resourceType, Long resourceId, String status);

    /**
     * 查询所有必须确认的须知
     */
    List<SafetyKnowledgeDO> findByIsRequiredAndStatusOrderBySortOrderAsc(String isRequired, String status);

    /**
     * 根据类型查询
     */
    List<SafetyKnowledgeDO> findByKnowledgeTypeAndStatusOrderBySortOrderAsc(String knowledgeType, String status);
    
    /**
     * 根据状态查询
     */
    List<SafetyKnowledgeDO> findByStatusOrderBySortOrderAsc(String status);
    /**
     * 查询所有安全须知，按排序号升序
     */
    List<SafetyKnowledgeDO> findAllByOrderBySortOrderAsc();
}