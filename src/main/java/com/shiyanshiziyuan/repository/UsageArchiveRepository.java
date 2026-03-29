package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.interceptor.entity.UsageArchiveDO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 使用记录归档Repository
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface UsageArchiveRepository extends JpaRepository<UsageArchiveDO, Long>, JpaSpecificationExecutor<UsageArchiveDO> {

    /**
     * 根据归档类型查询
     */
    List<UsageArchiveDO> findByArchiveTypeOrderByCreateTimeDesc(String archiveType);

    /**
     * 根据归档批次号查询
     */
    UsageArchiveDO findByArchiveBatch(String archiveBatch);
}