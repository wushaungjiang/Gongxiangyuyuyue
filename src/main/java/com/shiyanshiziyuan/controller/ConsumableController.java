package com.shiyanshiziyuan.controller;

import com.shiyanshiziyuan.annotation.RequireRole;
import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.common.Result;
import com.shiyanshiziyuan.constant.SystemConstants;
import com.shiyanshiziyuan.dto.*;
import com.shiyanshiziyuan.service.ConsumableService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 耗材管理控制器
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@RestController
@RequestMapping("/api/consumables")
@RequiredArgsConstructor
public class ConsumableController {

    private final ConsumableService consumableService;

    /**
     * 创建耗材
     * 
     * @param dto 耗材创建DTO
     * @param request HTTP请求
     * @return 耗材ID
     */
    @PostMapping
    @RequireRole({SystemConstants.ROLE_ADMIN, "manager"})
    public Result<Long> createConsumable(@Valid @RequestBody ConsumableCreateDTO dto, HttpServletRequest request) {
        log.info("创建耗材：{}", dto.getConsumableName());
        Long id = consumableService.createConsumable(dto);
        return Result.success(id);
    }

    /**
     * 更新耗材信息
     * 
     * @param id 耗材ID
     * @param dto 耗材更新DTO
     * @return 操作结果
     */
    @PutMapping("/{id}")
    @RequireRole({SystemConstants.ROLE_ADMIN, "manager"})
    public Result<Void> updateConsumable(@PathVariable Long id, @Valid @RequestBody ConsumableUpdateDTO dto) {
        log.info("更新耗材信息，ID：{}", id);
        dto.setId(id);
        consumableService.updateConsumable(dto);
        return Result.success();
    }

    /**
     * 删除耗材
     * 
     * @param id 耗材ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @RequireRole({SystemConstants.ROLE_ADMIN, "manager"})
    public Result<Void> deleteConsumable(@PathVariable Long id) {
        log.info("删除耗材，ID：{}", id);
        consumableService.deleteConsumable(id);
        return Result.success();
    }

    /**
     * 根据ID查询耗材详情
     * 
     * @param id 耗材ID
     * @return 耗材详情
     */
    @GetMapping("/{id}")
    public Result<ConsumableVO> getConsumableById(@PathVariable Long id) {
        log.info("查询耗材详情，ID：{}", id);
        ConsumableVO vo = consumableService.getConsumableById(id);
        return Result.success(vo);
    }

    /**
     * 分页查询耗材列表
     * 
     * @param dto 查询条件DTO
     * @return 分页结果
     */
    @GetMapping
    public Result<PageResult<ConsumableVO>> listConsumables(ConsumableQueryDTO dto) {
        log.info("分页查询耗材列表");
        PageResult<ConsumableVO> result = consumableService.listConsumables(dto);
        return Result.success(result);
    }

    /**
     * 获取库存预警列表
     *
     * @return 预警列表
     */
    @GetMapping("/warnings")
    @RequireRole({SystemConstants.ROLE_ADMIN, SystemConstants.ROLE_TEACHER})
    public Result<List<ConsumableWarningVO>> getWarnings() {
        log.info("获取库存预警列表");
        List<ConsumableWarningVO> warnings = consumableService.listLowStockWarnings();
        return Result.success(warnings);
    }

    /**
     * 更新耗材库存
     * 
     * @param id 耗材ID
     * @param quantity 变动数量（正数为增加，负数为减少）
     * @return 操作结果
     */
    @PutMapping("/{id}/stock")
    @RequireRole({SystemConstants.ROLE_ADMIN, "manager"})
    public Result<Void> updateStock(@PathVariable Long id, @RequestParam Integer quantity) {
        log.info("更新耗材库存，ID：{}，变动数量：{}", id, quantity);
        consumableService.updateStock(id, quantity);
        return Result.success();
    }

    /**
     * 处理库存预警
     * 
     * @param warningId 预警ID
     * @return 操作结果
     */
    @PutMapping("/warnings/{warningId}")
    @RequireRole({SystemConstants.ROLE_ADMIN, "manager"})
    public Result<Void> handleWarning(@PathVariable Long warningId) {
        log.info("处理库存预警，预警ID：{}", warningId);
        consumableService.handleWarning(warningId);
        return Result.success();
    }

    /**
     * 分页查询耗材预警记录
     * 
     * @param consumableName 耗材名称
     * @param status 处理状态
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 分页结果
     */
    @GetMapping("/warnings/list")
    @RequireRole({SystemConstants.ROLE_ADMIN, "manager"})
    public Result<PageResult<ConsumableWarningVO>> listWarnings(
            @RequestParam(required = false) String consumableName,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        log.info("分页查询耗材预警记录");
        PageResult<ConsumableWarningVO> result = consumableService.listWarnings(consumableName, status, pageNum, pageSize);
        return Result.success(result);
    }

}