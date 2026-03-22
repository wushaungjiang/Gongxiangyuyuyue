package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.dto.MaintenancePlanDTO;
import com.shiyanshiziyuan.dto.MaintenancePlanVO;
import com.shiyanshiziyuan.dto.MaintenanceRecordDTO;
import com.shiyanshiziyuan.dto.MaintenanceRecordVO;
import com.shiyanshiziyuan.common.PageResult;

/**
 * 维护管理Service接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
public interface MaintenanceService {

    /**
     * 创建维护计划
     * 
     * @param dto 维护计划DTO
     * @return 计划ID
     */
    Long createPlan(MaintenancePlanDTO dto);

    /**
     * 更新维护计划
     * 
     * @param id 计划ID
     * @param dto 维护计划DTO
     */
    void updatePlan(Long id, MaintenancePlanDTO dto);

    /**
     * 取消维护计划
     * 
     * @param id 计划ID
     */
    void cancelPlan(Long id);

    /**
     * 开始执行维护计划
     * 
     * @param id 计划ID
     */
    void startPlan(Long id);

    /**
     * 完成维护计划
     * 
     * @param id 计划ID
     * @param recordDTO 维护记录DTO
     */
    void completePlan(Long id, MaintenanceRecordDTO recordDTO);

    /**
     * 分页查询维护计划列表
     * 
     * @param resourceType 资源类型（可选）
     * @param status 状态（可选）
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 计划列表
     */
    PageResult<MaintenancePlanVO> listPlans(String resourceType, String status, Integer pageNum, Integer pageSize);

    /**
     * 根据ID查询维护计划详情
     * 
     * @param id 计划ID
     * @return 计划详情
     */
    MaintenancePlanVO getPlanById(Long id);

    /**
     * 创建维护记录
     * 
     * @param dto 维护记录DTO
     * @return 记录ID
     */
    Long createRecord(MaintenanceRecordDTO dto);

    /**
     * 分页查询维护记录列表
     * 
     * @param resourceType 资源类型（可选）
     * @param resourceId 资源ID（可选）
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 记录列表
     */
    PageResult<MaintenanceRecordVO> listRecords(String resourceType, Long resourceId, Integer pageNum, Integer pageSize);

    /**
     * 根据ID查询维护记录详情
     * 
     * @param id 记录ID
     * @return 记录详情
     */
    MaintenanceRecordVO getRecordById(Long id);

}