package com.shiyanshiziyuan.controller;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.common.Result;
import com.shiyanshiziyuan.dto.ExportRecordDTO;
import com.shiyanshiziyuan.dto.ExportRequestDTO;
import com.shiyanshiziyuan.service.DataExportService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

/**
 * 数据导出控制器
 */
@RestController
@RequestMapping("/api/export")
public class DataExportController {

    @Autowired
    private DataExportService dataExportService;

    /**
     * 导出预约记录
     */
    @GetMapping("/reservations")
    public void exportReservations(ExportRequestDTO request, HttpServletResponse response) throws IOException {
        dataExportService.exportReservations(request, response);
    }

    /**
     * 导出使用记录
     */
    @GetMapping("/usage-records")
    public void exportUsageRecords(ExportRequestDTO request, HttpServletResponse response) throws IOException {
        dataExportService.exportUsageRecords(request, response);
    }

    /**
     * 导出违规记录
     */
    @GetMapping("/violations")
    public void exportViolations(ExportRequestDTO request, HttpServletResponse response) throws IOException {
        dataExportService.exportViolations(request, response);
    }

    /**
     * 导出用户列表
     */
    @GetMapping("/users")
    public void exportUsers(ExportRequestDTO request, HttpServletResponse response) throws IOException {
        dataExportService.exportUsers(request, response);
    }

    /**
     * 导出统计数据
     */
    @GetMapping("/statistics")
    public void exportStatistics(ExportRequestDTO request, HttpServletResponse response) throws IOException {
        dataExportService.exportStatistics(request, response);
    }
    
    /**
     * 通用导出接口
     */
    @PostMapping
    public void exportData(@RequestBody ExportRequestDTO request, HttpServletResponse response) throws IOException {
        // 根据导出类型调用不同的导出方法
        switch (request.getType()) {
            case "reservation":
                dataExportService.exportReservations(request, response);
                break;
            case "usage":
                dataExportService.exportUsageRecords(request, response);
                break;
            case "violation":
                dataExportService.exportViolations(request, response);
                break;
            case "user":
                dataExportService.exportUsers(request, response);
                break;
            case "statistics":
                dataExportService.exportStatistics(request, response);
                break;
            case "repair":
                dataExportService.exportEquipmentRepairs(request, response);
                break;
            case "consumable":
                dataExportService.exportConsumableReservations(request, response);
                break;
            default:
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write("Unknown export type: " + request.getType());
        }
    }

    /**
     * 获取导出记录列表
     */
    @GetMapping("/records")
    public Result<PageResult<ExportRecordDTO>> getExportRecords(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(dataExportService.getExportRecords(page, size));
    }
}