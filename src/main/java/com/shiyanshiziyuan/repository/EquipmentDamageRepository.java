package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.interceptor.entity.EquipmentDamageDO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 设备损耗Repository接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface EquipmentDamageRepository extends JpaRepository<EquipmentDamageDO, Long> {

    /**
     * 根据设备ID查询损耗记录列表
     * 
     * @param equipmentId 设备ID
     * @return 损耗记录列表
     */
    List<EquipmentDamageDO> findByEquipmentId(Long equipmentId);

    /**
     * 根据设备ID分页查询损耗记录
     * 
     * @param equipmentId 设备ID
     * @param pageable 分页参数
     * @return 损耗记录分页列表
     */
    Page<EquipmentDamageDO> findByEquipmentId(Long equipmentId, Pageable pageable);

    /**
     * 根据上报人ID查询损耗记录列表
     * 
     * @param reporterId 上报人ID
     * @param pageable 分页参数
     * @return 损耗记录分页列表
     */
    Page<EquipmentDamageDO> findByReporterId(Long reporterId, Pageable pageable);

    /**
     * 根据处理状态查询损耗记录列表
     * 
     * @param status 处理状态
     * @param pageable 分页参数
     * @return 损耗记录分页列表
     */
    Page<EquipmentDamageDO> findByStatus(String status, Pageable pageable);

    /**
     * 根据设备ID和状态查询损耗记录列表
     * 
     * @param equipmentId 设备ID
     * @param status 处理状态
     * @return 损耗记录列表
     */
    List<EquipmentDamageDO> findByEquipmentIdAndStatus(Long equipmentId, String status);

    /**
     * 根据设备ID和状态分页查询损耗记录
     * 
     * @param equipmentId 设备ID
     * @param status 处理状态
     * @param pageable 分页参数
     * @return 损耗记录分页列表
     */
    Page<EquipmentDamageDO> findByEquipmentIdAndStatus(Long equipmentId, String status, Pageable pageable);

}