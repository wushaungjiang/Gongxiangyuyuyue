package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.interceptor.entity.ViolationRecordDO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 违规记录Repository
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface ViolationRecordRepository extends JpaRepository<ViolationRecordDO, Long> {

    /**
     * 根据用户ID查询违规记录（排除已删除）
     */
    @Query("SELECT v FROM ViolationRecordDO v WHERE v.userId = :userId AND (v.delFlag IS NULL OR v.delFlag = '0') ORDER BY v.createTime DESC")
    Page<ViolationRecordDO> findByUserId(@Param("userId") Long userId, Pageable pageable);

    /**
     * 根据用户ID和状态查询
     */
    Page<ViolationRecordDO> findByUserIdAndStatus(Long userId, String status, Pageable pageable);

    /**
     * 根据状态查询
     */
    Page<ViolationRecordDO> findByStatus(String status, Pageable pageable);

    /**
     * 根据违规类型查询
     */
    Page<ViolationRecordDO> findByViolationType(String violationType, Pageable pageable);

    /**
     * 多条件查询
     */
    @Query("SELECT v FROM ViolationRecordDO v WHERE " +
            "(:userId IS NULL OR v.userId = :userId) AND " +
            "(:userName IS NULL OR v.userName LIKE CONCAT('%', :userName, '%')) AND " +
            "(:resourceType IS NULL OR v.resourceType = :resourceType) AND " +
            "(:violationType IS NULL OR v.violationType = :violationType) AND " +
            "(:status IS NULL OR v.status = :status) AND " +
            "(:startTime IS NULL OR v.createTime >= :startTime) AND " +
            "(:endTime IS NULL OR v.createTime <= :endTime) AND " +
            "(v.delFlag IS NULL OR v.delFlag = '0')")
    Page<ViolationRecordDO> search(
            @Param("userId") Long userId,
            @Param("userName") String userName,
            @Param("resourceType") String resourceType,
            @Param("violationType") String violationType,
            @Param("status") String status,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            Pageable pageable
    );

    /**
     * 统计用户违规次数
     */
    Long countByUserIdAndStatus(Long userId, String status);

    /**
     * 统计用户违规总数
     */
    Long countByUserId(Long userId);

    /**
     * 查询指定时间范围内的违规记录
     */
    List<ViolationRecordDO> findByCreateTimeBetween(LocalDateTime start, LocalDateTime end);
}