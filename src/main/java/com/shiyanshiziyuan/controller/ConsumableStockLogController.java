package com.shiyanshiziyuan.controller;

import com.shiyanshiziyuan.common.Result;
import com.shiyanshiziyuan.dto.ConsumableStockInDTO;
import com.shiyanshiziyuan.interceptor.entity.ConsumableStockLogDO;
import com.shiyanshiziyuan.service.ConsumableStockLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 耗材库存流水Controller
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@RestController
@RequestMapping("/api/consumable-stock-log")
public class ConsumableStockLogController {

    @Autowired
    private ConsumableStockLogService consumableStockLogService;

    /**
     * 入库
     */
    @PostMapping("/stock-in")
    public Result<Void> stockIn(@RequestBody ConsumableStockInDTO dto, @RequestParam Long operatorId) {
        consumableStockLogService.stockIn(dto, operatorId);
        return Result.success();
    }

    /**
     * 出库
     */
    @PostMapping("/stock-out")
    public Result<Void> stockOut(
            @RequestParam Long consumableId,
            @RequestParam Integer quantity,
            @RequestParam(required = false) Long reservationId,
            @RequestParam Long operatorId) {
        consumableStockLogService.stockOut(consumableId, quantity, reservationId, operatorId);
        return Result.success();
    }

    /**
     * 库存调整
     */
    @PostMapping("/adjust")
    public Result<Void> adjustStock(
            @RequestParam Long consumableId,
            @RequestParam Integer quantity,
            @RequestParam String reason,
            @RequestParam Long operatorId) {
        consumableStockLogService.adjustStock(consumableId, quantity, reason, operatorId);
        return Result.success();
    }

    /**
     * 获取耗材的库存流水
     */
    @GetMapping("/by-consumable/{consumableId}")
    public Result<List<ConsumableStockLogDO>> getLogsByConsumableId(@PathVariable Long consumableId) {
        return Result.success(consumableStockLogService.getLogsByConsumableId(consumableId));
    }

    /**
     * 获取指定时间范围的流水
     */
    @GetMapping("/by-time-range")
    public Result<List<ConsumableStockLogDO>> getLogsByTimeRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        return Result.success(consumableStockLogService.getLogsByTimeRange(startTime, endTime));
    }

    /**
     * 获取操作人的流水
     */
    @GetMapping("/by-operator/{operatorId}")
    public Result<List<ConsumableStockLogDO>> getLogsByOperator(@PathVariable Long operatorId) {
        return Result.success(consumableStockLogService.getLogsByOperator(operatorId));
    }

    /**
     * 获取耗材在指定时间范围的流水
     */
    @GetMapping("/by-consumable-and-time")
    public Result<List<ConsumableStockLogDO>> getLogsByConsumableAndTimeRange(
            @RequestParam Long consumableId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        return Result.success(consumableStockLogService.getLogsByConsumableAndTimeRange(consumableId, startTime, endTime));
    }

    /**
     * 导出库存流水
     */
    @GetMapping("/export")
    public void exportStockLogs(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            HttpServletResponse response) throws IOException {
        byte[] data = consumableStockLogService.exportStockLogs(startTime, endTime);
        
        response.setContentType("text/csv;charset=UTF-8");
        response.setHeader("Content-Disposition", 
            "attachment; filename=" + URLEncoder.encode("库存流水.csv", StandardCharsets.UTF_8.name()));
        response.getOutputStream().write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF}); // BOM
        response.getOutputStream().write(data);
        response.getOutputStream().flush();
    }
}