package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.dto.*;
import com.shiyanshiziyuan.interceptor.entity.*;
import com.shiyanshiziyuan.repository.*;
import com.shiyanshiziyuan.service.SystemService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

/**
 * 系统服务实现
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Service
public class SystemServiceImpl implements SystemService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private LabRoomRepository labRoomRepository;
    
    @Autowired
    private EquipmentRepository equipmentRepository;
    
    @Autowired
    private ConsumableRepository consumableRepository;
    
    @Autowired
    private ReservationRepository reservationRepository;
    
    @Autowired
    private UsageRecordRepository usageRecordRepository;
    
    @Autowired
    private ViolationRecordRepository violationRecordRepository;
    
    @Autowired
    private SystemConfigRepository systemConfigRepository;
    
    @Autowired
    private ImportRecordRepository importRecordRepository;
    
    @Autowired
    private DepartmentRepository departmentRepository;
    
    @Override
    public StatisticsDTO getStatistics() {
        StatisticsDTO dto = new StatisticsDTO();
        
        // 用户统计
        dto.setTotalUsers(userRepository.count());
        dto.setStudentUsers(userRepository.countByRoleName("学生"));
        dto.setTeacherUsers(userRepository.countByRoleName("教师"));
        
        // 资源统计
        dto.setTotalVenues(labRoomRepository.count());
        dto.setTotalEquipment(equipmentRepository.count());
        dto.setTotalConsumables(consumableRepository.count());
        
        // 预约统计
        dto.setTotalReservations(reservationRepository.count());
        dto.setPendingReservations(reservationRepository.countByStatus("pending"));
        dto.setApprovedReservations(reservationRepository.countByStatus("approved"));
        dto.setRejectedReservations(reservationRepository.countByStatus("rejected"));
        dto.setCompletedReservations(reservationRepository.countByStatus("completed"));
        
        // 违规记录统计
        dto.setViolationRecords((long) violationRecordRepository.count());
        
        return dto;
    }
    
    @Override
    public StatisticsDTO getStatisticsByPeriod(LocalDateTime startTime, LocalDateTime endTime) {
        StatisticsDTO dto = new StatisticsDTO();
        
        // 预约统计
        dto.setTotalReservations(reservationRepository.countByCreateTimeBetween(startTime, endTime));
        dto.setPendingReservations(reservationRepository.countByStatusAndCreateTimeBetween("pending", startTime, endTime));
        dto.setApprovedReservations(reservationRepository.countByStatusAndCreateTimeBetween("approved", startTime, endTime));
        dto.setRejectedReservations(reservationRepository.countByStatusAndCreateTimeBetween("rejected", startTime, endTime));
        dto.setCompletedReservations(reservationRepository.countByStatusAndCreateTimeBetween("completed", startTime, endTime));
        
        // 违规记录统计
        dto.setViolationRecords((long) violationRecordRepository.findByCreateTimeBetween(startTime, endTime).size());
        
        return dto;
    }
    
    @Override
    public byte[] exportData(String dataType, LocalDateTime startTime, LocalDateTime endTime) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet(dataType);
            
            switch (dataType) {
                case "reservation":
                    exportReservations(sheet, startTime, endTime);
                    break;
                case "usage":
                    exportUsageRecords(sheet, startTime, endTime);
                    break;
                case "violation":
                    exportViolations(sheet, startTime, endTime);
                    break;
                default:
                    throw new RuntimeException("不支持的数据类型");
            }
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("导出数据失败", e);
        }
    }
    
    private void exportReservations(Sheet sheet, LocalDateTime startTime, LocalDateTime endTime) {
        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "用户名", "资源名称", "资源类型", "开始时间", "结束时间", "状态", "创建时间"};
        for (int i = 0; i < headers.length; i++) {
            headerRow.createCell(i).setCellValue(headers[i]);
        }
        
        List<ReservationDO> reservations = reservationRepository.findByTimeRange(startTime, endTime);
        int rowNum = 1;
        for (ReservationDO reservation : reservations) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(reservation.getId());
            row.createCell(1).setCellValue(reservation.getUserName());
            row.createCell(2).setCellValue(reservation.getResourceName());
            row.createCell(3).setCellValue(reservation.getResourceType());
            row.createCell(4).setCellValue(reservation.getStartTime().toString());
            row.createCell(5).setCellValue(reservation.getEndTime().toString());
            row.createCell(6).setCellValue(reservation.getStatus());
            row.createCell(7).setCellValue(reservation.getCreateTime().toString());
        }
    }
    
    private void exportUsageRecords(Sheet sheet, LocalDateTime startTime, LocalDateTime endTime) {
        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "用户名", "资源名称", "资源类型", "使用时长", "状态", "创建时间"};
        for (int i = 0; i < headers.length; i++) {
            headerRow.createCell(i).setCellValue(headers[i]);
        }
        
        List<UsageRecordDO> records = usageRecordRepository.findByCreateTimeBetween(startTime, endTime);
        int rowNum = 1;
        for (UsageRecordDO record : records) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(record.getId());
            row.createCell(1).setCellValue(record.getUserName());
            row.createCell(2).setCellValue(record.getResourceName());
            row.createCell(3).setCellValue(record.getResourceType());
            long duration = 0;
            if (record.getStartTime() != null && record.getEndTime() != null) {
                duration = java.time.Duration.between(record.getStartTime(), record.getEndTime()).toMinutes();
            }
            row.createCell(4).setCellValue(duration);
            row.createCell(5).setCellValue("");
            row.createCell(6).setCellValue(record.getCreateTime().toString());
        }
    }
    
    private void exportViolations(Sheet sheet, LocalDateTime startTime, LocalDateTime endTime) {
        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "用户名", "违规类型", "违规描述", "处理状态", "创建时间"};
        for (int i = 0; i < headers.length; i++) {
            headerRow.createCell(i).setCellValue(headers[i]);
        }
        
        List<ViolationRecordDO> violations = violationRecordRepository.findByCreateTimeBetween(startTime, endTime);
        int rowNum = 1;
        for (ViolationRecordDO violation : violations) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(violation.getId());
            row.createCell(1).setCellValue(violation.getUserName());
            row.createCell(2).setCellValue(violation.getViolationType());
            row.createCell(3).setCellValue(violation.getViolationDesc());
            row.createCell(4).setCellValue(violation.getStatus());
            row.createCell(5).setCellValue(violation.getCreateTime().toString());
        }
    }
    
    @Override
    public String getConfig(String key) {
        return systemConfigRepository.findByConfigKey(key)
                .map(SystemConfigDO::getConfigValue)
                .orElse(null);
    }
    
    @Override
    public Map<String, Object> getAllConfig() {
        Map<String, Object> result = new HashMap<>();
        
        // 基础设置
        Map<String, Object> basic = new HashMap<>();
        basic.put("systemName", getConfigValue("system.name", "实验室资源预约系统"));
        basic.put("logo", getConfigValue("system.logo", ""));
        basic.put("contactEmail", getConfigValue("system.contactEmail", ""));
        basic.put("contactPhone", getConfigValue("system.contactPhone", ""));
        basic.put("systemAnnouncement", getConfigValue("system.announcement", ""));
        result.put("basic", basic);
        
        // 预约设置
        Map<String, Object> reservation = new HashMap<>();
        reservation.put("advanceDays", Integer.parseInt(getConfigValue("reservation.advanceDays", "7")));
        reservation.put("maxDuration", Integer.parseInt(getConfigValue("reservation.maxDuration", "120")));
        reservation.put("dailyLimit", Integer.parseInt(getConfigValue("reservation.dailyLimit", "3")));
        reservation.put("cancelAdvanceHours", Integer.parseInt(getConfigValue("reservation.cancelAdvanceHours", "2")));
        reservation.put("reminderMinutes", Integer.parseInt(getConfigValue("reservation.reminderMinutes", "30")));
        reservation.put("autoCancelOvertime", Boolean.parseBoolean(getConfigValue("reservation.autoCancelOvertime", "true")));
        reservation.put("requireSafetyConfirm", Boolean.parseBoolean(getConfigValue("reservation.requireSafetyConfirm", "true")));
        result.put("reservation", reservation);
        
        // 耗材设置
        Map<String, Object> consumable = new HashMap<>();
        consumable.put("warningThreshold", Integer.parseInt(getConfigValue("consumable.warningThreshold", "10")));
        consumable.put("maxTakeAmount", Integer.parseInt(getConfigValue("consumable.maxTakeAmount", "5")));
        consumable.put("requireApproval", Boolean.parseBoolean(getConfigValue("consumable.requireApproval", "true")));
        consumable.put("enableLimitControl", Boolean.parseBoolean(getConfigValue("consumable.enableLimitControl", "true")));
        result.put("consumable", consumable);
        
        // 设备设置
        Map<String, Object> equipment = new HashMap<>();
        equipment.put("maxUsageHours", Integer.parseInt(getConfigValue("equipment.maxUsageHours", "4")));
        equipment.put("maintenanceCycleDays", Integer.parseInt(getConfigValue("equipment.maintenanceCycleDays", "30")));
        equipment.put("requireCompensation", Boolean.parseBoolean(getConfigValue("equipment.requireCompensation", "true")));
        equipment.put("enableTraining", Boolean.parseBoolean(getConfigValue("equipment.enableTraining", "true")));
        result.put("equipment", equipment);
        
        // 通知设置
        Map<String, Object> notification = new HashMap<>();
        notification.put("enableEmail", Boolean.parseBoolean(getConfigValue("notification.enableEmail", "true")));
        notification.put("enableSms", Boolean.parseBoolean(getConfigValue("notification.enableSms", "false")));
        notification.put("enableInApp", Boolean.parseBoolean(getConfigValue("notification.enableInApp", "true")));
        notification.put("notifyReservationSuccess", Boolean.parseBoolean(getConfigValue("notification.reservationSuccess", "true")));
        notification.put("notifyReservationCancel", Boolean.parseBoolean(getConfigValue("notification.reservationCancel", "true")));
        notification.put("notifyReservationReminder", Boolean.parseBoolean(getConfigValue("notification.reservationReminder", "true")));
        notification.put("notifyApprovalResult", Boolean.parseBoolean(getConfigValue("notification.approvalResult", "true")));
        notification.put("notifyStockWarning", Boolean.parseBoolean(getConfigValue("notification.stockWarning", "true")));
        result.put("notification", notification);
        
        return result;
    }
    
    private String getConfigValue(String key, String defaultValue) {
        String value = getConfig(key);
        return value != null ? value : defaultValue;
    }
    
    @Override
    public void updateConfig(String key, String value) {
        SystemConfigDO config = systemConfigRepository.findByConfigKey(key)
                .orElseGet(() -> {
                    SystemConfigDO newConfig = new SystemConfigDO();
                    newConfig.setConfigKey(key);
                    newConfig.setCreateTime(LocalDateTime.now());
                    return newConfig;
                });
        config.setConfigValue(value);
        config.setUpdateTime(LocalDateTime.now());
        systemConfigRepository.save(config);
    }
    
    @Override
    public PageResult<ImportRecordDTO> queryImportRecords(Integer pageNum, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<ImportRecordDO> page = importRecordRepository.findAll(pageable);
        
        List<ImportRecordDTO> records = page.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        return new PageResult<>(records, page.getTotalElements(), pageNum, pageSize);
    }
    
    @Override
    public byte[] getImportTemplate(String type) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet(type + "导入模板");
            
            switch (type) {
                case "user":
                    createUserImportTemplate(sheet);
                    break;
                case "equipment":
                    createEquipmentImportTemplate(sheet);
                    break;
                case "consumable":
                    createConsumableImportTemplate(sheet);
                    break;
                default:
                    throw new RuntimeException("不支持的导入类型");
            }
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("生成导入模板失败", e);
        }
    }
    
    private void createUserImportTemplate(Sheet sheet) {
        Row headerRow = sheet.createRow(0);
        String[] headers = {"用户名", "姓名", "邮箱", "手机号", "学号/工号", "部门", "角色"};
        for (int i = 0; i < headers.length; i++) {
            headerRow.createCell(i).setCellValue(headers[i]);
        }
    }
    
    private void createEquipmentImportTemplate(Sheet sheet) {
        Row headerRow = sheet.createRow(0);
        String[] headers = {"设备名称", "设备编号", "分类", "规格型号", "存放位置", "状态"};
        for (int i = 0; i < headers.length; i++) {
            headerRow.createCell(i).setCellValue(headers[i]);
        }
    }
    
    private void createConsumableImportTemplate(Sheet sheet) {
        Row headerRow = sheet.createRow(0);
        String[] headers = {"耗材名称", "耗材编号", "分类", "规格", "单位", "库存数量", "预警阈值"};
        for (int i = 0; i < headers.length; i++) {
            headerRow.createCell(i).setCellValue(headers[i]);
        }
    }
    
    private ImportRecordDTO convertToDTO(ImportRecordDO entity) {
        ImportRecordDTO dto = new ImportRecordDTO();
        dto.setId(entity.getId());
        dto.setImportType(entity.getImportType());
        dto.setFilePath(entity.getFileName());
        dto.setTotalCount(entity.getTotalCount());
        dto.setSuccessCount(entity.getSuccessCount());
        dto.setFailCount(entity.getFailCount());
        // status not available in ImportRecordDO
        dto.setCreateTime(entity.getCreateTime());
        return dto;
    }
    
    @Override
    public List<Map<String, Object>> getDepartmentList() {
        List<DepartmentDO> departments = departmentRepository.findByDelFlag("0");
        return departments.stream().map(dept -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", dept.getId());
            map.put("deptName", dept.getDeptName());
            map.put("leader", dept.getLeader());
            map.put("phone", dept.getPhone());
            return map;
        }).collect(Collectors.toList());
    }
}