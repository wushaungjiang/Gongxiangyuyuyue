package com.shiyanshiziyuan.controller;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.common.Result;
import com.shiyanshiziyuan.dto.ConsumableReservationRequestDTO;
import com.shiyanshiziyuan.dto.ConsumableReservationResponseDTO;
import com.shiyanshiziyuan.service.ConsumableReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/**
 * 耗材预约控制器
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@RestController
@RequestMapping("/api/consumable-reservation")
public class ConsumableReservationController {

    @Autowired
    private ConsumableReservationService consumableReservationService;

    /**
     * 创建耗材预约
     * 
     * @param requestDTO 预约请求
     * @return 预约ID
     */
    @PostMapping
    public Result<Long> createReservation(@RequestBody ConsumableReservationRequestDTO requestDTO) {
        Long reservationId = consumableReservationService.createReservation(requestDTO);
        return Result.success(reservationId);
    }

    /**
     * 取消预约
     * 
     * @param reservationId 预约ID
     * @param cancelReason 取消原因
     * @return 操作结果
     */
    @PutMapping("/{reservationId}/cancel")
    public Result<Void> cancelReservation(
            @PathVariable Long reservationId,
            @RequestParam(required = false) String cancelReason) {
        consumableReservationService.cancelReservation(reservationId, cancelReason);
        return Result.success();
    }

    /**
     * 审批预约（教师/管理员）
     * 
     * @param reservationId 预约ID
     * @param approved 是否通过
     * @param comment 审批意见
     * @return 操作结果
     */
    @PutMapping("/{reservationId}/approve")
    public Result<Void> approveReservation(
            @PathVariable Long reservationId,
            @RequestParam Boolean approved,
            @RequestParam(required = false) String comment) {
        consumableReservationService.approveReservation(reservationId, approved, comment);
        return Result.success();
    }

    /**
     * 完成预约（领用确认）
     * 
     * @param reservationId 预约ID
     * @return 操作结果
     */
    @PutMapping("/{reservationId}/complete")
    public Result<Void> completeReservation(@PathVariable Long reservationId) {
        consumableReservationService.completeReservation(reservationId);
        return Result.success();
    }

    /**
     * 查询我的预约
     * 
     * @param consumableName 耗材名称（可选）
     * @param status 状态（可选）
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 预约列表
     */
    @GetMapping("/my")
    public Result<PageResult<ConsumableReservationResponseDTO>> getMyReservations(
            @RequestParam(required = false) String consumableName,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<ConsumableReservationResponseDTO> result = 
                consumableReservationService.getMyReservations(consumableName, status, pageNum, pageSize);
        return Result.success(result);
    }

    /**
     * 查询待审批的预约列表（教师/管理员）
     * 
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 预约列表
     */
    @GetMapping("/pending")
    public Result<PageResult<ConsumableReservationResponseDTO>> getPendingReservations(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<ConsumableReservationResponseDTO> result = 
                consumableReservationService.getPendingReservations(pageNum, pageSize);
        return Result.success(result);
    }

    /**
     * 多条件查询预约记录（管理员）
     * 
     * @param userName 用户姓名
     * @param consumableName 耗材名称
     * @param status 状态
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param page 页码
     * @param size 每页大小
     * @return 预约列表
     */
    @GetMapping("/search")
    public Result<PageResult<ConsumableReservationResponseDTO>> searchReservations(
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) String consumableName,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        PageResult<ConsumableReservationResponseDTO> result = 
                consumableReservationService.searchReservations(
                        userName, consumableName, status, startTime, endTime, page, size);
        return Result.success(result);
    }

    /**
     * 获取预约详情
     * 
     * @param reservationId 预约ID
     * @return 预约详情
     */
    @GetMapping("/{reservationId}")
    public Result<ConsumableReservationResponseDTO> getReservationDetail(
            @PathVariable Long reservationId) {
        ConsumableReservationResponseDTO detail = 
                consumableReservationService.getReservationDetail(reservationId);
        return Result.success(detail);
    }

}