package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.interceptor.entity.MaintenancePlanDO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 维护计划Repository接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface MaintenancePlanRepository extends JpaRepository<MaintenancePlanDO, Long>, JpaSpecificationExecutor<MaintenancePlanDO> {

    /**
     * 根据资源类型和资源ID查询维护计划列表
     * 
     * @param resourceType 资源类型
     * @param resourceId 资源ID
     * @return 维护计划列表
     */
    List<MaintenancePlanDO> findByResourceTypeAndResourceId(String resourceType, Long resourceId);

    /**
     * 根据负责人ID查询维护计划列表
     * 
     * @param managerId 负责人ID
     * @param pageable 分页参数
     * @return 维护计划分页列表
     */
    Page<MaintenancePlanDO> findByManagerId(Long managerId, Pageable pageable);

    /**
     * 根据状态查询维护计划列表
     * 
     * @param status 状态
     * @param pageable 分页参数
     * @return 维护计划分页列表
     */
    Page<MaintenancePlanDO> findByStatus(String status, Pageable pageable);

    /**
     * 根据计划时间范围查询
     */
    List<MaintenancePlanDO> findByPlanTimeBetween(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 根据资源ID查询
     */
    List<MaintenancePlanDO> findByResourceId(Long resourceId);

    /**
     * 查询指定时间段内指定资源的维护计划
     * 
     * @param resourceType 资源类型
     * @param resourceId 资源ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 维护计划列表
     */
    List<MaintenancePlanDO> findByResourceTypeAndResourceIdAndPlanTimeBetween(
            String resourceType, Long resourceId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 根据资源ID、资源类型和状态列表查询维护计划
     * 
     * @param resourceId 资源ID
     * @param resourceType 资源类型
     * @param statusList 状态列表
     * @return 维护计划列表
     */
    List<MaintenancePlanDO> findByResourceIdAndResourceTypeAndStatusIn(
            Long resourceId, String resourceType, List<String> statusList);

}