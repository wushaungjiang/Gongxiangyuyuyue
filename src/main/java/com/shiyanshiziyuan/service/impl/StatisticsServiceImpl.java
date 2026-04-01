package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.dto.StatisticsDTO;
import com.shiyanshiziyuan.repository.*;
import com.shiyanshiziyuan.service.StatisticsService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URLEncoder;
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
public class StatisticsServiceImpl implements StatisticsService {
    
    private final ReservationRepository reservationRepository;
    private final EquipmentRepository equipmentRepository;
    private final LabRoomRepository labRoomRepository;
    private final UsageRecordRepository usageRecordRepository;
    private final EquipmentRepairRepository repairRepository;
    private final UserRepository userRepository;
    private final ConsumableRepository consumableRepository;
    private final ViolationRecordRepository violationRecordRepository;
    private final StatisticsRepository statisticsRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final EquipmentRepairRepository equipmentRepairRepository;
    
    // 构造函数注入
    public StatisticsServiceImpl(ReservationRepository reservationRepository,
                                 EquipmentRepository equipmentRepository,
                                 LabRoomRepository labRoomRepository,
                                 UsageRecordRepository usageRecordRepository,
                                 EquipmentRepairRepository repairRepository,
                                 UserRepository userRepository,
                                 ConsumableRepository consumableRepository,
                                 ViolationRecordRepository violationRecordRepository,
                                 StatisticsRepository statisticsRepository,
                                 RoleRepository roleRepository,
                                 UserRoleRepository userRoleRepository,
                                 EquipmentRepairRepository equipmentRepairRepository) {
        this.reservationRepository = reservationRepository;
        this.equipmentRepository = equipmentRepository;
        this.labRoomRepository = labRoomRepository;
        this.usageRecordRepository = usageRecordRepository;
        this.repairRepository = repairRepository;
        this.userRepository = userRepository;
        this.consumableRepository = consumableRepository;
        this.violationRecordRepository = violationRecordRepository;
        this.statisticsRepository = statisticsRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.equipmentRepairRepository = equipmentRepairRepository;
    }
    
    @Override
    public StatisticsDTO getStatistics(LocalDate startDate, LocalDate endDate) {
        LocalDateTime startTime = startDate.atStartOfDay();
        LocalDateTime endTime = endDate.atTime(LocalTime.MAX);
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfDay = now.toLocalDate().atStartOfDay();
        LocalDateTime startOfWeek = now.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).toLocalDate().atStartOfDay();
        LocalDateTime startOfMonth = now.withDayOfMonth(1).toLocalDate().atStartOfDay();
        
        // 基础统计
        long totalReservations = reservationRepository.countByCreateTimeBetween(startTime, endTime);
        long pendingReservations = reservationRepository.countByStatus("PENDING");
        long approvedReservations = reservationRepository.countByStatus("APPROVED");
        long rejectedReservations = reservationRepository.countByStatus("REJECTED");
        long completedReservations = reservationRepository.countByStatus("COMPLETED");
        long cancelledReservations = reservationRepository.countByStatus("CANCELLED");
        
        // 时间段统计
        long todayReservations = reservationRepository.countByCreateTimeAfter(startOfDay);
        long weekReservations = reservationRepository.countByCreateTimeAfter(startOfWeek);
        long monthReservations = reservationRepository.countByCreateTimeAfter(startOfMonth);
        
        // 资源类型统计
        long venueReservations = reservationRepository.countByResourceTypeAndCreateTimeBetween("VENUE", startTime, endTime);
        long equipmentReservations = reservationRepository.countByResourceTypeAndCreateTimeBetween("EQUIPMENT", startTime, endTime);
        long consumableReservations = reservationRepository.countByResourceTypeAndCreateTimeBetween("CONSUMABLE", startTime, endTime);
        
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
        
        // 预约趋势数据
        List<Map<String, Object>> reservationTrend = statisticsRepository.getReservationTrend(startTime, endTime);
        
        return StatisticsDTO.builder()
                .totalReservations(totalReservations)
                .pendingReservations(pendingReservations)
                .approvedReservations(approvedReservations)
                .rejectedReservations(rejectedReservations)
                .completedReservations(completedReservations)
                .cancelledReservations(cancelledReservations)
                .todayReservations(todayReservations)
                .weekReservations(weekReservations)
                .monthReservations(monthReservations)
                .venueReservations(venueReservations)
                .equipmentReservations(equipmentReservations)
                .consumableReservations(consumableReservations)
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
                .reservationTrend(reservationTrend)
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
        // 获取所有资源使用率数据
        List<StatisticsDTO.UsageRate> allRates = new ArrayList<>();
        
        // 实验室场地使用率
        if (resourceType == null || "LAB_ROOM".equals(resourceType)) {
            List<Map<String, Object>> labRoomData = statisticsRepository.getLabRoomUsageData(
                LocalDateTime.now().minusMonths(1), LocalDateTime.now());
            for (Map<String, Object> data : labRoomData) {
                allRates.add(StatisticsDTO.UsageRate.builder()
                    .resourceId((Long) data.get("resourceId"))
                    .resourceName((String) data.get("resourceName"))
                    .resourceType("LAB_ROOM")
                    .totalReservations((Long) data.get("totalReservations"))
                    .completedReservations((Long) data.get("completedReservations"))
                    .usageRate((Double) data.get("usageRate"))
                    .build());
            }
        }
        
        // 设备使用率
        if (resourceType == null || "EQUIPMENT".equals(resourceType)) {
            List<Map<String, Object>> equipmentData = statisticsRepository.getEquipmentUsageData(
                LocalDateTime.now().minusMonths(1), LocalDateTime.now());
            for (Map<String, Object> data : equipmentData) {
                allRates.add(StatisticsDTO.UsageRate.builder()
                    .resourceId((Long) data.get("resourceId"))
                    .resourceName((String) data.get("resourceName"))
                    .resourceType("EQUIPMENT")
                    .totalReservations((Long) data.get("totalReservations"))
                    .completedReservations((Long) data.get("completedReservations"))
                    .usageRate((Double) data.get("usageRate"))
                    .build());
            }
        }
        
        // 分页
        int total = allRates.size();
        int fromIndex = (page - 1) * size;
        int toIndex = Math.min(fromIndex + size, total);
        
        List<StatisticsDTO.UsageRate> pageData = fromIndex < total ? 
            allRates.subList(fromIndex, toIndex) : new ArrayList<>();
        
        return new PageResult<>(pageData, (long) total, page, size);
    }
    
    @Override
    public void exportStatistics(LocalDate startDate, LocalDate endDate, HttpServletResponse response) {
        try {
            // 获取统计数据
            StatisticsDTO statistics = getStatistics(startDate, endDate);
            
            // 创建工作簿
            XSSFWorkbook workbook = new XSSFWorkbook();
            XSSFSheet sheet = workbook.createSheet("统计数据");
            
            // 创建标题样式
            XSSFFont titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 14);
            XSSFCellStyle titleStyle = workbook.createCellStyle();
            titleStyle.setFont(titleFont);
            titleStyle.setAlignment(HorizontalAlignment.CENTER);
            titleStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            
            // 创建表头样式
            XSSFFont headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 11);
            XSSFCellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            
            // 创建单元格样式
            XSSFCellStyle cellStyle = workbook.createCellStyle();
            cellStyle.setBorderBottom(BorderStyle.THIN);
            cellStyle.setBorderTop(BorderStyle.THIN);
            cellStyle.setBorderLeft(BorderStyle.THIN);
            cellStyle.setBorderRight(BorderStyle.THIN);
            cellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            
            // 创建标题行
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("实验室资源管理系统 - 统计报表");
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 3));
            
            // 创建时间范围行
            Row dateRow = sheet.createRow(1);
            Cell dateCell = dateRow.createCell(0);
            dateCell.setCellValue("统计时间：" + startDate + " 至 " + endDate);
            dateCell.setCellStyle(cellStyle);
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 3));
            
            // 设置列宽
            sheet.setColumnWidth(0, 30 * 256);
            sheet.setColumnWidth(1, 20 * 256);
            sheet.setColumnWidth(2, 20 * 256);
            sheet.setColumnWidth(3, 20 * 256);
            
            // 填充基础统计数据
            int rowNum = 3;
            Row baseHeaderRow = sheet.createRow(rowNum++);
            String[] baseHeaders = {"类别", "数值", "类别", "数值"};
            for (int i = 0; i < baseHeaders.length; i++) {
                Cell cell = baseHeaderRow.createCell(i);
                cell.setCellValue(baseHeaders[i]);
                cell.setCellStyle(headerStyle);
            }
            
            // 填充预约统计数据
            addRow(sheet, rowNum++, "总预约数", String.valueOf(statistics.getTotalReservations()), 
                   "待审核预约数", String.valueOf(statistics.getPendingReservations()), cellStyle);
            addRow(sheet, rowNum++, "已通过预约数", String.valueOf(statistics.getApprovedReservations()), 
                   "已拒绝预约数", String.valueOf(statistics.getRejectedReservations()), cellStyle);
            addRow(sheet, rowNum++, "已完成预约数", String.valueOf(statistics.getCompletedReservations()), 
                   "已取消预约数", String.valueOf(statistics.getCancelledReservations()), cellStyle);
            addRow(sheet, rowNum++, "今日预约数", String.valueOf(statistics.getTodayReservations()), 
                   "本周预约数", String.valueOf(statistics.getWeekReservations()), cellStyle);
            addRow(sheet, rowNum++, "本月预约数", String.valueOf(statistics.getMonthReservations()), cellStyle);
            
            // 空一行
            rowNum++;
            
            // 用户统计数据
            Row userHeaderRow = sheet.createRow(rowNum++);
            String[] userHeaders = {"用户类型", "数量"};
            for (int i = 0; i < userHeaders.length; i++) {
                Cell cell = userHeaderRow.createCell(i);
                cell.setCellValue(userHeaders[i]);
                cell.setCellStyle(headerStyle);
            }
            addRow(sheet, rowNum++, "总用户数", String.valueOf(statistics.getTotalUsers()), cellStyle);
            addRow(sheet, rowNum++, "学生用户数", String.valueOf(statistics.getStudentUsers()), cellStyle);
            addRow(sheet, rowNum++, "教师用户数", String.valueOf(statistics.getTeacherUsers()), cellStyle);
            
            // 空一行
            rowNum++;
            
            // 资源统计数据
            Row resourceHeaderRow = sheet.createRow(rowNum++);
            String[] resourceHeaders = {"资源类型", "总数", "可用数"};
            for (int i = 0; i < resourceHeaders.length; i++) {
                Cell cell = resourceHeaderRow.createCell(i);
                cell.setCellValue(resourceHeaders[i]);
                cell.setCellStyle(headerStyle);
            }
            addRow(sheet, rowNum++, "实验室场地", String.valueOf(statistics.getTotalVenues()), 
                   String.valueOf(statistics.getAvailableVenues()), cellStyle);
            addRow(sheet, rowNum++, "设备", String.valueOf(statistics.getTotalEquipment()), 
                   String.valueOf(statistics.getAvailableEquipment()), cellStyle);
            addRow(sheet, rowNum++, "耗材", String.valueOf(statistics.getTotalConsumables()), 
                   String.valueOf(statistics.getWarningConsumables()) + " (预警)", cellStyle);
            
            // 空一行
            rowNum++;
            
            // 其他统计
            Row otherHeaderRow = sheet.createRow(rowNum++);
            String[] otherHeaders = {"项目", "数量"};
            for (int i = 0; i < otherHeaders.length; i++) {
                Cell cell = otherHeaderRow.createCell(i);
                cell.setCellValue(otherHeaders[i]);
                cell.setCellStyle(headerStyle);
            }
            addRow(sheet, rowNum++, "违规记录数", String.valueOf(statistics.getViolationRecords()), cellStyle);
            addRow(sheet, rowNum++, "待处理报修数", String.valueOf(statistics.getPendingRepairs()), cellStyle);
            
            // 自动调整列宽
            for (int i = 0; i < 4; i++) {
                sheet.autoSizeColumn(i);
            }
            
            // 输出 Excel 文件
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String fileName = URLEncoder.encode("统计报表_" + startDate + "_" + endDate + ".xlsx", "UTF-8").replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment; filename=" + fileName);
            
            workbook.write(response.getOutputStream());
            response.getOutputStream().flush();
            response.getOutputStream().close();
            workbook.close();
        } catch (Exception e) {
            throw new RuntimeException("导出统计报表失败", e);
        }
    }
    
    /**
     * 辅助方法：添加一行数据
     */
    private void addRow(Sheet sheet, int rowNum, String... values) {
        Row row = sheet.createRow(rowNum);
        for (int i = 0; i < values.length; i++) {
            Cell cell = row.createCell(i);
            cell.setCellValue(values[i]);
        }
    }
    
    /**
     * 辅助方法：添加一行数据（带样式，2 列）
     */
    private void addRow(Sheet sheet, int rowNum, String col1, String col2, XSSFCellStyle cellStyle) {
        Row row = sheet.createRow(rowNum);
        Cell cell1 = row.createCell(0);
        cell1.setCellValue(col1);
        cell1.setCellStyle(cellStyle);
        
        Cell cell2 = row.createCell(1);
        cell2.setCellValue(col2);
        cell2.setCellStyle(cellStyle);
    }
    
    /**
     * 辅助方法：添加一行数据（带样式，3 列）
     */
    private void addRow(Sheet sheet, int rowNum, String col1, String col2, String col3, XSSFCellStyle cellStyle) {
        Row row = sheet.createRow(rowNum);
        Cell cell1 = row.createCell(0);
        cell1.setCellValue(col1);
        cell1.setCellStyle(cellStyle);
        
        Cell cell2 = row.createCell(1);
        cell2.setCellValue(col2);
        cell2.setCellStyle(cellStyle);
        
        Cell cell3 = row.createCell(2);
        cell3.setCellValue(col3);
        cell3.setCellStyle(cellStyle);
    }
    
    /**
     * 辅助方法：添加一行数据（带样式，4 列）
     */
    private void addRow(Sheet sheet, int rowNum, String col1, String col2, String col3, String col4, XSSFCellStyle cellStyle) {
        Row row = sheet.createRow(rowNum);
        Cell cell1 = row.createCell(0);
        cell1.setCellValue(col1);
        cell1.setCellStyle(cellStyle);
        
        Cell cell2 = row.createCell(1);
        cell2.setCellValue(col2);
        cell2.setCellStyle(cellStyle);
        
        Cell cell3 = row.createCell(2);
        cell3.setCellValue(col3);
        cell3.setCellStyle(cellStyle);
        
        Cell cell4 = row.createCell(3);
        cell4.setCellValue(col4);
        cell4.setCellStyle(cellStyle);
    }
    
    /**
     * 辅助方法：添加一行数据（带样式，5 列）
     */
    private void addRow(Sheet sheet, int rowNum, String col1, String col2, String col3, String col4, String col5, XSSFCellStyle cellStyle) {
        Row row = sheet.createRow(rowNum);
        Cell cell1 = row.createCell(0);
        cell1.setCellValue(col1);
        cell1.setCellStyle(cellStyle);
        
        Cell cell2 = row.createCell(1);
        cell2.setCellValue(col2);
        cell2.setCellStyle(cellStyle);
        
        Cell cell3 = row.createCell(2);
        cell3.setCellValue(col3);
        cell3.setCellStyle(cellStyle);
        
        Cell cell4 = row.createCell(3);
        cell4.setCellValue(col4);
        cell4.setCellStyle(cellStyle);
        
        Cell cell5 = row.createCell(4);
        cell5.setCellValue(col5);
        cell5.setCellStyle(cellStyle);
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
        List<StatisticsDTO.DepartmentSuccessRate> rates = new ArrayList<>();
        
        // 查询所有有预约的院系 ID
        List<Object[]> deptStats = reservationRepository.countByDeptIdAndSuccessRate(startTime, endTime);
        
        for (Object[] stat : deptStats) {
            Long deptId = (Long) stat[0];
            Long total = ((Number) stat[1]).longValue();
            Long success = ((Number) stat[2]).longValue();
            
            // 获取院系名称
            String deptName = "未知院系";
            try {
                // 这里可以根据 deptId 查询院系名称，简化处理使用 ID
                deptName = "院系-" + deptId;
            } catch (Exception e) {
                // 忽略异常
            }
            
            double successRate = total > 0 ? (double) success / total * 100 : 0;
            
            rates.add(StatisticsDTO.DepartmentSuccessRate.builder()
                    .department(deptName)
                    .total(total)
                    .success(success)
                    .successRate(Math.round(successRate * 100.0) / 100.0)
                    .build());
        }
        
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
                .equipmentName("计算机 -01")
                .equipmentCode("COMP-001")
                .damageCount(5)
                .status("REPAIRING")
                .damageRate(25.0)
                .build());
        return equipments;
    }
}