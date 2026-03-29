package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.interceptor.entity.ConsumableDO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 耗材数据访问层
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface ConsumableRepository extends JpaRepository<ConsumableDO, Long>, JpaSpecificationExecutor<ConsumableDO> {

    /**
     * 根据耗材编号查询
     * 
     * @param consumableCode 耗材编号
     * @return 耗材实体
     */
    Optional<ConsumableDO> findByConsumableCode(String consumableCode);

    /**
     * 根据状态查询耗材列表
     * 
     * @param status 状态
     * @return 耗材列表
     */
    List<ConsumableDO> findByStatus(String status);

    /**
     * 根据状态和库存数量查询耗材
     * 
     * @param status 状态
     * @param stockQuantity 库存数量
     * @return 耗材列表
     */
    List<ConsumableDO> findByStatusAndStockQuantityGreaterThan(String status, Integer stockQuantity);

    /**
     * 根据院系ID查询耗材列表
     * 
     * @param deptId 院系ID
     * @return 耗材列表
     */
    List<ConsumableDO> findByDeptId(Long deptId);

    /**
     * 根据分类ID查询耗材列表
     * 
     * @param categoryId 分类ID
     * @return 耗材列表
     */
    List<ConsumableDO> findByCategoryId(Long categoryId);

    /**
     * 根据负责人ID查询耗材列表
     * 
     * @param managerId 负责人ID
     * @return 耗材列表
     */
    List<ConsumableDO> findByManagerId(Long managerId);

    /**
     * 查询库存低于阈值的耗材列表
     * 
     * @return 耗材列表
     */
    @Query("SELECT c FROM ConsumableDO c WHERE c.stockQuantity <= c.warningThreshold")
    List<ConsumableDO> findLowStockConsumables();

    /**
     * 统计库存低于阈值的耗材数量
     * 
     * @param threshold 阈值
     * @return 数量
     */
    long countByStockQuantityLessThan(Integer threshold);

    /**
     * 统计库存低于预警阈值的耗材数量
     * 
     * @return 数量
     */
    @Query("SELECT COUNT(c) FROM ConsumableDO c WHERE c.stockQuantity <= c.warningThreshold")
    long countByStockLessThanMinStock();

    /**
     * 多条件分页查询耗材
     * 
     * @param consumableName 耗材名称
     * @param consumableCode 耗材编号
     * @param specification 规格型号
     * @param categoryId 分类ID
     * @param deptId 院系ID
     * @param status 状态
     * @param pageable 分页参数
     * @return 分页结果
     */
    @Query("SELECT c FROM ConsumableDO c WHERE " +
           "(:consumableName IS NULL OR c.consumableName LIKE %:consumableName%) AND " +
           "(:consumableCode IS NULL OR c.consumableCode LIKE %:consumableCode%) AND " +
           "(:specification IS NULL OR c.specification LIKE %:specification%) AND " +
           "(:categoryId IS NULL OR c.categoryId = :categoryId) AND " +
           "(:deptId IS NULL OR c.deptId = :deptId) AND " +
           "(:status IS NULL OR c.status = :status)")
    Page<ConsumableDO> findByConditions(
            @Param("consumableName") String consumableName,
            @Param("consumableCode") String consumableCode,
            @Param("specification") String specification,
            @Param("categoryId") Long categoryId,
            @Param("deptId") Long deptId,
            @Param("status") String status,
            Pageable pageable
    );

    /**
     * 统计各状态耗材数量
     * 
     * @param status 状态
     * @return 数量
     */
    long countByStatus(String status);

    /**
     * 统计院系耗材数量
     * 
     * @param deptId 院系ID
     * @return 数量
     */
    long countByDeptId(Long deptId);

    /**
     * 根据ID列表查询耗材列表
     * 
     * @param ids ID列表
     * @return 耗材列表
     */
    List<ConsumableDO> findByIdIn(List<Long> ids);

}