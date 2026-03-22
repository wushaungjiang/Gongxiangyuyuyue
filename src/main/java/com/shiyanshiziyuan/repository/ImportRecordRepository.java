package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.interceptor.entity.ImportRecordDO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * 批量导入记录Repository
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface ImportRecordRepository extends JpaRepository<ImportRecordDO, Long> {

    /**
     * 根据操作人ID查询导入记录
     */
    Page<ImportRecordDO> findByOperatorIdOrderByCreateTimeDesc(Long operatorId, Pageable pageable);

    /**
     * 查询所有导入记录（分页）
     */
    Page<ImportRecordDO> findByOrderByCreateTimeDesc(Pageable pageable);

    /**
     * 根据导入类型查询
     */
    Page<ImportRecordDO> findByImportTypeOrderByCreateTimeDesc(String importType, Pageable pageable);
}