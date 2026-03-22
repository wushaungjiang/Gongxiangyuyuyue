package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.interceptor.entity.OperationLogDO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 操作日志Repository
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface OperationLogRepository extends JpaRepository<OperationLogDO, Long>, JpaSpecificationExecutor<OperationLogDO> {

    /**
     * 根据用户ID查询操作日志
     */
    Page<OperationLogDO> findByUserIdOrderByCreateTimeDesc(Long userId, Pageable pageable);

    /**
     * 根据操作类型查询
     */
    Page<OperationLogDO> findByOperationTypeOrderByCreateTimeDesc(String operationType, Pageable pageable);

    /**
     * 查询所有操作日志（分页）
     */
    Page<OperationLogDO> findAllByOrderByCreateTimeDesc(Pageable pageable);

    /**
     * 根据时间范围查询操作日志
     */
    @Query("SELECT o FROM OperationLogDO o WHERE o.createTime BETWEEN :startTime AND :endTime ORDER BY o.createTime DESC")
    Page<OperationLogDO> findByCreateTimeBetween(@Param("startTime") LocalDateTime startTime, 
                                                   @Param("endTime") LocalDateTime endTime, 
                                                   Pageable pageable);

    /**
     * 根据用户ID和时间范围查询
     */
    @Query("SELECT o FROM OperationLogDO o WHERE o.userId = :userId AND o.createTime BETWEEN :startTime AND :endTime ORDER BY o.createTime DESC")
    Page<OperationLogDO> findByUserIdAndCreateTimeBetween(@Param("userId") Long userId,
                                                          @Param("startTime") LocalDateTime startTime,
                                                          @Param("endTime") LocalDateTime endTime,
                                                          Pageable pageable);
    
    /**
     * 获取所有不同的操作类型
     */
    @Query("SELECT DISTINCT o.operationType FROM OperationLogDO o WHERE o.operationType IS NOT NULL")
    List<String> findDistinctOperationTypes();
    
}