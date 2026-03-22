package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.dto.StatisticsDTO;
import com.shiyanshiziyuan.repository.*;
import com.shiyanshiziyuan.service.StatisticsService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

/**
 * 统计服务实现
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {
    
    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final LabRoomRepository labRoomRepository;
    private final EquipmentRepository equipmentRepository;
    private final ConsumableRepository consumableRepository;
    private final ViolationRecordRepository violationRecordRepository;
    private final EquipmentRepairRepository equipmentRepairRepository;
    private final StatisticsRepository statisticsRepository;
    private final RoleRepository roleRepository;
    
    @Override
    public StatisticsDTO getStatistics(LocalDate startDate, LocalDate endDate) {
        LocalDateTime startTime = startDate.atStartOfDay();
        LocalDateTime endTime = endDate.atTime(LocalTime.MAX);
        
        // 基础统计
        long totalReservations = reservationRepository.countByCreateTimeBetween(startTime, endTime);
        long pendingReservations = reservationRepository.countByStatus("PENDING");
        long approvedReservations = reservationRepository.countByStatus("APPROVED");
        long rejectedReservations = reservationRepository.countByStatus("REJECTED");
        long completedReservations = reservationRepository.countByStatus("COMPLETED");
        long cancelledReservations = reservationRepository.countByStatus("CANCELLED");
        
        // 用户统计
        long totalUsers = userRepository.count();
        long studentUsers = countUsersByRole("STUDENT");
        long teacherUsers = countUsersByRole("TEACHER");
        
        // 资源统计
        long totalVenues = labRoomRepository.count();
        long availableVenues = labRoomRepository.countByStatus("AVAILABLE");
        long totalEquipment = equipmentRepository.count();
        long availableEquipment = equipmentRepository.countByStatus("AVAILABLE");
        long totalConsumables = consumableRepository.count();
        long warningConsumables = consumableRepository.countByStockQuantityLessThan(10);
        
        // 违规和报修统计
        long violationRecords = violationRecordRepository.count();
        long pendingRepairs = equipmentRepairRepository.countByStatus("PENDING");
        
        return StatisticsDTO.builder()
                .totalReservations(totalReservations)
                .pendingReservations(pendingReservations)
                .approvedReservations(approvedReservations)
                .rejectedReservations(rejectedReservations)
                .completedReservations(completedReservations)
                .cancelledReservations(cancelledReservations)
                .totalUsers(totalUsers)
                .studentUsers(studentUsers)
                .teacherUsers(teacherUsers)
                .totalVenues(totalVenues)
                .availableVenues(availableVenues)
                .totalEquipment(totalEquipment)
                .availableEquipment(availableEquipment)
                .totalConsumables(totalConsumables)
                .warningConsumables(warningConsumables)
                .violationRecords(violationRecords)
                .pendingRepairs(pendingRepairs)
                .build();
    }
    
    @Override
    public StatisticsDTO.Overview getOverview() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfDay = now.toLocalDate().atStartOfDay();
        LocalDateTime startOfWeek = now.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).toLocalDate().atStartOfDay();
        LocalDateTime startOfMonth = now.withDayOfMonth(1).toLocalDate().atStartOfDay();
        
        // 基础统计
        long totalReservations = reservationRepository.count();
        long pendingReservations = reservationRepository.countByStatus("PENDING");
        long approvedReservations = reservationRepository.countByStatus("APPROVED");
        long rejectedReservations = reservationRepository.countByStatus("REJECTED");
        long completedReservations = reservationRepository.countByStatus("COMPLETED");
        long cancelledReservations = reservationRepository.countByStatus("CANCELLED");
        
        // 时间段统计
        long todayReservations = reservationRepository.countByCreateTimeAfter(startOfDay);
        long weekReservations = reservationRepository.countByCreateTimeAfter(startOfWeek);
        long monthReservations = reservationRepository.countByCreateTimeAfter(startOfMonth);
        
        // 用户统计
        long totalUsers = userRepository.count();
        long studentUsers = countUsersByRole("STUDENT");
        long teacherUsers = countUsersByRole("TEACHER");
        
        // 资源统计
        long totalVenues = labRoomRepository.count();
        long availableVenues = labRoomRepository.countByStatus("AVAILABLE");
        long totalEquipment = equipmentRepository.count();
        long availableEquipment = equipmentRepository.countByStatus("AVAILABLE");
        long totalConsumables = consumableRepository.count();
        long warningConsumables = consumableRepository.countByStockQuantityLessThan(10);
        
        // 违规和报修统计
        long violationRecords = violationRecordRepository.count();
        long pendingRepairs = equipmentRepairRepository.countByStatus("PENDING");
        
        StatisticsDTO.Overview overview = new StatisticsDTO.Overview();
        overview.setTotalReservations(totalReservations);
        overview.setPendingReservations(pendingReservations);
        overview.setApprovedReservations(approvedReservations);
        overview.setRejectedReservations(rejectedReservations);
        overview.setCompletedReservations(completedReservations);
        overview.setCancelledReservations(cancelledReservations);
        overview.setTotalUsers(totalUsers);
        overview.setStudentUsers(studentUsers);
        overview.setTeacherUsers(teacherUsers);
        overview.setTotalVenues(totalVenues);
        overview.setAvailableVenues(availableVenues);
        overview.setTotalEquipment(totalEquipment);
        overview.setAvailableEquipment(availableEquipment);
        overview.setTotalConsumables(totalConsumables);
        overview.setWarningConsumables(warningConsumables);
        overview.setViolationRecords(violationRecords);
        overview.setPendingRepairs(pendingRepairs);
        overview.setTodayReservations(todayReservations);
        overview.setWeekReservations(weekReservations);
        overview.setMonthReservations(monthReservations);
        return overview;
    }
    
    @Override
    public StatisticsDTO.Trend getReservationTrend(LocalDate startDate, LocalDate endDate) {
        LocalDateTime startTime = startDate.atStartOfDay();
        LocalDateTime endTime = endDate.atTime(LocalTime.MAX);
        
        List<Map<String, Object>> trendData = statisticsRepository.getReservationTrend(startTime, endTime);
        
        StatisticsDTO.Trend trend = new StatisticsDTO.Trend();
        trend.setData(trendData);
        return trend;
    }
    
    @Override
    public PageResult<StatisticsDTO.UsageRate> getResourceUsageRate(String resourceType, Integer page, Integer size) {
        // 简化实现，返回空分页结果
        return new PageResult<>(new ArrayList<>(), 0L, page, size);
    }
    
    @Override
    public void exportStatistics(LocalDate startDate, LocalDate endDate, HttpServletResponse response) {
        // 导出统计报表实现
        try {
            StatisticsDTO statistics = getStatistics(startDate, endDate);
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=statistics.xlsx");
            // 实际导出逻辑需要使用 Apache POI 等库
            log.info("导出统计数据: {} - {}", startDate, endDate);
        } catch (Exception e) {
            log.error("导出统计数据失败", e);
        }
    }
    
    private long countUsersByRole(String roleName) {
        try {
            return roleRepository.findByRoleName(roleName)
                    .map(role -> userRoleRepository.countByRoleId(role.getId()))
                    .orElse(0L);
        } catch (Exception e) {
            log.error("统计用户角色数量失败: {}", roleName, e);
            return 0;
        }
    }
}