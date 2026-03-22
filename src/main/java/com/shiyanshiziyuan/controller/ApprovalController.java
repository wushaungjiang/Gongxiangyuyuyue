package com.shiyanshiziyuan.controller;

import com.shiyanshiziyuan.annotation.RequireRole;
import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.common.Result;
import com.shiyanshiziyuan.constant.SystemConstants;
import com.shiyanshiziyuan.dto.ApprovalDTO;
import com.shiyanshiziyuan.dto.ApprovalRecordVO;
import com.shiyanshiziyuan.dto.BatchApprovalDTO;
import com.shiyanshiziyuan.service.ApprovalService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 预约审批控制器
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@RestController
@RequestMapping("/api/approvals")
@RequiredArgsConstructor
public class ApprovalController {

    private final ApprovalService approvalService;

    /**
     * 查询待审批列表
     * 
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 待审批列表
     */
    @GetMapping("/pending")
    @RequireRole({SystemConstants.ROLE_ADMIN, SystemConstants.ROLE_TEACHER})
    public Result<PageResult<ApprovalRecordVO>> listPendingApprovals(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        log.info("查询待审批列表，页码：{}，每页大小：{}", pageNum, pageSize);
        PageResult<ApprovalRecordVO> result = approvalService.listPendingApprovals(pageNum, pageSize);
        return Result.success(result);
    }

    /**
     * 审批预约申请
     * 
     * @param dto 审批DTO
     * @param request HTTP请求
     * @return 操作结果
     */
    @PostMapping
    @RequireRole({SystemConstants.ROLE_ADMIN, SystemConstants.ROLE_TEACHER})
    public Result<Void> approveReservation(@Valid @RequestBody ApprovalDTO dto, HttpServletRequest request) {
        // 从请求中获取当前用户信息
        Claims claims = (Claims) request.getAttribute("claims");
        Long userId = claims.get("userId", Long.class);
        String userName = claims.get("userName", String.class);
        
        log.info("审批预约申请，预约ID：{}，审批人：{}", dto.getReservationId(), userName);
        approvalService.approveReservation(dto, userId, userName);
        return Result.success();
    }

    /**
     * 批量审批预约申请
     * 
     * @param dto 批量审批DTO
     * @param request HTTP请求
     * @return 操作结果
     */
    @PostMapping("/batch")
    @RequireRole({SystemConstants.ROLE_ADMIN, SystemConstants.ROLE_TEACHER})
    public Result<Void> batchApproveReservations(@Valid @RequestBody BatchApprovalDTO dto, HttpServletRequest request) {
        // 从请求中获取当前用户信息
        Claims claims = (Claims) request.getAttribute("claims");
        Long userId = claims.get("userId", Long.class);
        String userName = claims.get("userName", String.class);
        
        log.info("批量审批预约申请，数量：{}，审批人：{}", dto.getReservationIds().size(), userName);
        approvalService.batchApproveReservations(dto, userId, userName);
        return Result.success();
    }

    /**
     * 查询审批记录列表
     * 
     * @param reservationId 预约ID
     * @return 审批记录列表
     */
    @GetMapping("/records/{reservationId}")
    public Result<List<ApprovalRecordVO>> listApprovalRecords(@PathVariable Long reservationId) {
        log.info("查询预约审批记录，预约ID：{}", reservationId);
        List<ApprovalRecordVO> records = approvalService.listApprovalRecords(reservationId);
        return Result.success(records);
    }

    /**
     * 查询我的审批记录
     * 
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param request HTTP请求
     * @return 审批记录列表
     */
    @GetMapping("/my")
    @RequireRole({SystemConstants.ROLE_ADMIN, SystemConstants.ROLE_TEACHER})
    public Result<PageResult<ApprovalRecordVO>> listMyApprovals(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            HttpServletRequest request) {
        // 从请求中获取当前用户ID
        Claims claims = (Claims) request.getAttribute("claims");
        Long userId = claims.get("userId", Long.class);
        
        log.info("查询我的审批记录，用户ID：{}，页码：{}，每页大小：{}", userId, pageNum, pageSize);
        PageResult<ApprovalRecordVO> result = approvalService.listMyApprovals(userId, pageNum, pageSize);
        return Result.success(result);
    }

}