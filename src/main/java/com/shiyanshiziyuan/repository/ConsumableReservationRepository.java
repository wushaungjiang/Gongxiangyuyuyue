
package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.interceptor.entity.ConsumableReservationDO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 耗材预约数据访问层
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface ConsumableReservationRepository extends JpaRepository<ConsumableReservationDO, Long> {

    /**
     * 根据用户ID分页查询预约记录
     * 
     * @param userId 用户ID
     * @param pageable 分页参数
     * @return 预约记录分页列表
     */
    Page<ConsumableReservationDO> findByUserId(Long userId, Pageable pageable);

    /**
     * 根据耗材ID查询预约记录
     * 
     * @param consumableId 耗材ID
     * @param pageable 分页参数
     * @return 预约记录分页列表
     */
    Page<ConsumableReservationDO> findByConsumableId(Long consumableId, Pageable pageable);

    /**
     * 根据状态分页查询预约记录
     * 
     * @param status 预约状态
     * @param pageable 分页参数
     * @return 预约记录分页列表
     */
    Page<ConsumableReservationDO> findByStatus(String status, Pageable pageable);

    /**
     * 根据状态查询所有预约记录
     * 
     * @param status 预约状态
     * @return 预约记录列表
     */
    List<ConsumableReservationDO> findAllByStatus(String status);

    /**
     * 根据状态统计预约数量
     * 
     * @param status 预约状态
     * @return 预约数量
     */
    long countByStatus(String status);

    /**
     * 根据耗材ID和状态查询预约记录
     * 
     * @param consumableId 耗材ID
     * @param status 状态
     * @return 预约记录列表
     */
    List<ConsumableReservationDO> findByConsumableIdAndStatus(Long consumableId, String status);

    /**
     * 根据用户ID和状态查询预约记录
     * 
     * @param userId 用户ID
     * @param status 状态
     * @return 预约记录列表
     */
    List<ConsumableReservationDO> findByUserIdAndStatus(Long userId, String status);
    
    /**
     * 根据用户ID和状态分页查询预约记录
     * 
     * @param userId 用户ID
     * @param status 状态
     * @param pageable 分页参数
     * @return 预约记录分页列表
     */
    Page<ConsumableReservationDO> findByUserIdAndStatus(Long userId, String status, Pageable pageable);

    /**
     * 根据用户ID和耗材名称模糊查询预约记录
     * 
     * @param userId 用户ID
     * @param consumableName 耗材名称
     * @param pageable 分页参数
     * @return 预约记录分页列表
     */
    Page<ConsumableReservationDO> findByUserIdAndConsumableNameContaining(Long userId, String consumableName, Pageable pageable);

    /**
     * 根据用户ID、耗材名称和状态查询预约记录
     * 
     * @param userId 用户ID
     * @param consumableName 耗材名称
     * @param status 状态
     * @param pageable 分页参数
     * @return 预约记录分页列表
     */
    Page<ConsumableReservationDO> findByUserIdAndConsumableNameContainingAndStatus(Long userId, String consumableName, String status, Pageable pageable);

    /**
     * 多条件查询预约记录
     * 
     * @param userId 用户ID
     * @param userName 用户姓名
     * @param consumableId 耗材ID
     * @param consumableName 耗材名称
     * @param deptId 院系ID
     * @param status 预约状态
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param pageable 分页参数
     * @return 预约记录分页列表
     */
    @Query("SELECT r FROM ConsumableReservationDO r WHERE " +
           "(:userId IS NULL OR r.userId = :userId) AND " +
           "(:userName IS NULL OR r.userName LIKE %:userName%) AND " +
           "(:consumableId IS NULL OR r.consumableId = :consumableId) AND " +
           "(:consumableName IS NULL OR r.consumableName LIKE %:consumableName%) AND " +
           "(:deptId IS NULL OR r.deptId = :deptId) AND " +
           "(:status IS NULL OR r.status = :status) AND " +
           "(:startTime IS NULL OR r.expectedUseTime >= :startTime) AND " +
           "(:endTime IS NULL OR r.expectedUseTime <= :endTime)")
    Page<ConsumableReservationDO> findByConditions(
            @Param("userId") Long userId,
            @Param("userName") String userName,
            @Param("consumableId") Long consumableId,
            @Param("consumableName") String consumableName,
            @Param("deptId") Long deptId,
            @Param("status") String status,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            Pageable pageable);

    /**
     * 统计用户在指定时间段内的耗材预约数量
     * 
     * @param userId 用户ID
     * @param consumableId 耗材ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 预约数量
     */
    @Query("SELECT SUM(r.quantity) FROM ConsumableReservationDO r WHERE r.userId = :userId " +
           "AND r.consumableId = :consumableId AND r.status IN ('0', '1') " +
           "AND r.expectedUseTime >= :startTime AND r.expectedUseTime <= :endTime")
    Integer sumQuantityByUserAndConsumableAndTimeRange(
            @Param("userId") Long userId,
            @Param("consumableId") Long consumableId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

}
