package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.interceptor.entity.StatisticsDO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 数据统计Repository
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface StatisticsRepository extends JpaRepository<StatisticsDO, Long> {

    /**
     * 根据日期和类型查询统计
     */
    List<StatisticsDO> findByStatDateAndStatType(LocalDate statDate, String statType);

    /**
     * 根据日期范围查询统计
     */
    @Query("SELECT s FROM StatisticsDO s WHERE s.statDate BETWEEN :startDate AND :endDate ORDER BY s.statDate DESC")
    List<StatisticsDO> findByStatDateBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    /**
     * 根据日期、类型和资源ID查询
     */
    Optional<StatisticsDO> findByStatDateAndStatTypeAndResourceId(LocalDate statDate, String statType, Long resourceId);

    /**
     * 查询某类型的所有统计数据
     */
    List<StatisticsDO> findByStatTypeOrderByStatDateDesc(String statType);

    /**
     * 查询某资源的历史统计
     */
    List<StatisticsDO> findByStatTypeAndResourceIdOrderByStatDateDesc(String statType, Long resourceId);

    /**
     * 获取预约趋势数据
     */
    @Query("SELECT NEW MAP(DATE(r.createTime) as date, COUNT(r) as count) FROM ReservationDO r WHERE r.createTime BETWEEN :startTime AND :endTime GROUP BY DATE(r.createTime) ORDER BY DATE(r.createTime)")
    List<Map<String, Object>> getReservationTrend(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    /**
     * 获取场地使用数据
     */
    @Query("SELECT NEW MAP(DATE(r.createTime) as date, COUNT(r) as count) FROM ReservationDO r WHERE r.createTime BETWEEN :startTime AND :endTime AND r.resourceType = 'LAB_ROOM' GROUP BY DATE(r.createTime) ORDER BY DATE(r.createTime)")
    List<Map<String, Object>> getLabRoomUsageData(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    /**
     * 获取设备使用数据
     */
    @Query("SELECT NEW MAP(DATE(r.createTime) as date, COUNT(r) as count) FROM ReservationDO r WHERE r.createTime BETWEEN :startTime AND :endTime AND r.resourceType = 'EQUIPMENT' GROUP BY DATE(r.createTime) ORDER BY DATE(r.createTime)")
    List<Map<String, Object>> getEquipmentUsageData(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    /**
     * 获取耗材使用数据
     */
    @Query("SELECT NEW MAP(DATE(r.createTime) as date, COUNT(r) as count) FROM ReservationDO r WHERE r.createTime BETWEEN :startTime AND :endTime AND r.resourceType = 'CONSUMABLE' GROUP BY DATE(r.createTime) ORDER BY DATE(r.createTime)")
    List<Map<String, Object>> getConsumableUsageData(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
}