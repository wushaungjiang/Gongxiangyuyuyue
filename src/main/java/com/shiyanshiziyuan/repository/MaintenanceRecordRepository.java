package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.interceptor.entity.MaintenanceRecordDO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * 维护记录Repository接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface MaintenanceRecordRepository extends JpaRepository<MaintenanceRecordDO, Long> {

    /**
     * 根据计划ID查询维护记录
     * 
     * @param planId 计划ID
     * @return 维护记录
     */
    MaintenanceRecordDO findByPlanId(Long planId);

    /**
     * 根据资源类型和资源ID查询维护记录列表
     * 
     * @param resourceType 资源类型
     * @param resourceId 资源ID
     * @param pageable 分页参数
     * @return 维护记录分页列表
     */
    Page<MaintenanceRecordDO> findByResourceTypeAndResourceId(String resourceType, Long resourceId, Pageable pageable);

    /**
     * 根据执行人ID查询维护记录列表
     * 
     * @param executorId 执行人ID
     * @param pageable 分页参数
     * @return 维护记录分页列表
     */
    Page<MaintenanceRecordDO> findByExecutorId(Long executorId, Pageable pageable);

    /**
     * 根据资源类型查询维护记录列表
     * 
     * @param resourceType 资源类型
     * @param pageable 分页参数
     * @return 维护记录分页列表
     */
    Page<MaintenanceRecordDO> findByResourceType(String resourceType, Pageable pageable);

}