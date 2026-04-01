package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.dto.EquipmentRepairDTO;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

/**
 * 设备报修服务接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
public interface EquipmentRepairService {

    /**
     * 提交报修申请
     */
    EquipmentRepairDTO submitRepair(EquipmentRepairDTO dto);

    /**
     * 更新报修信息
     */
    EquipmentRepairDTO updateRepair(Long id, EquipmentRepairDTO dto);

    /**
     * 取消报修
     */
    void cancelRepair(Long id);

    /**
     * 根据ID查询
     */
    EquipmentRepairDTO getById(Long id);

    /**
     * 分页查询设备报修记录
     */
    PageResult<EquipmentRepairDTO> getByEquipmentId(Long equipmentId, Pageable pageable);

    /**
     * 分页查询用户的报修记录
     */
    PageResult<EquipmentRepairDTO> getByReporterId(Long reporterId, Pageable pageable);

    /**
     * 多条件搜索
     */
    PageResult<EquipmentRepairDTO> search(Long equipmentId, Long reporterId, String status,
                                           String faultType, String urgencyLevel,
                                           LocalDateTime startTime, LocalDateTime endTime,
                                           Pageable pageable);

    /**
     * 获取报修列表
     */
    PageResult<EquipmentRepairDTO> getRepairList(String status, String faultType, String equipmentName, Pageable pageable);

    /**
     * 获取我的报修记录
     */
    PageResult<EquipmentRepairDTO> getMyRepairs(Pageable pageable);

    /**
     * 开始处理报修
     */
    EquipmentRepairDTO startHandle(Long id, Long handlerId, String handlerName);

    /**
     * 完成报修
     */
    EquipmentRepairDTO completeRepair(Long id, String repairResult, java.math.BigDecimal repairCost);

    /**
     * 统计待处理报修数量
     */
    Long countPendingRepairs();

    /**
     * 审核报修申请（通过）
     */
    EquipmentRepairDTO approveRepair(Long id, Long auditorId, String auditorName, String remark);

    /**
     * 驳回报修申请
     */
    EquipmentRepairDTO rejectRepair(Long id, Long auditorId, String auditorName, String reason);

    /**
     * 录入维修详情
     */
    EquipmentRepairDTO recordRepairDetail(Long id, Long maintainerId, String maintainerName,
                                           String repairContent, String consumablesUsed);

    /**
     * 完成维修并更新设备状态
     */
    EquipmentRepairDTO finishRepair(Long id, String repairContent, String consumablesUsed,
                                     Long maintainerId, String maintainerName);

    /**
     * 获取待审核的报修列表
     */
    PageResult<EquipmentRepairDTO> getPendingApprovalRepairs(Pageable pageable);

    /**
     * 获取处理中的报修列表
     */
    PageResult<EquipmentRepairDTO> getInProgressRepairs(Pageable pageable);

    /**
     * 获取报修工单详情（包含维修记录）
     */
    EquipmentRepairDTO getDetailWithRecords(Long id);
}