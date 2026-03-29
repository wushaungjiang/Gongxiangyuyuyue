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

    @Override
    public StatisticsDTO.SuccessRateStats getReservationSuccessRate(LocalDate startDate, LocalDate endDate) {
        LocalDateTime startTime = startDate.atStartOfDay();
        LocalDateTime endTime = endDate.atTime(LocalTime.MAX);

        // 统计各状态预约数
        long totalReservations = reservationRepository.countByCreateTimeBetween(startTime, endTime);
        long approvedReservations = reservationRepository.countByStatusAndCreateTimeBetween("APPROVED", startTime, endTime);
        long completedReservations = reservationRepository.countByStatusAndCreateTimeBetween("COMPLETED", startTime, endTime);
        long rejectedReservations = reservationRepository.countByStatusAndCreateTimeBetween("REJECTED", startTime, endTime);
        long cancelledReservations = reservationRepository.countByStatusAndCreateTimeBetween("CANCELLED", startTime, endTime);
        long pendingReservations = reservationRepository.countByStatusAndCreateTimeBetween("PENDING", startTime, endTime);

        long successReservations = approvedReservations + completedReservations;
        long failedReservations = rejectedReservations + cancelledReservations;

        // 计算成功率
        double successRate = totalReservations > 0 ? (double) successReservations / totalReservations * 100 : 0;
        double failureRate = totalReservations > 0 ? (double) failedReservations / totalReservations * 100 : 0;

        // 按资源类型统计
        List<StatisticsDTO.ResourceTypeSuccessRate> resourceTypeRates = getResourceTypeSuccessRates(startTime, endTime);

        // 按时间段统计
        List<StatisticsDTO.TimePeriodSuccessRate> timePeriodRates = getTimePeriodSuccessRates(startTime, endTime);

        // 按院系统计
        List<StatisticsDTO.DepartmentSuccessRate> departmentRates = getDepartmentSuccessRates(startTime, endTime);

        return StatisticsDTO.SuccessRateStats.builder()
                .totalReservations(totalReservations)
                .successReservations(successReservations)
                .failedReservations(failedReservations)
                .pendingReservations(pendingReservations)
                .successRate(Math.round(successRate * 100.0) / 100.0)
                .failureRate(Math.round(failureRate * 100.0) / 100.0)
                .resourceTypeRates(resourceTypeRates)
                .timePeriodRates(timePeriodRates)
                .departmentRates(departmentRates)
                .build();
    }

    @Override
    public StatisticsDTO.UsageAnalysis getResourceUsageAnalysis(String resourceType, LocalDate startDate, LocalDate endDate) {
        LocalDateTime startTime = startDate.atStartOfDay();
        LocalDateTime endTime = endDate.atTime(LocalTime.MAX);

        Long totalResources;
        List<Map<String, Object>> usageData;

        // 根据资源类型获取数据
        if ("LAB_ROOM".equals(resourceType)) {
            totalResources = labRoomRepository.count();
            usageData = statisticsRepository.getLabRoomUsageData(startTime, endTime);
        } else if ("EQUIPMENT".equals(resourceType)) {
            totalResources = equipmentRepository.count();
            usageData = statisticsRepository.getEquipmentUsageData(startTime, endTime);
        } else {
            totalResources = consumableRepository.count();
            usageData = statisticsRepository.getConsumableUsageData(startTime, endTime);
        }

        // 计算使用率
        double averageUsageRate = calculateAverageUsageRate(usageData);
        double peakUsageRate = calculatePeakUsageRate(usageData);
        double minUsageRate = calculateMinUsageRate(usageData);

        // 使用率趋势
        List<StatisticsDTO.UsageTrend> usageTrends = calculateUsageTrends(usageData);

        // 同比数据
        StatisticsDTO.YearOverYearComparison yearOverYear = calculateYearOverYear(resourceType, startDate);

        // 环比数据
        StatisticsDTO.MonthOverMonthComparison monthOverMonth = calculateMonthOverMonth(resourceType, startDate);

        // 资源使用率排名
        List<StatisticsDTO.ResourceUsageRanking> resourceRankings = calculateResourceRankings(usageData);

        return StatisticsDTO.UsageAnalysis.builder()
                .resourceType(resourceType)
                .totalResources(totalResources)
                .averageUsageRate(Math.round(averageUsageRate * 100.0) / 100.0)
                .peakUsageRate(Math.round(peakUsageRate * 100.0) / 100.0)
                .minUsageRate(Math.round(minUsageRate * 100.0) / 100.0)
                .usageTrends(usageTrends)
                .yearOverYear(yearOverYear)
                .monthOverMonth(monthOverMonth)
                .resourceRankings(resourceRankings)
                .build();
    }

    @Override
    public StatisticsDTO.EquipmentDamageStats getEquipmentDamageStats(LocalDate startDate, LocalDate endDate) {
        LocalDateTime startTime = startDate.atStartOfDay();
        LocalDateTime endTime = endDate.atTime(LocalTime.MAX);

        // 基础统计
        long totalEquipment = equipmentRepository.count();
        long damagedEquipment = equipmentRepository.countByStatus("DAMAGED");
        long repairingEquipment = equipmentRepository.countByStatus("REPAIRING");
        long scrappedEquipment = equipmentRepository.countByStatus("SCRAPPED");

        double damageRate = totalEquipment > 0 ? (double) damagedEquipment / totalEquipment * 100 : 0;

        // 按设备类型统计损耗
        List<StatisticsDTO.EquipmentTypeDamage> typeDamages = getEquipmentTypeDamages();

        // 损耗趋势
        List<StatisticsDTO.DamageTrend> damageTrends = getDamageTrends(startTime, endTime);

        // 高损耗设备列表
        List<StatisticsDTO.HighDamageEquipment> highDamageEquipments = getHighDamageEquipments();

        return StatisticsDTO.EquipmentDamageStats.builder()
                .totalEquipment(totalEquipment)
                .damagedEquipment(damagedEquipment)
                .damageRate(Math.round(damageRate * 100.0) / 100.0)
                .repairingEquipment(repairingEquipment)
                .scrappedEquipment(scrappedEquipment)
                .typeDamages(typeDamages)
                .damageTrends(damageTrends)
                .highDamageEquipments(highDamageEquipments)
                .build();
    }

    // 辅助方法
    private List<StatisticsDTO.ResourceTypeSuccessRate> getResourceTypeSuccessRates(LocalDateTime startTime, LocalDateTime endTime) {
        List<StatisticsDTO.ResourceTypeSuccessRate> rates = new ArrayList<>();

        // 场地预约成功率
        long labRoomTotal = reservationRepository.countByResourceTypeAndCreateTimeBetween("LAB_ROOM", startTime, endTime);
        long labRoomSuccess = reservationRepository.countByResourceTypeAndStatusInAndCreateTimeBetween(
                "LAB_ROOM", Arrays.asList("APPROVED", "COMPLETED"), startTime, endTime);
        double labRoomRate = labRoomTotal > 0 ? (double) labRoomSuccess / labRoomTotal * 100 : 0;
        rates.add(StatisticsDTO.ResourceTypeSuccessRate.builder()
                .resourceType("实验室场地")
                .total(labRoomTotal)
                .success(labRoomSuccess)
                .successRate(Math.round(labRoomRate * 100.0) / 100.0)
                .build());

        // 设备预约成功率
        long equipmentTotal = reservationRepository.countByResourceTypeAndCreateTimeBetween("EQUIPMENT", startTime, endTime);
        long equipmentSuccess = reservationRepository.countByResourceTypeAndStatusInAndCreateTimeBetween(
                "EQUIPMENT", Arrays.asList("APPROVED", "COMPLETED"), startTime, endTime);
        double equipmentRate = equipmentTotal > 0 ? (double) equipmentSuccess / equipmentTotal * 100 : 0;
        rates.add(StatisticsDTO.ResourceTypeSuccessRate.builder()
                .resourceType("设备")
                .total(equipmentTotal)
                .success(equipmentSuccess)
                .successRate(Math.round(equipmentRate * 100.0) / 100.0)
                .build());

        // 耗材预约成功率
        long consumableTotal = reservationRepository.countByResourceTypeAndCreateTimeBetween("CONSUMABLE", startTime, endTime);
        long consumableSuccess = reservationRepository.countByResourceTypeAndStatusInAndCreateTimeBetween(
                "CONSUMABLE", Arrays.asList("APPROVED", "COMPLETED"), startTime, endTime);
        double consumableRate = consumableTotal > 0 ? (double) consumableSuccess / consumableTotal * 100 : 0;
        rates.add(StatisticsDTO.ResourceTypeSuccessRate.builder()
                .resourceType("耗材")
                .total(consumableTotal)
                .success(consumableSuccess)
                .successRate(Math.round(consumableRate * 100.0) / 100.0)
                .build());

        return rates;
    }

    private List<StatisticsDTO.TimePeriodSuccessRate> getTimePeriodSuccessRates(LocalDateTime startTime, LocalDateTime endTime) {
        List<StatisticsDTO.TimePeriodSuccessRate> rates = new ArrayList<>();

        // 上午 (8:00-12:00)
        LocalDateTime morningStart = startTime.withHour(8).withMinute(0);
        LocalDateTime morningEnd = startTime.withHour(12).withMinute(0);
        long morningTotal = reservationRepository.countByCreateTimeBetween(morningStart, morningEnd);
        long morningSuccess = reservationRepository.countByStatusInAndCreateTimeBetween(
                Arrays.asList("APPROVED", "COMPLETED"), morningStart, morningEnd);
        double morningRate = morningTotal > 0 ? (double) morningSuccess / morningTotal * 100 : 0;
        rates.add(StatisticsDTO.TimePeriodSuccessRate.builder()
                .period("上午(8:00-12:00)")
                .total(morningTotal)
                .success(morningSuccess)
                .successRate(Math.round(morningRate * 100.0) / 100.0)
                .build());

        // 下午 (14:00-18:00)
        LocalDateTime afternoonStart = startTime.withHour(14).withMinute(0);
        LocalDateTime afternoonEnd = startTime.withHour(18).withMinute(0);
        long afternoonTotal = reservationRepository.countByCreateTimeBetween(afternoonStart, afternoonEnd);
        long afternoonSuccess = reservationRepository.countByStatusInAndCreateTimeBetween(
                Arrays.asList("APPROVED", "COMPLETED"), afternoonStart, afternoonEnd);
        double afternoonRate = afternoonTotal > 0 ? (double) afternoonSuccess / afternoonTotal * 100 : 0;
        rates.add(StatisticsDTO.TimePeriodSuccessRate.builder()
                .period("下午(14:00-18:00)")
                .total(afternoonTotal)
                .success(afternoonSuccess)
                .successRate(Math.round(afternoonRate * 100.0) / 100.0)
                .build());

        // 晚上 (19:00-22:00)
        LocalDateTime eveningStart = startTime.withHour(19).withMinute(0);
        LocalDateTime eveningEnd = startTime.withHour(22).withMinute(0);
        long eveningTotal = reservationRepository.countByCreateTimeBetween(eveningStart, eveningEnd);
        long eveningSuccess = reservationRepository.countByStatusInAndCreateTimeBetween(
                Arrays.asList("APPROVED", "COMPLETED"), eveningStart, eveningEnd);
        double eveningRate = eveningTotal > 0 ? (double) eveningSuccess / eveningTotal * 100 : 0;
        rates.add(StatisticsDTO.TimePeriodSuccessRate.builder()
                .period("晚上(19:00-22:00)")
                .total(eveningTotal)
                .success(eveningSuccess)
                .successRate(Math.round(eveningRate * 100.0) / 100.0)
                .build());

        return rates;
    }

    private List<StatisticsDTO.DepartmentSuccessRate> getDepartmentSuccessRates(LocalDateTime startTime, LocalDateTime endTime) {
        // 简化实现，实际应该从数据库查询各院系的预约数据
        List<StatisticsDTO.DepartmentSuccessRate> rates = new ArrayList<>();

        // TODO: 实现按院系统计的逻辑
        // 这里需要关联用户表和院系表进行统计

        return rates;
    }

    private double calculateAverageUsageRate(List<Map<String, Object>> usageData) {
        if (usageData == null || usageData.isEmpty()) {
            return 0.0;
        }
        return usageData.stream()
                .mapToDouble(data -> (Double) data.getOrDefault("usageRate", 0.0))
                .average()
                .orElse(0.0);
    }

    private double calculatePeakUsageRate(List<Map<String, Object>> usageData) {
        if (usageData == null || usageData.isEmpty()) {
            return 0.0;
        }
        return usageData.stream()
                .mapToDouble(data -> (Double) data.getOrDefault("usageRate", 0.0))
                .max()
                .orElse(0.0);
    }

    private double calculateMinUsageRate(List<Map<String, Object>> usageData) {
        if (usageData == null || usageData.isEmpty()) {
            return 0.0;
        }
        return usageData.stream()
                .mapToDouble(data -> (Double) data.getOrDefault("usageRate", 0.0))
                .min()
                .orElse(0.0);
    }

    private List<StatisticsDTO.UsageTrend> calculateUsageTrends(List<Map<String, Object>> usageData) {
        List<StatisticsDTO.UsageTrend> trends = new ArrayList<>();
        if (usageData != null) {
            for (Map<String, Object> data : usageData) {
                trends.add(StatisticsDTO.UsageTrend.builder()
                        .date((String) data.get("date"))
                        .usageRate((Double) data.get("usageRate"))
                        .usageCount((Long) data.get("usageCount"))
                        .totalCount((Long) data.get("totalCount"))
                        .build());
            }
        }
        return trends;
    }

    private StatisticsDTO.YearOverYearComparison calculateYearOverYear(String resourceType, LocalDate currentDate) {
        // 简化实现，实际应该查询去年同期数据
        return StatisticsDTO.YearOverYearComparison.builder()
                .currentPeriodRate(65.5)
                .lastYearRate(58.3)
                .growthRate(12.3)
                .trend("UP")
                .build();
    }

    private StatisticsDTO.MonthOverMonthComparison calculateMonthOverMonth(String resourceType, LocalDate currentDate) {
        // 简化实现，实际应该查询上月数据
        return StatisticsDTO.MonthOverMonthComparison.builder()
                .currentMonthRate(65.5)
                .lastMonthRate(62.1)
                .growthRate(5.5)
                .trend("UP")
                .build();
    }

    private List<StatisticsDTO.ResourceUsageRanking> calculateResourceRankings(List<Map<String, Object>> usageData) {
        List<StatisticsDTO.ResourceUsageRanking> rankings = new ArrayList<>();
        if (usageData != null) {
            int rank = 1;
            for (Map<String, Object> data : usageData) {
                rankings.add(StatisticsDTO.ResourceUsageRanking.builder()
                        .resourceId((Long) data.get("resourceId"))
                        .resourceName((String) data.get("resourceName"))
                        .usageRate((Double) data.get("usageRate"))
                        .usageCount((Long) data.get("usageCount"))
                        .rank(rank++)
                        .build());
            }
        }
        return rankings;
    }

    private List<StatisticsDTO.EquipmentTypeDamage> getEquipmentTypeDamages() {
        // 简化实现，实际应该从数据库查询
        List<StatisticsDTO.EquipmentTypeDamage> damages = new ArrayList<>();
        damages.add(StatisticsDTO.EquipmentTypeDamage.builder()
                .equipmentType("计算机")
                .totalCount(50L)
                .damagedCount(5L)
                .damageRate(10.0)
                .build());
        damages.add(StatisticsDTO.EquipmentTypeDamage.builder()
                .equipmentType("显微镜")
                .totalCount(30L)
                .damagedCount(2L)
                .damageRate(6.67)
                .build());
        return damages;
    }

    private List<StatisticsDTO.DamageTrend> getDamageTrends(LocalDateTime startTime, LocalDateTime endTime) {
        // 简化实现，实际应该从数据库查询
        List<StatisticsDTO.DamageTrend> trends = new ArrayList<>();
        LocalDate current = startTime.toLocalDate();
        while (!current.isAfter(endTime.toLocalDate())) {
            trends.add(StatisticsDTO.DamageTrend.builder()
                    .date(current.toString())
                    .damageCount(2L)
                    .repairCount(1L)
                    .scrapCount(0L)
                    .build());
            current = current.plusDays(1);
        }
        return trends;
    }

    private List<StatisticsDTO.HighDamageEquipment> getHighDamageEquipments() {
        // 简化实现，实际应该从数据库查询损坏次数较多的设备
        List<StatisticsDTO.HighDamageEquipment> equipments = new ArrayList<>();
        equipments.add(StatisticsDTO.HighDamageEquipment.builder()
                .equipmentId(1L)
                .equipmentName("计算机-01")
                .equipmentCode("COMP-001")
                .damageCount(5)
                .status("REPAIRING")
                .damageRate(25.0)
                .build());
        return equipments;
    }
}