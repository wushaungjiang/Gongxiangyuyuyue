package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.entity.Reservation;
import org.junit.jupiter.api.DisplayName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 预约Repository测试接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface ReservationRepositoryTest extends JpaRepository<Reservation, Long> {
    
    /**
     * 查询指定时间段内的冲突预约数量
     */
    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.equipment.id = :equipmentId " +
           "AND r.status IN ('待审批', '已通过') " +
           "AND ((r.startTime <= :endTime AND r.endTime >= :startTime) " +
           "OR (r.startTime >= :startTime AND r.endTime <= :endTime) " +
           "OR (r.startTime <= :startTime AND r.endTime >= :endTime))")
    Long countConflictingReservations(@Param("equipmentId") Long equipmentId,
                                     @Param("startTime") LocalDateTime startTime,
                                     @Param("endTime") LocalDateTime endTime);
    
    /**
     * 查询用户的预约列表
     */
    List<Reservation> findByUserIdOrderByCreateTimeDesc(Long userId);
    
    /**
     * 查询指定状态的预约列表
     */
    List<Reservation> findByStatusOrderByCreateTimeDesc(String status);
    
    /**
     * 查询指定设备的预约列表
     */
    List<Reservation> findByEquipmentIdOrderByStartTimeAsc(Long equipmentId);
    
    /**
     * 查询指定实验室的预约列表
     */
    List<Reservation> findByLabRoomIdOrderByStartTimeAsc(Long labRoomId);
    
    /**
     * 查询指定时间范围内的预约
     */
    @Query("SELECT r FROM Reservation r WHERE r.startTime >= :startTime " +
           "AND r.endTime <= :endTime ORDER BY r.startTime ASC")
    List<Reservation> findByTimeRange(@Param("startTime") LocalDateTime startTime,
                                      @Param("endTime") LocalDateTime endTime);
}