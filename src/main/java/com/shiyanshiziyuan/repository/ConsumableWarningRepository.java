package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.interceptor.entity.ConsumableWarningDO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 耗材库存预警数据访问层
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface ConsumableWarningRepository extends JpaRepository<ConsumableWarningDO, Long> {

    /**
     * 根据耗材ID查询预警记录列表
     * 
     * @param consumableId 耗材ID
     * @return 预警记录列表
     */
    List<ConsumableWarningDO> findByConsumableId(Long consumableId);

    /**
     * 根据处理状态查询预警记录列表
     * 
     * @param status 处理状态
     * @return 预警记录列表
     */
    List<ConsumableWarningDO> findByStatus(String status);

    /**
     * 根据耗材 ID 和处理状态查询是否存在未处理的预警
     * 
     * @param consumableId 耗材 ID
     * @param status 处理状态
     * @return 是否存在
     */
    boolean existsByConsumableIdAndStatus(Long consumableId, String status);

    /**
     * 分页查询预警记录
     * 
     * @param consumableName 耗材名称
     * @param status 处理状态
     * @param pageable 分页参数
     * @return 分页结果
     */
    @Query("SELECT w FROM ConsumableWarningDO w WHERE " +
           "(:consumableName IS NULL OR w.consumableName LIKE %:consumableName%) AND " +
           "(:status IS NULL OR w.status = :status)")
    Page<ConsumableWarningDO> findByConditions(
            @Param("consumableName") String consumableName,
            @Param("status") String status,
            Pageable pageable
    );

    /**
     * 统计未处理预警数量
     * 
     * @return 数量
     */
    long countByStatus(String status);

    /**
     * 根据耗材ID和状态查询预警记录
     * 
     * @param consumableId 耗材ID
     * @param status 处理状态
     * @return 预警记录列表
     */
    List<ConsumableWarningDO> findByConsumableIdAndStatus(Long consumableId, String status);

}