package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.interceptor.entity.EquipmentRepairDO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 设备报修Repository
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface EquipmentRepairRepository extends JpaRepository<EquipmentRepairDO, Long> {

    /**
     * 根据设备ID查询报修记录
     */
    Page<EquipmentRepairDO> findByEquipmentId(Long equipmentId, Pageable pageable);

    /**
     * 根据报修人ID查询
     */
    Page<EquipmentRepairDO> findByReporterId(Long reporterId, Pageable pageable);

    /**
     * 根据状态查询
     */
    Page<EquipmentRepairDO> findByStatus(String status, Pageable pageable);

    /**
     * 多条件查询
     */
    @Query("SELECT r FROM EquipmentRepairDO r WHERE " +
            "(:equipmentId IS NULL OR r.equipmentId = :equipmentId) AND " +
            "(:reporterId IS NULL OR r.reporterId = :reporterId) AND " +
            "(:status IS NULL OR r.status = :status) AND " +
            "(:faultType IS NULL OR r.faultType = :faultType) AND " +
            "(:urgencyLevel IS NULL OR r.urgency = :urgencyLevel) AND " +
            "(:equipmentName IS NULL OR r.equipmentName LIKE CONCAT('%', :equipmentName, '%')) AND " +
            "(:startTime IS NULL OR r.createTime >= :startTime) AND " +
            "(:endTime IS NULL OR r.createTime <= :endTime)")
    Page<EquipmentRepairDO> search(
            @Param("equipmentId") Long equipmentId,
            @Param("reporterId") Long reporterId,
            @Param("status") String status,
            @Param("faultType") String faultType,
            @Param("urgencyLevel") String urgencyLevel,
            @Param("equipmentName") String equipmentName,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            Pageable pageable
    );

    /**
     * 统计待处理报修数量
     */
    Long countByStatus(String status);

    /**
     * 查询指定时间范围内的报修记录
     */
    List<EquipmentRepairDO> findByCreateTimeBetween(LocalDateTime start, LocalDateTime end);

    /**
     * 根据处理人查询
     */
    Page<EquipmentRepairDO> findByHandlerId(Long handlerId, Pageable pageable);

    /**
     * 根据状态查询并按创建时间倒序排列
     */
    List<EquipmentRepairDO> findByStatusOrderByCreateTimeDesc(String status);

    /**
     * 根据状态和创建时间范围查询
     */
    List<EquipmentRepairDO> findByStatusAndCreateTimeBetween(
            String status,
            LocalDateTime startTime,
            LocalDateTime endTime
    );

    /**
     * 根据维修人ID查询
     */
    Page<EquipmentRepairDO> findByMaintainerId(Long maintainerId, Pageable pageable);
}