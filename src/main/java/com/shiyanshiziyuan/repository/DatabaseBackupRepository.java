package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.entity.DatabaseBackupDO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 数据库备份Repository
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface DatabaseBackupRepository extends JpaRepository<DatabaseBackupDO, Long> {

    /**
     * 按状态查询备份列表
     */
    List<DatabaseBackupDO> findByStatus(String status);

    /**
     * 按备份类型查询
     */
    Page<DatabaseBackupDO> findByBackupType(String backupType, Pageable pageable);

    /**
     * 按时间范围查询
     */
    Page<DatabaseBackupDO> findByCreateTimeBetween(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);

    /**
     * 查询成功的备份列表
     */
    List<DatabaseBackupDO> findByStatusOrderByCreateTimeDesc(String status);

    /**
     * 统计备份数量
     */
    long countByStatus(String status);
}