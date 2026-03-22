package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.dto.*;

import java.util.List;

/**
 * 耗材服务接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
public interface ConsumableService {

    /**
     * 创建耗材
     * 
     * @param dto 耗材创建DTO
     * @return 耗材ID
     */
    Long createConsumable(ConsumableCreateDTO dto);

    /**
     * 更新耗材信息
     * 
     * @param dto 耗材更新DTO
     */
    void updateConsumable(ConsumableUpdateDTO dto);

    /**
     * 删除耗材
     * 
     * @param id 耗材ID
     */
    void deleteConsumable(Long id);

    /**
     * 根据ID查询耗材详情
     * 
     * @param id 耗材ID
     * @return 耗材VO
     */
    ConsumableVO getConsumableById(Long id);

    /**
     * 分页查询耗材列表
     * 
     * @param dto 查询条件DTO
     * @return 分页结果
     */
    PageResult<ConsumableVO> listConsumables(ConsumableQueryDTO dto);

    /**
     * 查询库存预警耗材列表
     * 
     * @return 预警耗材列表
     */
    List<ConsumableWarningVO> listLowStockWarnings();

    /**
     * 更新耗材库存
     * 
     * @param id 耗材ID
     * @param quantity 变动数量（正数为增加，负数为减少）
     */
    void updateStock(Long id, Integer quantity);

    /**
     * 处理库存预警
     * 
     * @param warningId 预警ID
     */
    void handleWarning(Long warningId);

    /**
     * 查询耗材预警记录
     * 
     * @param consumableName 耗材名称
     * @param status 处理状态
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 分页结果
     */
    PageResult<ConsumableWarningVO> listWarnings(String consumableName, String status, Integer pageNum, Integer pageSize);

}