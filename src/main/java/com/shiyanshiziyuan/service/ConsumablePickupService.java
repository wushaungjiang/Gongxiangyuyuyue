package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.dto.ConsumablePickupDTO;

/**
 * 耗材领用服务接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
public interface ConsumablePickupService {

    /**
     * 创建领用申请
     * 
     * @param dto 领用申请DTO
     * @param userId 用户ID
     * @param userName 用户名
     * @return 领用记录DTO
     */
    ConsumablePickupDTO createPickupRequest(ConsumablePickupDTO dto, Long userId, String userName);

    /**
     * 审批领用申请
     * 
     * @param id 领用记录ID
     * @param approverId 审批人ID
     * @param approverName 审批人姓名
     * @param status 审批状态
     * @param remark 备注
     */
    void approvePickupRequest(Long id, Long approverId, String approverName, String status, String remark);

    /**
     * 确认领用
     * 
     * @param id 领用记录ID
     */
    void confirmPickup(Long id);

    /**
     * 取消领用申请
     * 
     * @param id 领用记录ID
     * @param userId 用户ID
     */
    void cancelPickup(Long id, Long userId);

    /**
     * 获取领用记录详情
     * 
     * @param id 领用记录ID
     * @return 领用记录DTO
     */
    ConsumablePickupDTO getById(Long id);

    /**
     * 分页查询领用记录
     * 
     * @param page 页码
     * @param size 每页大小
     * @param consumableId 耗材ID
     * @param userId 用户ID
     * @param status 状态
     * @return 领用记录分页列表
     */
    PageResult<ConsumablePickupDTO> list(Integer page, Integer size, Long consumableId, Long userId, String status);

    /**
     * 查询用户的领用记录
     * 
     * @param userId 用户ID
     * @return 领用记录列表
     */
    java.util.List<ConsumablePickupDTO> listByUser(Long userId);

    /**
     * 查询耗材的领用记录
     * 
     * @param consumableId 耗材ID
     * @return 领用记录列表
     */
    java.util.List<ConsumablePickupDTO> listByConsumable(Long consumableId);

}