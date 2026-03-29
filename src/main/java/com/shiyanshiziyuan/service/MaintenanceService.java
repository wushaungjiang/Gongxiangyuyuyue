package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.dto.MaintenancePlanDTO;
import com.shiyanshiziyuan.dto.MaintenancePlanVO;
import com.shiyanshiziyuan.dto.MaintenanceRecordDTO;
import com.shiyanshiziyuan.dto.MaintenanceRecordVO;
import com.shiyanshiziyuan.common.PageResult;

import java.util.List;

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
     * @param userId 创建人ID
     * @param userName 创建人姓名
     * @return 计划ID
     */
    Long createPlan(MaintenancePlanDTO dto, Long userId, String userName);

    /**
     * 更新维护计划
     * 
     * @param id 计划ID
     * @param dto 维护计划DTO
     */
    void updatePlan(Long id, MaintenancePlanDTO dto);

    /**
     * 删除维护计划
     * 
     * @param id 计划ID
     */
    void deletePlan(Long id);

    /**
     * 根据ID查询维护计划详情
     * 
     * @param id 计划ID
     * @return 计划详情
     */
    MaintenancePlanVO getPlanById(Long id);

    /**
     * 分页查询维护计划列表
     * 
     * @param equipmentId 设备ID（可选）
     * @param status 状态（可选）
     * @param page 页码
     * @param size 每页大小
     * @return 计划列表
     */
    PageResult<MaintenancePlanVO> listPlans(Long equipmentId, String status, Integer page, Integer size);

    /**
     * 获取设备的维护计划列表
     * 
     * @param equipmentId 设备ID
     * @return 计划列表
     */
    List<MaintenancePlanDTO> listPlansByEquipment(Long equipmentId);

    /**
     * 创建维护记录
     * 
     * @param dto 维护记录DTO
     * @param userId 维护人ID
     * @param userName 维护人姓名
     * @return 记录ID
     */
    Long createRecord(MaintenanceRecordDTO dto, Long userId, String userName);

    /**
     * 更新维护记录
     * 
     * @param id 记录ID
     * @param dto 维护记录DTO
     */
    void updateRecord(Long id, MaintenanceRecordDTO dto);

    /**
     * 根据ID查询维护记录详情
     * 
     * @param id 记录ID
     * @return 记录详情
     */
    MaintenanceRecordVO getRecordById(Long id);

    /**
     * 分页查询维护记录列表
     * 
     * @param equipmentId 设备ID（可选）
     * @param planId 计划ID（可选）
     * @param page 页码
     * @param size 每页大小
     * @return 记录列表
     */
    PageResult<MaintenanceRecordVO> listRecords(Long equipmentId, Long planId, Integer page, Integer size);

    /**
     * 获取设备的维护记录列表
     * 
     * @param equipmentId 设备ID
     * @return 记录列表
     */
    List<MaintenanceRecordDTO> listRecordsByEquipment(Long equipmentId);

}