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
}