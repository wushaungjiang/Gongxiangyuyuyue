package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.dto.MaintenanceReminderDTO;

/**
 * 维护提醒服务接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
public interface MaintenanceReminderService {

    /**
     * 创建维护提醒
     * 
     * @param dto 维护提醒DTO
     * @return 维护提醒DTO
     */
    MaintenanceReminderDTO createReminder(MaintenanceReminderDTO dto);

    /**
     * 批量发送维护提醒
     * 
     * @param planId 维护计划ID
     */
    void batchSendReminders(Long planId);

    /**
     * 确认维护提醒
     * 
     * @param id 提醒ID
     */
    void confirmReminder(Long id);

    /**
     * 分页查询维护提醒
     * 
     * @param page 页码
     * @param size 每页大小
     * @param status 状态
     * @param reminderType 提醒类型
     * @return 维护提醒分页列表
     */
    PageResult<MaintenanceReminderDTO> list(Integer page, Integer size, String status, String reminderType);

    /**
     * 获取维护提醒详情
     * 
     * @param id 提醒ID
     * @return 维护提醒DTO
     */
    MaintenanceReminderDTO getById(Long id);

    /**
     * 删除维护提醒
     * 
     * @param id 提醒ID
     */
    void delete(Long id);

    /**
     * 更新维护提醒
     * 
     * @param dto 维护提醒DTO
     * @return 维护提醒DTO
     */
    MaintenanceReminderDTO update(MaintenanceReminderDTO dto);

    /**
     * 分页查询维护提醒（兼容旧接口）
     * 
     * @param reminderType 提醒类型
     * @param reminderStatus 提醒状态
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 维护提醒分页列表
     */
    PageResult<MaintenanceReminderDTO> listReminders(String reminderType, String reminderStatus, Integer pageNum, Integer pageSize);

    /**
     * 发送提醒
     * 
     * @param id 提醒ID
     */
    void sendReminder(Long id);

    /**
     * 标记为已读
     * 
     * @param id 提醒ID
     */
    void markAsRead(Long id);

    /**
     * 发送通知
     * 
     * @param id 提醒ID
     */
    void sendNotification(Long id);

    /**
     * 检查并发送维护提醒
     */
    void checkMaintenanceReminders();

    /**
     * 检查并发送库存预警
     */
    void checkStockWarnings();

}