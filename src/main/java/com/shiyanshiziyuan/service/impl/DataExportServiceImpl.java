package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.dto.ExportRecordDTO;
import com.shiyanshiziyuan.dto.ExportRequestDTO;
import com.shiyanshiziyuan.interceptor.entity.*;
import com.shiyanshiziyuan.repository.*;
import com.shiyanshiziyuan.service.DataExportService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 数据导出服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DataExportServiceImpl implements DataExportService {

    private final ReservationRepository reservationRepository;
    private final UsageRecordRepository usageRecordRepository;
    private final ViolationRecordRepository violationRecordRepository;
    private final UserRepository userRepository;
    private final EquipmentRepairRepository equipmentRepairRepository;
    private final ConsumableReservationRepository consumableReservationRepository;
    private final LabRoomRepository labRoomRepository;
    private final EquipmentRepository equipmentRepository;
    private final ConsumableRepository consumableRepository;

    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public void exportReservations(ExportRequestDTO request, HttpServletResponse response) throws IOException {
        log.info("导出预约记录，条件: {}", request);
        
        // 创建工作簿
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("预约记录");

        // 创建标题样式
        CellStyle headerStyle = createHeaderStyle(workbook);
        CellStyle dateStyle = createDateStyle(workbook);

        // 创建表头
        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "资源名称", "资源类型", "预约人", "预约人角色", "开始时间", "结束时间", "状态", "创建时间"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // 查询预约数据
        List<ReservationDO> reservations = reservationRepository.findAll();
        
        // 填充数据
        int rowNum = 1;
        for (ReservationDO reservation : reservations) {
            Row row = sheet.createRow(rowNum++);
            
            row.createCell(0).setCellValue(reservation.getId());
            
            // 获取资源名称
            String resourceName = getResourceName(reservation.getResourceType(), reservation.getResourceId());
            row.createCell(1).setCellValue(resourceName);
            
            // 资源类型
            String resourceTypeText = getResourceTypeText(reservation.getResourceType());
            row.createCell(2).setCellValue(resourceTypeText);
            
            // 预约人
            String userName = getUserName(reservation.getUserId());
            row.createCell(3).setCellValue(userName);
            
            // 预约人角色
            String userRole = getUserRole(reservation.getUserId());
            row.createCell(4).setCellValue(userRole);
            
            // 开始时间
            Cell startTimeCell = row.createCell(5);
            startTimeCell.setCellValue(reservation.getStartTime() != null ? reservation.getStartTime().format(dateFormatter) : "");
            startTimeCell.setCellStyle(dateStyle);
            
            // 结束时间
            Cell endTimeCell = row.createCell(6);
            endTimeCell.setCellValue(reservation.getEndTime() != null ? reservation.getEndTime().format(dateFormatter) : "");
            endTimeCell.setCellStyle(dateStyle);
            
            // 状态
            String statusText = getStatusText(reservation.getStatus());
            row.createCell(7).setCellValue(statusText);
            
            // 创建时间
            Cell createTimeCell = row.createCell(8);
            createTimeCell.setCellValue(reservation.getCreateTime() != null ? reservation.getCreateTime().format(dateFormatter) : "");
            createTimeCell.setCellStyle(dateStyle);
        }

        // 自动调整列宽
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        // 设置响应头
        setResponseHeader(response, "预约记录导出.xlsx");

        // 写入响应
        workbook.write(response.getOutputStream());
        workbook.close();
    }

    /**
     * 导出使用记录
     */
    @Override
    public void exportUsageRecords(ExportRequestDTO request, HttpServletResponse response) throws IOException {
        List<UsageRecordDO> usageRecords = usageRecordRepository.findAll();
        
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("使用记录");
        CellStyle headerStyle = createHeaderStyle(workbook);
        
        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "资源类型", "资源名称", "使用人", "开始时间", "结束时间", "使用时长(小时)", "状态"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
        
        int rowNum = 1;
        for (UsageRecordDO record : usageRecords) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(record.getId());
            row.createCell(1).setCellValue(getResourceTypeName(record.getResourceType()));
            row.createCell(2).setCellValue(record.getResourceName() != null ? record.getResourceName() : "");
            row.createCell(3).setCellValue(record.getUserName() != null ? record.getUserName() : "");
            row.createCell(4).setCellValue(record.getStartTime() != null ? record.getStartTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "");
            row.createCell(5).setCellValue(record.getEndTime() != null ? record.getEndTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "");
            
            // 计算使用时长
            double hours = 0;
            if (record.getStartTime() != null && record.getEndTime() != null) {
                long minutes = java.time.Duration.between(record.getStartTime(), record.getEndTime()).toMinutes();
                hours = minutes / 60.0;
            }
            row.createCell(6).setCellValue(hours);
            row.createCell(7).setCellValue(getUsageStatusName(record.getStatus()));
        }
        
        setResponseHeader(response, "使用记录导出.xlsx");
        workbook.write(response.getOutputStream());
        workbook.close();
    }
    
    /**
     * 导出违规记录
     */
    @Override
    public void exportViolations(ExportRequestDTO request, HttpServletResponse response) throws IOException {
        List<ViolationRecordDO> violations = violationRecordRepository.findAll();
        
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("违规记录");
        CellStyle headerStyle = createHeaderStyle(workbook);
        
        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "用户名", "违规类型", "处罚类型", "状态", "创建时间"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
        
        int rowNum = 1;
        for (ViolationRecordDO violation : violations) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(violation.getId());
            row.createCell(1).setCellValue(violation.getUserName() != null ? violation.getUserName() : "");
            row.createCell(2).setCellValue(getViolationTypeName(violation.getViolationType()));
            row.createCell(3).setCellValue(getPenaltyTypeName(violation.getPenaltyType()));
            row.createCell(4).setCellValue(getViolationStatusName(violation.getStatus()));
            row.createCell(5).setCellValue(violation.getCreateTime() != null ? violation.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "");
        }
        
        setResponseHeader(response, "违规记录导出.xlsx");
        workbook.write(response.getOutputStream());
        workbook.close();
    }

    @Override
    public void exportUsers(ExportRequestDTO request, HttpServletResponse response) throws IOException {
        log.info("导出用户列表，条件: {}", request);
        
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("用户列表");

        CellStyle headerStyle = createHeaderStyle(workbook);
        CellStyle dateStyle = createDateStyle(workbook);

        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "用户名", "姓名", "性别", "手机号", "邮箱", "角色", "状态", "创建时间"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // 查询用户数据
        List<UserDO> users = userRepository.findAll();
        
        int rowNum = 1;
        for (UserDO user : users) {
            Row row = sheet.createRow(rowNum++);
            
            row.createCell(0).setCellValue(user.getId());
            row.createCell(1).setCellValue(user.getUserName() != null ? user.getUserName() : "");
            row.createCell(2).setCellValue(user.getRealName() != null ? user.getRealName() : "");
            row.createCell(3).setCellValue(user.getGender() != null ? user.getGender() : "");
            row.createCell(4).setCellValue(user.getPhone() != null ? user.getPhone() : "");
            row.createCell(5).setCellValue(user.getEmail() != null ? user.getEmail() : "");
            
            // 获取用户角色
            String roles = getUserRoles(user.getId());
            row.createCell(6).setCellValue(roles);
            
            String statusText = "1".equals(user.getStatus()) ? "正常" : "停用";
            row.createCell(7).setCellValue(statusText);
            
            Cell createTimeCell = row.createCell(8);
            createTimeCell.setCellValue(user.getCreateTime() != null ? user.getCreateTime().format(dateFormatter) : "");
            createTimeCell.setCellStyle(dateStyle);
        }

        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        setResponseHeader(response, "用户列表导出.xlsx");

        workbook.write(response.getOutputStream());
        workbook.close();
    }

    @Override
    public void exportStatistics(ExportRequestDTO request, HttpServletResponse response) throws IOException {
        log.info("导出统计数据，条件: {}", request);
        
        Workbook workbook = new XSSFWorkbook();
        
        // 创建多个工作表
        createReservationStatisticsSheet(workbook);
        createResourceStatisticsSheet(workbook);
        createUserStatisticsSheet(workbook);

        setResponseHeader(response, "统计数据导出.xlsx");

        workbook.write(response.getOutputStream());
        workbook.close();
    }
    
    /**
     * 创建预约统计工作表
     */
    private void createReservationStatisticsSheet(Workbook workbook) {
        Sheet sheet = workbook.createSheet("预约统计");
        CellStyle headerStyle = createHeaderStyle(workbook);
        
        Row headerRow = sheet.createRow(0);
        String[] headers = {"统计项", "数量"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
        
        int rowNum = 1;
        
        // 预约总数
        Row row1 = sheet.createRow(rowNum++);
        row1.createCell(0).setCellValue("预约总数");
        row1.createCell(1).setCellValue(reservationRepository.count());
        
        // 待审批数
        Row row2 = sheet.createRow(rowNum++);
        row2.createCell(0).setCellValue("待审批数");
        row2.createCell(1).setCellValue(reservationRepository.countByStatus("PENDING"));
        
        // 已通过数
        Row row3 = sheet.createRow(rowNum++);
        row3.createCell(0).setCellValue("已通过数");
        row3.createCell(1).setCellValue(reservationRepository.countByStatus("APPROVED"));
        
        // 已拒绝数
        Row row4 = sheet.createRow(rowNum++);
        row4.createCell(0).setCellValue("已拒绝数");
        row4.createCell(1).setCellValue(reservationRepository.countByStatus("REJECTED"));
        
        // 已完成数
        Row row5 = sheet.createRow(rowNum++);
        row5.createCell(0).setCellValue("已完成数");
        row5.createCell(1).setCellValue(reservationRepository.countByStatus("COMPLETED"));
        
        // 已取消数
        Row row6 = sheet.createRow(rowNum++);
        row6.createCell(0).setCellValue("已取消数");
        row6.createCell(1).setCellValue(reservationRepository.countByStatus("CANCELLED"));
        
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }
    
    /**
     * 创建资源统计工作表
     */
    private void createResourceStatisticsSheet(Workbook workbook) {
        Sheet sheet = workbook.createSheet("资源统计");
        CellStyle headerStyle = createHeaderStyle(workbook);
        
        Row headerRow = sheet.createRow(0);
        String[] headers = {"资源类型", "总数", "可用数", "使用中", "维护中"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
        
        // 实验室场地统计
        Row row1 = sheet.createRow(1);
        row1.createCell(0).setCellValue("实验室场地");
        row1.createCell(1).setCellValue(labRoomRepository.count());
        row1.createCell(2).setCellValue(labRoomRepository.countByStatus("AVAILABLE"));
        row1.createCell(3).setCellValue(labRoomRepository.countByStatus("IN_USE"));
        row1.createCell(4).setCellValue(labRoomRepository.countByStatus("MAINTENANCE"));
        
        // 设备统计
        Row row2 = sheet.createRow(2);
        row2.createCell(0).setCellValue("设备");
        row2.createCell(1).setCellValue(equipmentRepository.count());
        row2.createCell(2).setCellValue(equipmentRepository.countByStatus("AVAILABLE"));
        row2.createCell(3).setCellValue(equipmentRepository.countByStatus("IN_USE"));
        row2.createCell(4).setCellValue(equipmentRepository.countByStatus("MAINTENANCE"));
        
        // 耗材统计
        Row row3 = sheet.createRow(3);
        row3.createCell(0).setCellValue("耗材");
        row3.createCell(1).setCellValue(consumableRepository.count());
        row3.createCell(2).setCellValue(consumableRepository.countByStatus("AVAILABLE"));
        row3.createCell(3).setCellValue(0); // 耗材无使用中状态
        row3.createCell(4).setCellValue(0); // 耗材无维护中状态
        
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }
    
    /**
     * 创建用户统计工作表
     */
    private void createUserStatisticsSheet(Workbook workbook) {
        Sheet sheet = workbook.createSheet("用户统计");
        CellStyle headerStyle = createHeaderStyle(workbook);
        
        Row headerRow = sheet.createRow(0);
        String[] headers = {"统计项", "数量"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
        
        int rowNum = 1;
        
        // 用户总数
        Row row1 = sheet.createRow(rowNum++);
        row1.createCell(0).setCellValue("用户总数");
        row1.createCell(1).setCellValue(userRepository.count());
        
        // 正常用户数
        Row row2 = sheet.createRow(rowNum++);
        row2.createCell(0).setCellValue("正常用户数");
        row2.createCell(1).setCellValue(userRepository.countByStatus("0"));
        
        // 停用用户数
        Row row3 = sheet.createRow(rowNum++);
        row3.createCell(0).setCellValue("停用用户数");
        row3.createCell(1).setCellValue(userRepository.countByStatus("1"));
        
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    /**
     * 创建标题样式
     */
    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setAlignment(HorizontalAlignment.CENTER);

        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);

        return style;
    }

    /**
     * 创建日期样式
     */
    private CellStyle createDateStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        CreationHelper createHelper = workbook.getCreationHelper();
        style.setDataFormat(createHelper.createDataFormat().getFormat("yyyy-mm-dd hh:mm:ss"));
        return style;
    }

    /**
     * 设置响应头
     */
    private void setResponseHeader(HttpServletResponse response, String fileName) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        response.setHeader("Content-Disposition", "attachment;filename*=utf-8''" + encodedFileName);
    }
    
    /**
     * 获取资源名称
     */
    private String getResourceName(String resourceType, Long resourceId) {
        if (resourceType == null || resourceId == null) {
            return "";
        }
        
        try {
            switch (resourceType.toUpperCase()) {
                case "LAB_ROOM":
                    return labRoomRepository.findById(resourceId)
                            .map(LabRoomDO::getRoomName)
                            .orElse("");
                case "EQUIPMENT":
                    return equipmentRepository.findById(resourceId)
                            .map(EquipmentDO::getEquipmentName)
                            .orElse("");
                case "CONSUMABLE":
                    return consumableRepository.findById(resourceId)
                            .map(ConsumableDO::getConsumableName)
                            .orElse("");
                default:
                    return "";
            }
        } catch (Exception e) {
            log.error("获取资源名称失败", e);
            return "";
        }
    }
    
    /**
     * 获取资源类型文本
     */
    private String getResourceTypeText(String resourceType) {
        if (resourceType == null) {
            return "";
        }
        
        switch (resourceType.toUpperCase()) {
            case "LAB_ROOM":
                return "实验室场地";
            case "EQUIPMENT":
                return "设备";
            case "CONSUMABLE":
                return "耗材";
            default:
                return resourceType;
        }
    }
    
    /**
     * 获取用户名
     */
    private String getUserName(Long userId) {
        if (userId == null) {
            return "";
        }
        
        try {
            return userRepository.findById(userId)
                    .map(UserDO::getRealName)
                    .orElse("");
        } catch (Exception e) {
            log.error("获取用户名失败", e);
            return "";
        }
    }
    
    /**
     * 获取用户角色
     */
    private String getUserRole(Long userId) {
        if (userId == null) {
            return "";
        }
        
        try {
            return userRepository.findById(userId)
                    .map(user -> getUserRoles(userId))
                    .orElse("");
        } catch (Exception e) {
            log.error("获取用户角色失败", e);
            return "";
        }
    }
    
    /**
     * 获取用户所有角色
     */
    private String getUserRoles(Long userId) {
        // 简化实现，实际需要查询用户角色关联表
        return "用户";
    }
    
    /**
     * 获取状态文本
     */
    private String getStatusText(String status) {
        if (status == null) {
            return "";
        }
        
        switch (status.toUpperCase()) {
            case "PENDING":
                return "待审批";
            case "APPROVED":
                return "已通过";
            case "REJECTED":
                return "已拒绝";
            case "COMPLETED":
                return "已完成";
            case "CANCELLED":
                return "已取消";
            case "AVAILABLE":
                return "可用";
            case "IN_USE":
                return "使用中";
            case "MAINTENANCE":
                return "维护中";
            case "DAMAGED":
                return "已损坏";
            default:
                return status;
        }
    }
    
    /**
     * 导出设备报修记录
     */
    @Override
    public void exportEquipmentRepairs(ExportRequestDTO request, HttpServletResponse response) throws IOException {
        List<EquipmentRepairDO> repairs = equipmentRepairRepository.findAll();
        
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("设备报修记录");
        CellStyle headerStyle = createHeaderStyle(workbook);
        
        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "设备名称", "报修人", "故障描述", "状态", "创建时间"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
        
        int rowNum = 1;
        for (EquipmentRepairDO repair : repairs) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(repair.getId());
            row.createCell(1).setCellValue(repair.getEquipmentName() != null ? repair.getEquipmentName() : "");
            row.createCell(2).setCellValue(repair.getReporterName() != null ? repair.getReporterName() : "");
            row.createCell(3).setCellValue(repair.getFaultDesc() != null ? repair.getFaultDesc() : "");
            row.createCell(4).setCellValue(getRepairStatusName(repair.getStatus()));
            row.createCell(5).setCellValue(repair.getCreateTime() != null ? repair.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "");
        }
        
        setResponseHeader(response, "设备报修记录导出.xlsx");
        workbook.write(response.getOutputStream());
        workbook.close();
    }
    
    /**
     * 获取报修状态文本
     */
    private String getRepairStatusText(String status) {
        if (status == null) {
            return "";
        }
        
        switch (status.toUpperCase()) {
            case "PENDING":
                return "待处理";
            case "PROCESSING":
                return "处理中";
            case "COMPLETED":
                return "已完成";
            case "CLOSED":
                return "已关闭";
            default:
                return status;
        }
    }

    /**
     * 导出耗材预约记录
     */
    @Override
    public void exportConsumableReservations(ExportRequestDTO request, HttpServletResponse response) throws IOException {
        List<ConsumableReservationDO> reservations = consumableReservationRepository.findAll();
        
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("耗材预约记录");
        CellStyle headerStyle = createHeaderStyle(workbook);
        
        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "耗材名称", "预约人", "数量", "状态", "创建时间"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
        
        int rowNum = 1;
        for (ConsumableReservationDO reservation : reservations) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(reservation.getId());
            row.createCell(1).setCellValue(reservation.getConsumableName() != null ? reservation.getConsumableName() : "");
            row.createCell(2).setCellValue(reservation.getUserName() != null ? reservation.getUserName() : "");
            row.createCell(3).setCellValue(reservation.getQuantity() != null ? reservation.getQuantity() : 0);
            row.createCell(4).setCellValue(getReservationStatusName(reservation.getStatus()));
            row.createCell(5).setCellValue(reservation.getCreateTime() != null ? reservation.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "");
        }
        
        setResponseHeader(response, "耗材预约记录导出.xlsx");
        workbook.write(response.getOutputStream());
        workbook.close();
    }

    @Override
    public PageResult<ExportRecordDTO> getExportRecords(Integer page, Integer size) {
        // 暂时返回空列表，后续可以实现真实的导出记录查询
        List<ExportRecordDTO> records = new ArrayList<>();
        return new PageResult<>(records, 0L, page);
    }

    /**
     * 获取使用状态名称
     */
    private String getUsageStatusName(String status) {
        if (status == null) return "未知";
        switch (status) {
            case "ACTIVE": return "进行中";
            case "COMPLETED": return "已完成";
            case "CANCELLED": return "已取消";
            default: return "未知";
        }
    }
    
    /**
     * 获取违规类型名称
     */
    private String getViolationTypeName(String type) {
        if (type == null) return "未知";
        switch (type) {
            case "LATE": return "迟到";
            case "EARLY_LEAVE": return "早退";
            case "DAMAGE": return "设备损坏";
            case "MISUSE": return "违规使用";
            case "OTHER": return "其他";
            default: return "未知";
        }
    }
    
    /**
     * 获取处罚类型名称
     */
    private String getPenaltyTypeName(String type) {
        if (type == null) return "无";
        switch (type) {
            case "WARNING": return "警告";
            case "BAN": return "禁用";
            case "SCORE": return "扣分";
            default: return "无";
        }
    }
    
    /**
     * 获取违规状态名称
     */
    private String getViolationStatusName(String status) {
        if (status == null) return "未知";
        switch (status) {
            case "PENDING": return "待处理";
            case "RESOLVED": return "已处理";
            default: return "未知";
        }
    }
    
    /**
     * 获取性别名称
     */
    private String getGenderName(String gender) {
        if (gender == null) return "未知";
        switch (gender) {
            case "0": return "男";
            case "1": return "女";
            default: return "未知";
        }
    }
    
    /**
     * 获取资源类型名称
     */
    private String getResourceTypeName(String resourceType) {
        if (resourceType == null) return "未知";
        switch (resourceType) {
            case "LAB_ROOM": return "实验室场地";
            case "EQUIPMENT": return "设备";
            case "CONSUMABLE": return "耗材";
            default: return "未知";
        }
    }
    
    /**
     * 获取预约状态名称
     */
    private String getReservationStatusName(String status) {
        if (status == null) return "未知";
        switch (status) {
            case "PENDING": return "待审批";
            case "APPROVED": return "已通过";
            case "REJECTED": return "已驳回";
            case "CANCELLED": return "已取消";
            case "COMPLETED": return "已完成";
            default: return "未知";
        }
    }
    
    /**
     * 获取报修状态名称
     */
    private String getRepairStatusName(String status) {
        if (status == null) return "未知";
        switch (status) {
            case "0": return "待处理";
            case "1": return "处理中";
            case "2": return "已完成";
            case "3": return "已关闭";
            default: return "未知";
        }
    }
}