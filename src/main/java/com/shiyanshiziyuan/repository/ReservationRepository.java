package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.interceptor.entity.ReservationDO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 预约数据访问层
 */
@Repository
public interface ReservationRepository extends JpaRepository<ReservationDO, Long> {

    /**
     * 根据用户ID查询预约列表
     */
    List<ReservationDO> findAllByUserId(Long userId);
    
    /**
     * 根据用户ID查询预约（分页）
     */
    Page<ReservationDO> findByUserId(Long userId, Pageable pageable);

    /**
     * 根据用户ID和状态查询预约（分页）
     */
    Page<ReservationDO> findByUserIdAndStatus(Long userId, String status, Pageable pageable);

    /**
     * 根据资源ID查询预约
     */
    List<ReservationDO> findByResourceId(Long resourceId);

    /**
     * 根据状态查询预约（分页）
     */
    Page<ReservationDO> findByStatus(String status, Pageable pageable);

    /**
     * 根据状态查询预约列表
     */
    List<ReservationDO> findAllByStatus(String status);

    /**
     * 根据状态统计数量
     */
    long countByStatus(String status);

    /**
     * 根据创建时间之后统计数量
     */
    long countByCreateTimeAfter(LocalDateTime createTime);

    long countByResourceTypeAndCreateTimeBetween(String resourceType, LocalDateTime startTime, LocalDateTime endTime);

    long countByResourceTypeAndStatusInAndCreateTimeBetween(String resourceType, List<String> statuses, LocalDateTime startTime, LocalDateTime endTime);

    long countByStatusInAndCreateTimeBetween(List<String> statuses, LocalDateTime startTime, LocalDateTime endTime);

    @Query("SELECT r.resourceType, COUNT(r) as total, " +
           "SUM(CASE WHEN r.status IN ('APPROVED', 'COMPLETED') THEN 1 ELSE 0 END) as success " +
           "FROM ReservationDO r " +
           "WHERE r.createTime BETWEEN :startTime AND :endTime " +
           "GROUP BY r.resourceType")
    List<Object[]> countByResourceTypeAndSuccessRate(@Param("startTime") LocalDateTime startTime, 
                                                       @Param("endTime") LocalDateTime endTime);

    /**
     * 根据用户ID和状态查询预约
     */
    List<ReservationDO> findByUserIdAndStatus(Long userId, String status);

    /**
     * 查询指定时间范围内的预约
     */
    @Query("SELECT r FROM ReservationDO r WHERE r.startTime >= :startTime AND r.endTime <= :endTime")
    List<ReservationDO> findByTimeRange(@Param("startTime") LocalDateTime startTime, 
                                        @Param("endTime") LocalDateTime endTime);

    /**
     * 统计各状态的预约数量
     */
    @Query("SELECT r.status, COUNT(r) FROM ReservationDO r GROUP BY r.status")
    List<Object[]> countGroupByStatus();

    /**
     * 统计各资源类型的预约数量
     */
    @Query("SELECT r.resourceType, COUNT(r) FROM ReservationDO r GROUP BY r.resourceType")
    List<Object[]> countByResourceType();

    /**
     * 统计指定时间范围内各状态的预约数量
     */
    @Query("SELECT r.status, COUNT(r) FROM ReservationDO r WHERE r.createTime >= :startTime AND r.createTime <= :endTime GROUP BY r.status")
    List<Object[]> countByStatusAndTimeRange(@Param("startTime") LocalDateTime startTime, 
                                              @Param("endTime") LocalDateTime endTime);

    /**
     * 查询即将到期的预约（用于超时提醒）
     */
    @Query("SELECT r FROM ReservationDO r WHERE r.status = 'approved' AND r.endTime BETWEEN :now AND :endTime")
    List<ReservationDO> findUpcomingReservations(@Param("now") LocalDateTime now, 
                                                  @Param("endTime") LocalDateTime endTime);

    /**
     * 查询已超时的预约
     */
    @Query("SELECT r FROM ReservationDO r WHERE r.status = 'approved' AND r.endTime < :now")
    List<ReservationDO> findOverdueReservations(@Param("now") LocalDateTime now);

    /**
     * 根据状态和开始时间范围查询预约
     */
    @Query("SELECT r FROM ReservationDO r WHERE r.status = :status AND r.startTime >= :startTime AND r.startTime <= :endTime")
    List<ReservationDO> findByStatusAndStartTimeBetween(@Param("status") String status,
                                                         @Param("startTime") LocalDateTime startTime,
                                                         @Param("endTime") LocalDateTime endTime);


    
    /**
     * 根据创建时间范围统计数量
     */
    long countByCreateTimeBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 根据状态和创建时间范围统计数量
     */
    long countByStatusAndCreateTimeBetween(String status, LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 根据开始时间范围统计数量
     */
    @Query("SELECT COUNT(r) FROM ReservationDO r WHERE r.startTime >= :startTime AND r.startTime <= :endTime")
    long countByTimeRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    /**
     * 根据院系 ID 和开始时间范围统计数量
     */
    @Query("SELECT COUNT(r) FROM ReservationDO r WHERE r.deptId = :deptId AND r.startTime >= :startTime AND r.startTime <= :endTime")
    long countByDeptIdAndTimeRange(@Param("deptId") Long deptId, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 按院系统计预约数量和成功数量
     */
    @Query("SELECT r.deptId, COUNT(r) as total, " +
           "SUM(CASE WHEN r.status IN ('APPROVED', 'COMPLETED') THEN 1 ELSE 0 END) as success " +
           "FROM ReservationDO r " +
           "WHERE r.createTime BETWEEN :startTime AND :endTime " +
           "GROUP BY r.deptId")
    List<Object[]> countByDeptIdAndSuccessRate(@Param("startTime") LocalDateTime startTime, 
                                               @Param("endTime") LocalDateTime endTime);

    /**
     * 根据用户ID和资源类型查询预约（分页）
     */
    Page<ReservationDO> findByUserIdAndResourceType(Long userId, String resourceType, Pageable pageable);

    /**
     * 根据用户ID、资源类型和状态查询预约（分页）
     */
    Page<ReservationDO> findByUserIdAndResourceTypeAndStatus(Long userId, String resourceType, String status, Pageable pageable);

    /**
     * 根据条件查询预约
     */
    @Query("SELECT r FROM ReservationDO r WHERE " +
           "(:userId IS NULL OR r.userId = :userId) AND " +
           "(:userName IS NULL OR r.userName LIKE %:userName%) AND " +
           "(:resourceType IS NULL OR r.resourceType = :resourceType) AND " +
           "(:resourceId IS NULL OR r.resourceId = :resourceId) AND " +
           "(:resourceName IS NULL OR r.resourceName LIKE %:resourceName%) AND " +
           "(:deptId IS NULL OR r.deptId = :deptId) AND " +
           "(:status IS NULL OR r.status = :status) AND " +
           "(:startTime IS NULL OR r.startTime >= :startTime) AND " +
           "(:endTime IS NULL OR r.endTime <= :endTime)")
    Page<ReservationDO> findByConditions(@Param("userId") Long userId,
                                          @Param("userName") String userName,
                                          @Param("resourceType") String resourceType,
                                          @Param("resourceId") Long resourceId,
                                          @Param("resourceName") String resourceName,
                                          @Param("deptId") Long deptId,
                                          @Param("status") String status,
                                          @Param("startTime") LocalDateTime startTime,
                                          @Param("endTime") LocalDateTime endTime,
                                          Pageable pageable);



    /**
     * 查询冲突的预约
     */
    @Query("SELECT r FROM ReservationDO r WHERE " +
           "r.resourceId = :resourceId AND " +
           "r.resourceType = :resourceType AND " +
           "r.status IN :statusList AND " +
           "((r.startTime >= :startTime AND r.startTime < :endTime) OR " +
           " (r.endTime > :startTime AND r.endTime <= :endTime) OR " +
           " (r.startTime <= :startTime AND r.endTime >= :endTime))")
    List<ReservationDO> findConflictingReservations(@Param("resourceId") Long resourceId,
                                                     @Param("resourceType") String resourceType,
                                                     @Param("startTime") LocalDateTime startTime,
                                                     @Param("endTime") LocalDateTime endTime,
                                                     @Param("statusList") List<String> statusList);
}