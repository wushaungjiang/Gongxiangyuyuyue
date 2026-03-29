package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.interceptor.entity.MaintenanceRecordDO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 维护记录Repository
 *
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface MaintenanceRecordRepository extends JpaRepository<MaintenanceRecordDO, Long>, JpaSpecificationExecutor<MaintenanceRecordDO> {

    /**
     * 根据计划ID查询维护记录
     */
    List<MaintenanceRecordDO> findByPlanId(Long planId);

    /**
     * 根据资源类型和资源ID查询维护记录
     */
    List<MaintenanceRecordDO> findByResourceTypeAndResourceId(String resourceType, Long resourceId);

    /**
     * 根据资源ID查询维护记录
     */
    List<MaintenanceRecordDO> findByResourceId(Long resourceId);

    /**
     * 根据设备ID查询维护记录并按创建时间倒序排列
     */
    List<MaintenanceRecordDO> findByResourceIdOrderByCreateTimeDesc(Long resourceId);
}