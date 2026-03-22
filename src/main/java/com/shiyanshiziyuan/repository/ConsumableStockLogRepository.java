package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.interceptor.entity.ConsumableStockLogDO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * 耗材库存流水Repository
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface ConsumableStockLogRepository extends JpaRepository<ConsumableStockLogDO, Long> {

    /**
     * 根据耗材ID查询流水
     */
    List<ConsumableStockLogDO> findByConsumableIdOrderByCreateTimeDesc(Long consumableId);

    /**
     * 根据耗材ID查询流水（分页）
     */
    Page<ConsumableStockLogDO> findByConsumableId(Long consumableId, Pageable pageable);

    /**
     * 根据操作类型查询
     */
    List<ConsumableStockLogDO> findByOperationTypeOrderByCreateTimeDesc(String operationType);

    /**
     * 根据操作人查询
     */
    List<ConsumableStockLogDO> findByOperatorIdOrderByCreateTimeDesc(Long operatorId);

    /**
     * 查询指定时间范围内的流水
     */
    @Query("SELECT l FROM ConsumableStockLogDO l WHERE l.createTime BETWEEN :startTime AND :endTime ORDER BY l.createTime DESC")
    List<ConsumableStockLogDO> findByTimeRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 查询指定时间范围内的流水（分页）
     */
    @Query("SELECT l FROM ConsumableStockLogDO l WHERE l.createTime BETWEEN :startTime AND :endTime ORDER BY l.createTime DESC")
    Page<ConsumableStockLogDO> findByTimeRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime, Pageable pageable);

    /**
     * 根据耗材ID和时间范围查询
     */
    @Query("SELECT l FROM ConsumableStockLogDO l WHERE l.consumableId = :consumableId AND l.createTime BETWEEN :startTime AND :endTime ORDER BY l.createTime DESC")
    List<ConsumableStockLogDO> findByConsumableIdAndTimeRange(@Param("consumableId") Long consumableId, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 根据耗材ID和时间范围查询（分页）
     */
    @Query("SELECT l FROM ConsumableStockLogDO l WHERE l.consumableId = :consumableId AND l.createTime BETWEEN :startTime AND :endTime ORDER BY l.createTime DESC")
    Page<ConsumableStockLogDO> findByConsumableIdAndTimeRange(@Param("consumableId") Long consumableId, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime, Pageable pageable);
}