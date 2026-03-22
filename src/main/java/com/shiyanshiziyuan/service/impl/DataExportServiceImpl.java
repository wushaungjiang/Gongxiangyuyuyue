package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.dto.ExportRecordDTO;
import com.shiyanshiziyuan.dto.ExportRequestDTO;
import com.shiyanshiziyuan.service.DataExportService;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 数据导出服务实现
 */
@Service
public class DataExportServiceImpl implements DataExportService {

    @Override
    public void exportReservations(ExportRequestDTO request, HttpServletResponse response) throws IOException {
        // 创建工作簿
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("预约记录");

        // 创建标题样式
        CellStyle headerStyle = createHeaderStyle(workbook);

        // 创建表头
        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "资源名称", "资源类型", "预约人", "预约人角色", "开始时间", "结束时间", "状态", "创建时间"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // TODO: 从数据库查询预约数据并填充
        // 这里需要根据request中的条件查询数据

        // 设置响应头
        setResponseHeader(response, "预约记录导出.xlsx");

        // 写入响应
        workbook.write(response.getOutputStream());
        workbook.close();
    }

    @Override
    public void exportUsageRecords(ExportRequestDTO request, HttpServletResponse response) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("使用记录");

        CellStyle headerStyle = createHeaderStyle(workbook);

        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "资源名称", "资源类型", "使用人", "使用人角色", "开始时间", "结束时间", "使用时长", "状态", "备注"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // TODO: 从数据库查询使用记录数据并填充

        setResponseHeader(response, "使用记录导出.xlsx");

        workbook.write(response.getOutputStream());
        workbook.close();
    }

    @Override
    public void exportViolations(ExportRequestDTO request, HttpServletResponse response) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("违规记录");

        CellStyle headerStyle = createHeaderStyle(workbook);

        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "违规人", "违规人角色", "违规类型", "违规描述", "处理结果", "登记人", "登记时间"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // TODO: 从数据库查询违规记录数据并填充

        setResponseHeader(response, "违规记录导出.xlsx");

        workbook.write(response.getOutputStream());
        workbook.close();
    }

    @Override
    public void exportUsers(ExportRequestDTO request, HttpServletResponse response) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("用户列表");

        CellStyle headerStyle = createHeaderStyle(workbook);

        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "用户名", "姓名", "角色", "学号/工号", "院系", "联系电话", "邮箱", "实名认证", "状态", "注册时间"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // TODO: 从数据库查询用户数据并填充

        setResponseHeader(response, "用户列表导出.xlsx");

        workbook.write(response.getOutputStream());
        workbook.close();
    }

    @Override
    public void exportStatistics(ExportRequestDTO request, HttpServletResponse response) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("统计数据");

        CellStyle headerStyle = createHeaderStyle(workbook);

        Row headerRow = sheet.createRow(0);
        String[] headers = {"统计项", "数量", "占比"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // TODO: 从数据库查询统计数据并填充

        setResponseHeader(response, "统计数据导出.xlsx");

        workbook.write(response.getOutputStream());
        workbook.close();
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
     * 设置响应头
     */
    private void setResponseHeader(HttpServletResponse response, String fileName) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        response.setHeader("Content-Disposition", "attachment;filename*=utf-8''" + encodedFileName);
    }
    
    @Override
    public void exportEquipmentRepairs(ExportRequestDTO request, HttpServletResponse response) throws IOException {
        // 创建工作簿
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("设备报修记录");

        // 创建标题样式
        CellStyle headerStyle = createHeaderStyle(workbook);

        // 创建表头
        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "设备名称", "报修人", "故障描述", "状态", "创建时间"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // 设置响应头
        setResponseHeader(response, "设备报修记录导出.xlsx");

        // 写入响应
        workbook.write(response.getOutputStream());
        workbook.close();
    }

    @Override
    public void exportConsumableReservations(ExportRequestDTO request, HttpServletResponse response) throws IOException {
        // 创建工作簿
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("耗材预约记录");

        // 创建标题样式
        CellStyle headerStyle = createHeaderStyle(workbook);

        // 创建表头
        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "耗材名称", "预约人", "数量", "状态", "创建时间"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // 设置响应头
        setResponseHeader(response, "耗材预约记录导出.xlsx");

        // 写入响应
        workbook.write(response.getOutputStream());
        workbook.close();
    }

    @Override
    public PageResult<ExportRecordDTO> getExportRecords(Integer page, Integer size) {
        // 暂时返回空列表，后续可以实现真实的导出记录查询
        List<ExportRecordDTO> records = new ArrayList<>();
        return new PageResult<>(records, 0L, page);
    }
}