package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.interceptor.entity.EquipmentMaintenanceDO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * 设备维护Repository
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface EquipmentMaintenanceRepository extends JpaRepository<EquipmentMaintenanceDO, Long> {

    /**
     * 根据设备ID查询维护记录
     */
    List<EquipmentMaintenanceDO> findByEquipmentIdOrderByPlanDateDesc(Long equipmentId);

    /**
     * 根据设备ID和状态查询
     */
    List<EquipmentMaintenanceDO> findByEquipmentIdAndStatus(Long equipmentId, String status);

    /**
     * 查询待维护记录
     */
    List<EquipmentMaintenanceDO> findByStatusOrderByPlanDateAsc(String status);

    /**
     * 查询指定日期范围内的待维护记录
     */
    @Query("SELECT m FROM EquipmentMaintenanceDO m WHERE m.planDate BETWEEN :startDate AND :endDate AND m.status = '0' ORDER BY m.planDate ASC")
    List<EquipmentMaintenanceDO> findPendingMaintenanceBetweenDates(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    /**
     * 根据维护人查询
     */
    List<EquipmentMaintenanceDO> findByMaintainerIdOrderByPlanDateDesc(Long maintainerId);

    /**
     * 统计设备维护次数
     */
    Long countByEquipmentId(Long equipmentId);

    /**
     * 根据状态统计数量
     */
    long countByStatus(String status);
    
    /**
     * 根据状态和计划日期范围查询维护记录，按计划日期升序
     */
    List<EquipmentMaintenanceDO> findByStatusAndPlanDateBetweenOrderByPlanDateAsc(String status, LocalDate startDate, LocalDate endDate);

    /**
     * 根据状态和计划日期之前查询维护记录，按计划日期升序
     */
    List<EquipmentMaintenanceDO> findByStatusAndPlanDateBeforeOrderByPlanDateAsc(String status, LocalDate planDate);
    
    /**
     * 根据计划日期范围查询维护记录，按计划日期升序
     */
    List<EquipmentMaintenanceDO> findByPlanDateBetweenOrderByPlanDateAsc(LocalDate startDate, LocalDate endDate);
}