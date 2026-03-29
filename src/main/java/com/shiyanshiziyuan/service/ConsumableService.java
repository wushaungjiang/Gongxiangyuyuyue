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

    /**
     * 获取所有耗材列表
     * 
     * @return 耗材列表
     */
    List<ConsumableVO> listAll();

    /**
     * 获取低库存耗材列表
     * 
     * @return 低库存耗材列表
     */
    List<ConsumableVO> getLowStockConsumables();

    /**
     * 获取可用耗材列表（状态为正常且有库存）
     * 
     * @return 可用耗材列表
     */
    List<ConsumableVO> getAvailableConsumables();

    /**
     * 设置耗材预警阈值
     * 
     * @param consumableId 耗材ID
     * @param threshold 预警阈值
     */
    void setWarningThreshold(Long consumableId, Integer threshold);

    /**
     * 分页查询低库存耗材列表
     * 
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 低库存耗材分页列表
     */
    PageResult<ConsumableWarningVO> listLowStockConsumables(Integer pageNum, Integer pageSize);

    /**
     * 获取库存预警统计信息
     * 
     * @return 统计信息
     */
    java.util.Map<String, Object> getStockWarningStatistics();

    /**
     * 忽略库存预警
     * 
     * @param consumableId 耗材ID
     */
    void ignoreStockWarning(Long consumableId);

    /**
     * 耗材入库
     * 
     * @param consumableId 耗材 ID
     * @param quantity 入库数量
     */
    void restockConsumable(Long consumableId, Integer quantity);

    /**
     * 分页查询可用耗材列表（带筛选条件）
     *
     * @param consumableName 耗材名称（可选）
     * @param deptId 院系 ID（可选）
     * @param categoryId 分类 ID（可选）
     * @param minStock 最小库存（可选）
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 分页结果
     */
    PageResult<ConsumableVO> listAvailableConsumables(String consumableName, Long deptId, Long categoryId, Integer minStock,
                                                       Integer pageNum, Integer pageSize);

    /**
     * 上传耗材图片
     *
     * @param id 耗材ID
     * @param imageUrl 图片路径
     * @return 是否成功
     */
    Boolean uploadConsumableImage(Long id, String imageUrl);

}