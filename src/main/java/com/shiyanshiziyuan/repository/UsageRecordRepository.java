package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.interceptor.entity.UsageRecordDO;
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
 * 使用登记数据访问层
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface UsageRecordRepository extends JpaRepository<UsageRecordDO, Long>, JpaSpecificationExecutor<UsageRecordDO> {

    /**
     * 根据使用人ID查询使用记录列表
     * 
     * @param userId 使用人ID
     * @return 使用记录列表
     */
    List<UsageRecordDO> findByUserId(Long userId);

    /**
     * 根据使用人ID分页查询使用记录
     * 
     * @param userId 使用人ID
     * @param pageable 分页参数
     * @return 使用记录分页列表
     */
    Page<UsageRecordDO> findByUserId(Long userId, Pageable pageable);

    /**
     * 根据资源类型和资源ID查询使用记录列表
     * 
     * @param resourceType 资源类型
     * @param resourceId 资源ID
     * @return 使用记录列表
     */
    List<UsageRecordDO> findByResourceTypeAndResourceId(String resourceType, Long resourceId);

    /**
     * 根据资源类型和资源ID分页查询使用记录
     * 
     * @param resourceType 资源类型
     * @param resourceId 资源ID
     * @param pageable 分页参数
     * @return 使用记录分页列表
     */
    Page<UsageRecordDO> findByResourceTypeAndResourceId(String resourceType, Long resourceId, Pageable pageable);

    /**
     * 根据创建时间范围查询使用记录
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 使用记录列表
     */
    List<UsageRecordDO> findByCreateTimeBetween(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 根据创建时间范围分页查询使用记录
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param pageable 分页参数
     * @return 使用记录分页列表
     */
    Page<UsageRecordDO> findByCreateTimeBetween(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);

    /**
     * 统计指定时间段内的使用记录数量
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 使用记录数量
     */
    @Query("SELECT COUNT(u) FROM UsageRecordDO u WHERE u.createTime BETWEEN :startTime AND :endTime")
    Long countByCreateTimeBetween(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 按资源类型统计使用记录数量
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计结果列表
     */
    @Query("SELECT u.resourceType, COUNT(u) FROM UsageRecordDO u WHERE u.createTime BETWEEN :startTime AND :endTime GROUP BY u.resourceType")
    List<Object[]> countGroupByResourceType(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 按资源ID统计使用记录数量
     * 
     * @param resourceType 资源类型
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计结果列表
     */
    @Query("SELECT u.resourceId, u.resourceName, COUNT(u) FROM UsageRecordDO u WHERE u.resourceType = :resourceType AND u.createTime BETWEEN :startTime AND :endTime GROUP BY u.resourceId, u.resourceName")
    List<Object[]> countGroupByResourceId(@Param("resourceType") String resourceType, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 根据条件分页查询使用记录（支持JpaSpecificationExecutor）
     * 
     * @param spec 查询条件
     * @param pageable 分页参数
     * @return 使用记录分页列表
     */
    Page<UsageRecordDO> findAll(org.springframework.data.jpa.domain.Specification<UsageRecordDO> spec, Pageable pageable);

}