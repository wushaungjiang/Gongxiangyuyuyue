package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.interceptor.entity.MaintenanceReminderDO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 维护提醒数据访问层
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface MaintenanceReminderRepository extends JpaRepository<MaintenanceReminderDO, Long>, 
        JpaSpecificationExecutor<MaintenanceReminderDO> {

    /**
     * 根据计划ID和提醒状态查询
     */
    List<MaintenanceReminderDO> findByPlanIdAndReminderStatus(Long planId, String reminderStatus);

    /**
     * 根据资源ID、提醒类型和状态查询
     */
    List<MaintenanceReminderDO> findByResourceIdAndReminderTypeAndReminderStatus(
        Long resourceId, String reminderType, String reminderStatus);

    /**
     * 根据接收人ID查询
     */
    List<MaintenanceReminderDO> findByReceiverId(Long receiverId);

    /**
     * 根据提醒状态查询
     */
    List<MaintenanceReminderDO> findByReminderStatus(String reminderStatus);
}