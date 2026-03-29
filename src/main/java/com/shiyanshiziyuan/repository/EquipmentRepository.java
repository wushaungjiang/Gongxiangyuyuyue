package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.interceptor.entity.EquipmentDO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 实验设备Repository接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface EquipmentRepository extends JpaRepository<EquipmentDO, Long>, JpaSpecificationExecutor<EquipmentDO> {

    /**
     * 根据设备编号查询设备
     *
     * @param equipmentNo 设备编号
     * @return 设备实体
     */
    Optional<EquipmentDO> findByEquipmentNo(String equipmentNo);

    /**
     * 根据状态查询设备列表
     * 
     * @param status 状态
     * @return 设备列表
     */
    List<EquipmentDO> findByStatus(String status);

    /**
     * 根据实验室房间ID查询设备列表
     *
     * @param labRoomId 实验室房间ID
     * @return 设备列表
     */
    List<EquipmentDO> findByLabRoomId(Long labRoomId);

    /**
     * 根据分类查询设备列表
     *
     * @param category 分类
     * @return 设备列表
     */
    List<EquipmentDO> findByCategory(String category);

    /**
     * 根据负责人ID查询设备列表
     * 
     * @param managerId 负责人ID
     * @return 设备列表
     */
    List<EquipmentDO> findByManagerId(Long managerId);

    /**
     * 多条件分页查询设备
     *
     * @param equipmentName 设备名称
     * @param equipmentNo 设备编号
     * @param category 分类
     * @param labRoomId 实验室房间ID
     * @param status 状态
     * @param pageable 分页参数
     * @return 分页结果
     */
    @Query("SELECT e FROM EquipmentDO e WHERE " +
            "(:equipmentName IS NULL OR e.equipmentName LIKE CONCAT('%', :equipmentName, '%')) AND " +
            "(:equipmentNo IS NULL OR e.equipmentNo LIKE CONCAT('%', :equipmentNo, '%')) AND " +
            "(:category IS NULL OR e.category = :category) AND " +
            "(:labRoomId IS NULL OR e.labRoomId = :labRoomId) AND " +
            "(:status IS NULL OR e.status = :status)")
    Page<EquipmentDO> findByConditions(
            @Param("equipmentName") String equipmentName,
            @Param("equipmentNo") String equipmentNo,
            @Param("category") String category,
            @Param("labRoomId") Long labRoomId,
            @Param("status") String status,
            Pageable pageable
    );
    /**
     * 统计各状态设备数量
     *
     * @param status 状态
     * @return 数量
     */
    long countByStatus(String status);

    /**
     * 统计实验室房间设备数量
     *
     * @param labRoomId 实验室房间ID
     * @return 数量
     */
    long countByLabRoomId(Long labRoomId);

    /**
     * 查询即将报废的设备（购置日期超过指定年限）
     *
     * @param years 年限
     * @param pageable 分页参数
     * @return 设备列表
     */
    @Query(value = "SELECT * FROM t_equipment e WHERE e.purchase_date < DATE_SUB(CURRENT_DATE, INTERVAL :years YEAR)",
            nativeQuery = true)
    Page<EquipmentDO> findOldEquipments(@Param("years") int years, Pageable pageable);

    /**
     * 根据院系ID查询设备列表
     *
     * @param deptId 院系ID
     * @return 设备列表
     */
    List<EquipmentDO> findByDeptId(Long deptId);

    /**
     * 根据状态和是否跨院系查询设备列表
     *
     * @param status 状态
     * @param isCrossDept 是否跨院系
     * @return 设备列表
     */
    List<EquipmentDO> findByStatusAndIsCrossDept(String status, String isCrossDept);

    /**
     * 统计院系设备数量
     *
     * @param deptId 院系 ID
     * @return 数量
     */
    long countByDeptId(Long deptId);

    /**
     * 根据状态分页查询设备
     *
     * @param status 状态
     * @param pageable 分页参数
     * @return 分页结果
     */
    Page<EquipmentDO> findByStatus(String status, Pageable pageable);

    /**
     * 根据状态和院系 ID 分页查询设备
     *
     * @param status 状态
     * @param deptId 院系 ID
     * @param pageable 分页参数
     * @return 分页结果
     */
    Page<EquipmentDO> findByStatusAndDeptId(String status, Long deptId, Pageable pageable);

    /**
     * 根据状态和可用数量分页查询设备
     *
     * @param status 状态
     * @param minQuantity 最小可用数量
     * @param pageable 分页参数
     * @return 分页结果
     */
    Page<EquipmentDO> findByStatusAndAvailableQuantityGreaterThanEqual(String status, Integer minQuantity, Pageable pageable);

    /**
     * 根据状态、院系 ID 和可用数量分页查询设备
     *
     * @param status 状态
     * @param deptId 院系 ID
     * @param minQuantity 最小可用数量
     * @param pageable 分页参数
     * @return 分页结果
     */
    Page<EquipmentDO> findByStatusAndDeptIdAndAvailableQuantityGreaterThanEqual(
            String status, Long deptId, Integer minQuantity, Pageable pageable);
}