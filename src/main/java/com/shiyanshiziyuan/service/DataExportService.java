package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.dto.ExportRecordDTO;
import com.shiyanshiziyuan.dto.ExportRequestDTO;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * 数据导出服务接口
 */
public interface DataExportService {

    /**
     * 导出预约记录
     */
    void exportReservations(ExportRequestDTO request, HttpServletResponse response) throws IOException;

    /**
     * 导出使用记录
     */
    void exportUsageRecords(ExportRequestDTO request, HttpServletResponse response) throws IOException;

    /**
     * 导出违规记录
     */
    void exportViolations(ExportRequestDTO request, HttpServletResponse response) throws IOException;

    /**
     * 导出用户列表
     */
    void exportUsers(ExportRequestDTO request, HttpServletResponse response) throws IOException;

    /**
     * 导出统计数据
     */
    void exportStatistics(ExportRequestDTO request, HttpServletResponse response) throws IOException;

    /**
     * 导出设备报修记录
     */
    void exportEquipmentRepairs(ExportRequestDTO request, HttpServletResponse response) throws IOException;

    /**
     * 导出耗材预约记录
     */
    void exportConsumableReservations(ExportRequestDTO request, HttpServletResponse response) throws IOException;

    /**
     * 获取导出记录列表
     */
    PageResult<ExportRecordDTO> getExportRecords(Integer page, Integer size);
}