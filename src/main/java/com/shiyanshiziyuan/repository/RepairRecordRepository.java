package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.interceptor.entity.RepairRecordDO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 维修记录Repository
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface RepairRecordRepository extends JpaRepository<RepairRecordDO, Long> {

    /**
     * 根据工单ID查询维修记录
     */
    RepairRecordDO findByRepairId(Long repairId);

    /**
     * 根据设备ID查询维修记录
     */
    List<RepairRecordDO> findByEquipmentIdOrderByRepairStartTimeDesc(Long equipmentId);

    /**
     * 根据维修人员ID查询维修记录
     */
    Page<RepairRecordDO> findByMaintainerIdOrderByRepairStartTimeDesc(Long maintainerId, Pageable pageable);

    /**
     * 多条件查询维修记录列表
     */
    @Query("SELECT r FROM RepairRecordDO r WHERE r.delFlag = '0' " +
           "AND (:repairId IS NULL OR r.repairId = :repairId) " +
           "AND (:equipmentName IS NULL OR r.equipmentName LIKE %:equipmentName%) " +
           "AND (:maintainerName IS NULL OR r.maintainerName LIKE %:maintainerName%) " +
           "AND (:startTime IS NULL OR r.repairStartTime >= :startTime) " +
           "AND (:endTime IS NULL OR r.repairEndTime <= :endTime) " +
           "ORDER BY r.repairStartTime DESC")
    Page<RepairRecordDO> findByConditions(
            @Param("repairId") Long repairId,
            @Param("equipmentName") String equipmentName,
            @Param("maintainerName") String maintainerName,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            Pageable pageable);

    /**
     * 统计某个时间段的维修次数
     */
    @Query("SELECT COUNT(r) FROM RepairRecordDO r WHERE r.delFlag = '0' " +
           "AND r.repairStartTime >= :startTime AND r.repairEndTime <= :endTime")
    Long countByRepairTimeBetween(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 统计某个时间段的维修费用
     */
    @Query("SELECT SUM(r.repairCost) FROM RepairRecordDO r WHERE r.delFlag = '0' " +
           "AND r.repairStartTime >= :startTime AND r.repairEndTime <= :endTime")
    Double sumRepairCostByTimeBetween(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
}