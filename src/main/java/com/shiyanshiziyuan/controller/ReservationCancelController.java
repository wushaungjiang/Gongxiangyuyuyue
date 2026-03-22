package com.shiyanshiziyuan.controller;

import com.shiyanshiziyuan.common.Result;
import com.shiyanshiziyuan.service.ReservationCancelService;
import com.shiyanshiziyuan.common.util.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 预约取消Controller
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationCancelController {
    
    private final ReservationCancelService reservationCancelService;
    private final JwtUtils jwtUtils;
    
    /**
     * 取消场地预约
     */
    @PostMapping("/venue/{id}/cancel")
    public Result<Void> cancelVenueReservation(
            @PathVariable Long id,
            @RequestBody Map<String, String> params,
            HttpServletRequest request) {
        
        Long userId = getCurrentUserId(request);
        String reason = params.get("reason");
        
        return reservationCancelService.cancelVenueReservation(id, userId, reason);
    }
    
    /**
     * 取消设备预约
     */
    @PostMapping("/equipment/{id}/cancel")
    public Result<Void> cancelEquipmentReservation(
            @PathVariable Long id,
            @RequestBody Map<String, String> params,
            HttpServletRequest request) {
        
        Long userId = getCurrentUserId(request);
        String reason = params.get("reason");
        
        return reservationCancelService.cancelEquipmentReservation(id, userId, reason);
    }
    
    /**
     * 取消耗材预约
     */
    @PostMapping("/consumable/{id}/cancel")
    public Result<Void> cancelConsumableReservation(
            @PathVariable Long id,
            @RequestBody Map<String, String> params,
            HttpServletRequest request) {
        
        Long userId = getCurrentUserId(request);
        String reason = params.get("reason");
        
        return reservationCancelService.cancelConsumableReservation(id, userId, reason);
    }
    
    /**
     * 强制取消场地预约（管理员）
     */
    @PostMapping("/venue/{id}/force-cancel")
    public Result<Void> forceCancelVenueReservation(
            @PathVariable Long id,
            @RequestBody Map<String, String> params,
            HttpServletRequest request) {
        
        Long operatorId = getCurrentUserId(request);
        String reason = params.get("reason");
        
        return reservationCancelService.forceCancelVenueReservation(id, operatorId, reason);
    }
    
    /**
     * 强制取消设备预约（管理员）
     */
    @PostMapping("/equipment/{id}/force-cancel")
    public Result<Void> forceCancelEquipmentReservation(
            @PathVariable Long id,
            @RequestBody Map<String, String> params,
            HttpServletRequest request) {
        
        Long operatorId = getCurrentUserId(request);
        String reason = params.get("reason");
        
        return reservationCancelService.forceCancelEquipmentReservation(id, operatorId, reason);
    }
    
    /**
     * 强制取消耗材预约（管理员）
     */
    @PostMapping("/consumable/{id}/force-cancel")
    public Result<Void> forceCancelConsumableReservation(
            @PathVariable Long id,
            @RequestBody Map<String, String> params,
            HttpServletRequest request) {
        
        Long operatorId = getCurrentUserId(request);
        String reason = params.get("reason");
        
        return reservationCancelService.forceCancelConsumableReservation(id, operatorId, reason);
    }
    
    /**
     * 检查是否可以取消预约
     */
    @GetMapping("/{type}/{id}/can-cancel")
    public Result<Boolean> canCancel(
            @PathVariable String type,
            @PathVariable Long id,
            HttpServletRequest request) {
        
        Long userId = getCurrentUserId(request);
        boolean canCancel = reservationCancelService.canCancel(id, type.toUpperCase(), userId);
        return Result.success(canCancel);
    }
    
    private Long getCurrentUserId(HttpServletRequest request) {
        return jwtUtils.getCurrentUserId(request);
    }
}