package com.shiyanshiziyuan.controller;

import com.shiyanshiziyuan.annotation.RequireRole;
import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.common.Result;
import com.shiyanshiziyuan.constant.SystemConstants;
import com.shiyanshiziyuan.dto.ReservationCreateDTO;
import com.shiyanshiziyuan.dto.ReservationQueryDTO;
import com.shiyanshiziyuan.dto.ReservationVO;
import com.shiyanshiziyuan.service.ReservationService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 预约申请控制器
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;
    
    @Value("${jwt.secret}")
    private String jwtSecret;

    /**
     * 提交预约申请
     * 
     * @param dto 预约申请DTO
     * @param token JWT令牌
     * @return 预约ID
     */
    @PostMapping
    public Result<Long> submitReservation(@Valid @RequestBody ReservationCreateDTO dto,
                                         @RequestHeader("Authorization") String token) {
        log.info("提交预约申请，资源类型：{}，资源ID：{}", dto.getResourceType(), dto.getResourceId());
        
        // 解析JWT令牌获取用户信息
        Claims claims = Jwts.parser()
                .verifyWith(io.jsonwebtoken.security.Keys.hmacShaKeyFor(jwtSecret.getBytes()))
                .build()
                .parseSignedClaims(token.replace("Bearer ", ""))
                .getPayload();
        
        Long userId = claims.get("userId", Long.class);
        Long deptId = claims.get("deptId", Long.class);
        
        Long reservationId = reservationService.submitReservation(dto, userId, deptId);
        return Result.success(reservationId);
    }

    /**
     * 取消预约申请
     * 
     * @param id 预约ID
     * @param token JWT令牌
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<Void> cancelReservation(@PathVariable Long id,
                                         @RequestHeader("Authorization") String token) {
        log.info("取消预约申请，预约ID：{}", id);
        
        // 解析JWT令牌获取用户ID
        Claims claims = Jwts.parser()
                .verifyWith(io.jsonwebtoken.security.Keys.hmacShaKeyFor(jwtSecret.getBytes()))
                .build()
                .parseSignedClaims(token.replace("Bearer ", ""))
                .getPayload();
        
        Long userId = claims.get("userId", Long.class);
        reservationService.cancelReservation(id, userId);
        
        return Result.success();
    }

    /**
     * 查询预约详情
     * 
     * @param id 预约ID
     * @return 预约详情
     */
    @GetMapping("/{id}")
    public Result<ReservationVO> getReservationById(@PathVariable Long id) {
        log.info("查询预约详情，预约ID：{}", id);
        ReservationVO vo = reservationService.getReservationById(id);
        return Result.success(vo);
    }

    /**
     * 分页查询预约列表
     * 
     * @param dto 查询条件DTO
     * @return 预约列表
     */
    @GetMapping
    public Result<PageResult<ReservationVO>> listReservations(ReservationQueryDTO dto) {
        log.info("分页查询预约列表，条件：{}", dto);
        PageResult<ReservationVO> result = reservationService.listReservations(dto);
        return Result.success(result);
    }

    /**
     * 查询我的预约列表
     * 
     * @param token JWT令牌
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 预约列表
     */
    @GetMapping("/my")
    public Result<PageResult<ReservationVO>> listMyReservations(
            @RequestHeader("Authorization") String token,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        log.info("查询我的预约列表");
        
        // 解析JWT令牌获取用户ID
        Claims claims = Jwts.parser()
                .verifyWith(io.jsonwebtoken.security.Keys.hmacShaKeyFor(jwtSecret.getBytes()))
                .build()
                .parseSignedClaims(token.replace("Bearer ", ""))
                .getPayload();
        
        Long userId = claims.get("userId", Long.class);
        PageResult<ReservationVO> result = reservationService.listMyReservations(userId, pageNum, pageSize);
        
        return Result.success(result);
    }

    /**
     * 查询可用资源列表
     * 
     * @param resourceType 资源类型
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param deptId 院系ID（可选）
     * @param categoryId 分类ID（可选）
     * @return 可用资源列表
     */
    @GetMapping("/available")
    public Result<List<ReservationVO>> listAvailableResources(
            @RequestParam String resourceType,
            @RequestParam LocalDateTime startTime,
            @RequestParam LocalDateTime endTime,
            @RequestParam(required = false) Long deptId,
            @RequestParam(required = false) Long categoryId) {
        log.info("查询可用资源，资源类型：{}，开始时间：{}，结束时间：{}", resourceType, startTime, endTime);
        
        List<ReservationVO> list = reservationService.listAvailableResources(
                resourceType, startTime, endTime, deptId, categoryId);
        
        return Result.success(list);
    }

    /**
     * 检查预约时间冲突
     * 
     * @param resourceId 资源ID
     * @param resourceType 资源类型
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 是否冲突
     */
    @GetMapping("/check-conflict")
    public Result<Boolean> checkTimeConflict(
            @RequestParam Long resourceId,
            @RequestParam String resourceType,
            @RequestParam LocalDateTime startTime,
            @RequestParam LocalDateTime endTime) {
        log.info("检查预约时间冲突，资源ID：{}，资源类型：{}", resourceId, resourceType);
        
        boolean hasConflict = reservationService.checkTimeConflict(
                resourceId, resourceType, startTime, endTime, null);
        
        return Result.success(hasConflict);
    }

    /**
     * 强制取消预约（管理员）
     * 
     * @param id 预约ID
     * @param reason 取消原因
     * @return 操作结果
     */
    @DeleteMapping("/{id}/force")
    @RequireRole(SystemConstants.ROLE_ADMIN)
    public Result<Void> forceCancelReservation(
            @PathVariable Long id,
            @RequestParam String reason) {
        log.info("强制取消预约，预约ID：{}，原因：{}", id, reason);
        reservationService.forceCancelReservation(id, reason);
        return Result.success();
    }

    /**
     * 调整预约时间（管理员/教师）
     * 
     * @param id 预约ID
     * @param startTime 新开始时间
     * @param endTime 新结束时间
     * @return 操作结果
     */
    @PutMapping("/{id}/adjust-time")
    @RequireRole({SystemConstants.ROLE_ADMIN, SystemConstants.ROLE_TEACHER})
    public Result<Void> adjustReservationTime(
            @PathVariable Long id,
            @RequestParam LocalDateTime startTime,
            @RequestParam LocalDateTime endTime) {
        log.info("调整预约时间，预约ID：{}，新时间：{} - {}", id, startTime, endTime);
        reservationService.adjustReservationTime(id, startTime, endTime);
        return Result.success();
    }

    /**
     * 发送超时提醒
     * 
     * @param id 预约ID
     * @return 操作结果
     */
    @PostMapping("/{id}/send-reminder")
    public Result<Void> sendTimeoutReminder(@PathVariable Long id) {
        log.info("发送超时提醒，预约ID：{}", id);
        reservationService.sendTimeoutReminder(id);
        return Result.success();
    }

    /**
     * 标记预约超时
     * 
     * @param id 预约ID
     * @return 操作结果
     */
    @PutMapping("/{id}/timeout")
    public Result<Void> markAsTimeout(@PathVariable Long id) {
        log.info("标记预约超时，预约ID：{}", id);
        reservationService.markAsTimeout(id);
        return Result.success();
    }

    /**
     * 完成预约
     * 
     * @param id 预约ID
     * @return 操作结果
     */
    @PutMapping("/{id}/complete")
    public Result<Void> completeReservation(@PathVariable Long id) {
        log.info("完成预约，预约ID：{}", id);
        reservationService.completeReservation(id);
        return Result.success();
    }

}