package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.interceptor.entity.LabRoomDO;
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
 * 实验室场地Repository接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface LabRoomRepository extends JpaRepository<LabRoomDO, Long>, JpaSpecificationExecutor<LabRoomDO> {

    /**
     * 根据场地编号查询
     * 
     * @param roomCode 场地编号
     * @return 场地实体
     */
    Optional<LabRoomDO> findByRoomCode(String roomCode);

    /**
     * 根据状态查询场地列表
     * 
     * @param status 状态
     * @return 场地列表
     */
    List<LabRoomDO> findAllByStatus(String status);

    /**
     * 根据状态分页查询场地
     * 
     * @param status 状态
     * @param pageable 分页参数
     * @return 场地分页列表
     */
    Page<LabRoomDO> findByStatus(String status, Pageable pageable);

    /**
     * 根据状态和院系 ID 分页查询场地
     * 
     * @param status 状态
     * @param deptId 院系 ID
     * @param pageable 分页参数
     * @return 场地分页列表
     */
    Page<LabRoomDO> findByStatusAndDeptId(String status, Long deptId, Pageable pageable);

    /**
     * 根据状态和最小容量分页查询场地
     * 
     * @param status 状态
     * @param minCapacity 最小容量
     * @param pageable 分页参数
     * @return 场地分页列表
     */
    Page<LabRoomDO> findByStatusAndCapacityGreaterThanEqual(String status, Integer minCapacity, Pageable pageable);

    /**
     * 根据状态、院系 ID 和最小容量分页查询场地
     * 
     * @param status 状态
     * @param deptId 院系 ID
     * @param minCapacity 最小容量
     * @param pageable 分页参数
     * @return 场地分页列表
     */
    Page<LabRoomDO> findByStatusAndDeptIdAndCapacityGreaterThanEqual(String status, Long deptId, Integer minCapacity, Pageable pageable);

    /**
     * 根据院系ID查询场地列表
     * 
     * @param deptId 院系ID
     * @return 场地列表
     */
    List<LabRoomDO> findByDeptId(Long deptId);

    /**
     * 根据院系ID分页查询场地
     * 
     * @param deptId 院系ID
     * @param pageable 分页参数
     * @return 场地分页列表
     */
    Page<LabRoomDO> findAllByDeptId(Long deptId, Pageable pageable);

    /**
     * 根据分类ID查询场地列表
     * 
     * @param categoryId 分类ID
     * @return 场地列表
     */
    List<LabRoomDO> findByCategoryId(Long categoryId);

    /**
     * 根据负责人ID查询场地列表
     * 
     * @param managerId 负责人ID
     * @return 场地列表
     */
    List<LabRoomDO> findByManagerId(Long managerId);

    /**
     * 查询可跨院系的场地列表
     * 
     * @param isCrossDept 是否可跨院系
     * @return 场地列表
     */
    List<LabRoomDO> findByIsCrossDept(String isCrossDept);

    /**
     * 根据状态和是否可跨院系查询场地列表
     * 
     * @param status 状态
     * @param isCrossDept 是否可跨院系
     * @return 场地列表
     */
    List<LabRoomDO> findByStatusAndIsCrossDept(String status, String isCrossDept);

    /**
     * 多条件查询场地
     * 
     * @param roomName 场地名称
     * @param roomCode 场地编号
     * @param categoryId 分类ID
     * @param deptId 院系ID
     * @param status 状态
     * @param pageable 分页参数
     * @return 场地分页列表
     */
    @Query("SELECT l FROM LabRoomDO l WHERE " +
           "(:roomName IS NULL OR l.roomName LIKE %:roomName%) AND " +
           "(:roomCode IS NULL OR l.roomCode LIKE %:roomCode%) AND " +
           "(:categoryId IS NULL OR l.categoryId = :categoryId) AND " +
           "(:deptId IS NULL OR l.deptId = :deptId) AND " +
           "(:status IS NULL OR l.status = :status)")
    Page<LabRoomDO> findByConditions(
            @Param("roomName") String roomName,
            @Param("roomCode") String roomCode,
            @Param("categoryId") Long categoryId,
            @Param("deptId") Long deptId,
            @Param("status") String status,
            Pageable pageable);

    /**
     * 统计各状态的场地数量
     * 
     * @param status 状态
     * @return 数量
     */
    long countByStatus(String status);

    /**
     * 统计院系下的场地数量
     * 
     * @param deptId 院系ID
     * @return 数量
     */
    long countByDeptId(Long deptId);

}