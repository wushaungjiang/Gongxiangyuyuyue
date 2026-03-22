package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.dto.DamageReportDTO;
import com.shiyanshiziyuan.dto.EquipmentDamageVO;
import com.shiyanshiziyuan.common.PageResult;

/**
 * 设备损耗Service接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
public interface EquipmentDamageService {

    /**
     * 上报设备损耗
     * 
     * @param dto 损耗上报DTO
     * @param userId 上报人ID
     * @return 损耗ID
     */
    Long reportDamage(DamageReportDTO dto, Long userId);

    /**
     * 处理设备损耗
     * 
     * @param id 损耗ID
     */
    void handleDamage(Long id);

    /**
     * 分页查询设备损耗列表
     * 
     * @param equipmentId 设备ID（可选）
     * @param status 处理状态（可选）
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 损耗列表
     */
    PageResult<EquipmentDamageVO> listDamages(Long equipmentId, String status, Integer pageNum, Integer pageSize);

    /**
     * 根据ID查询设备损耗详情
     * 
     * @param id 损耗ID
     * @return 损耗详情
     */
    EquipmentDamageVO getDamageById(Long id);

}