package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.common.Result;
import com.shiyanshiziyuan.entity.*;
import com.shiyanshiziyuan.interceptor.entity.ConsumableDO;
import com.shiyanshiziyuan.interceptor.entity.ConsumableReservationDO;
import com.shiyanshiziyuan.interceptor.entity.OperationLogDO;
import com.shiyanshiziyuan.interceptor.entity.ReservationDO;
import com.shiyanshiziyuan.repository.*;
import com.shiyanshiziyuan.service.ReservationCancelService;
import com.shiyanshiziyuan.service.WebSocketService;
import com.shiyanshiziyuan.dto.ReminderMessageDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 预约取消服务实现
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationCancelServiceImpl implements ReservationCancelService {
    
    private final ReservationRepository reservationRepository;
    private final ConsumableReservationRepository consumableReservationRepository;
    private final ConsumableRepository consumableRepository;
    private final OperationLogRepository operationLogRepository;
    private final WebSocketService webSocketService;
    
    @Override
    @Transactional
    public Result<Void> cancelVenueReservation(Long reservationId, Long userId, String reason) {
        ReservationDO reservation = reservationRepository.findById(reservationId)
                .orElse(null);
        
        if (reservation == null) {
            return Result.error("预约不存在");
        }
        
        if (!reservation.getUserId().equals(userId)) {
            return Result.error("无权取消此预约");
        }
        
        if (!canCancel(reservationId, "VENUE", userId)) {
            return Result.error("当前状态不允许取消");
        }
        
        // 更新预约状态
        reservation.setStatus("CANCELLED");
        reservation.setCancelReason(reason);
        reservation.setCancelTime(LocalDateTime.now());
        reservation.setCancelledById(userId);
        reservationRepository.save(reservation);
        
        // 记录操作日志
        saveOperationLog(userId, "CANCEL", "VENUE_RESERVATION", reservationId, 
                "取消场地预约：" + reservation.getResourceName() + "，原因：" + reason);
        
        log.info("用户 {} 取消场地预约 {}", userId, reservationId);
        return Result.success(null);
    }
    
    @Override
    @Transactional
    public Result<Void> cancelEquipmentReservation(Long reservationId, Long userId, String reason) {
        ReservationDO reservation = reservationRepository.findById(reservationId)
                .orElse(null);
        
        if (reservation == null) {
            return Result.error("预约不存在");
        }
        
        if (!reservation.getUserId().equals(userId)) {
            return Result.error("无权取消此预约");
        }
        
        if (!canCancel(reservationId, "EQUIPMENT", userId)) {
            return Result.error("当前状态不允许取消");
        }
        
        // 更新预约状态
        reservation.setStatus("CANCELLED");
        reservation.setCancelReason(reason);
        reservation.setCancelTime(LocalDateTime.now());
        reservation.setCancelledById(userId);
        reservationRepository.save(reservation);
        
        // 记录操作日志
        saveOperationLog(userId, "CANCEL", "EQUIPMENT_RESERVATION", reservationId, 
                "取消设备预约：" + reservation.getResourceName() + "，原因：" + reason);
        
        log.info("用户 {} 取消设备预约 {}", userId, reservationId);
        return Result.success(null);
    }
    
    @Override
    @Transactional
    public Result<Void> cancelConsumableReservation(Long reservationId, Long userId, String reason) {
        ConsumableReservationDO reservation = consumableReservationRepository.findById(reservationId)
                .orElse(null);
        
        if (reservation == null) {
            return Result.error("预约不存在");
        }
        
        if (!reservation.getUserId().equals(userId)) {
            return Result.error("无权取消此预约");
        }
        
        // 只有待审核状态才能取消
        if (!"PENDING".equals(reservation.getStatus())) {
            return Result.error("当前状态不允许取消");
        }
        
        // 更新预约状态
        reservation.setStatus("CANCELLED");
        reservation.setCancelReason(reason);
        reservation.setCancelTime(LocalDateTime.now());
        reservation.setCancelledById(userId);
        consumableReservationRepository.save(reservation);
        
        // 恢复库存
        ConsumableDO consumable = consumableRepository.findById(reservation.getConsumableId()).orElse(null);
        if (consumable != null) {
            consumable.setStock(consumable.getStock() + reservation.getQuantity());
            consumableRepository.save(consumable);
        }
        
        // 记录操作日志
        saveOperationLog(userId, "CANCEL", "CONSUMABLE_RESERVATION", reservationId, 
                "取消耗材预约：" + reservation.getConsumableName() + "，原因：" + reason);
        
        log.info("用户 {} 取消耗材预约 {}", userId, reservationId);
        return Result.success(null);
    }
    
    @Override
    @Transactional
    public Result<Void> forceCancelVenueReservation(Long reservationId, Long operatorId, String reason) {
        ReservationDO reservation = reservationRepository.findById(reservationId)
                .orElse(null);
        
        if (reservation == null) {
            return Result.error("预约不存在");
        }
        
        String oldStatus = reservation.getStatus();
        
        // 更新预约状态
        reservation.setStatus("FORCE_CANCELLED");
        reservation.setCancelReason("[管理员强制取消] " + reason);
        reservation.setCancelTime(LocalDateTime.now());
        reservation.setCancelledById(operatorId);
        reservationRepository.save(reservation);
        
        // 发送通知给用户
        ReminderMessageDTO message = ReminderMessageDTO.builder()
                .type("CANCELLED")
                .reminderType("CANCELLED")
                .message(String.format("您的场地预约【%s】已被管理员取消。原因：%s", 
                        reservation.getResourceName(), reason))
                .reservationId(reservationId)
                .reservationType("VENUE")
                .createTime(LocalDateTime.now())
                .build();
        
        webSocketService.sendToUser(reservation.getUserId(), message);
        
        // 记录操作日志
        saveOperationLog(operatorId, "FORCE_CANCEL", "VENUE_RESERVATION", reservationId, 
                "强制取消场地预约：" + reservation.getResourceName() + "，原因：" + reason);
        
        log.info("管理员 {} 强制取消场地预约 {}", operatorId, reservationId);
        return Result.success(null);
    }
    
    @Override
    @Transactional
    public Result<Void> forceCancelEquipmentReservation(Long reservationId, Long operatorId, String reason) {
        ReservationDO reservation = reservationRepository.findById(reservationId)
                .orElse(null);
        
        if (reservation == null) {
            return Result.error("预约不存在");
        }
        
        // 更新预约状态
        reservation.setStatus("FORCE_CANCELLED");
        reservation.setCancelReason("[管理员强制取消] " + reason);
        reservation.setCancelTime(LocalDateTime.now());
        reservation.setCancelledById(operatorId);
        reservationRepository.save(reservation);
        
        // 发送通知给用户
        ReminderMessageDTO message = ReminderMessageDTO.builder()
                .type("CANCELLED")
                .reminderType("CANCELLED")
                .message(String.format("您的设备预约【%s】已被管理员取消。原因：%s", 
                        reservation.getResourceName(), reason))
                .reservationId(reservationId)
                .reservationType("EQUIPMENT")
                .createTime(LocalDateTime.now())
                .build();
        
        webSocketService.sendToUser(reservation.getUserId(), message);
        
        // 记录操作日志
        saveOperationLog(operatorId, "FORCE_CANCEL", "EQUIPMENT_RESERVATION", reservationId, 
                "强制取消设备预约：" + reservation.getResourceName() + "，原因：" + reason);
        
        log.info("管理员 {} 强制取消设备预约 {}", operatorId, reservationId);
        return Result.success(null);
    }
    
    @Override
    @Transactional
    public Result<Void> forceCancelConsumableReservation(Long reservationId, Long operatorId, String reason) {
        ConsumableReservationDO reservation = consumableReservationRepository.findById(reservationId)
                .orElse(null);
        
        if (reservation == null) {
            return Result.error("预约不存在");
        }
        
        // 更新预约状态
        reservation.setStatus("FORCE_CANCELLED");
        reservation.setCancelReason("[管理员强制取消] " + reason);
        reservation.setCancelTime(LocalDateTime.now());
        reservation.setCancelledById(operatorId);
        consumableReservationRepository.save(reservation);
        
        // 恢复库存
        ConsumableDO consumable = consumableRepository.findById(reservation.getConsumableId()).orElse(null);
        if (consumable != null) {
            consumable.setStock(consumable.getStock() + reservation.getQuantity());
            consumableRepository.save(consumable);
        }
        
        // 发送通知给用户
        ReminderMessageDTO message = ReminderMessageDTO.builder()
                .type("CANCELLED")
                .reminderType("CANCELLED")
                .message(String.format("您的耗材预约【%s】已被管理员取消。原因：%s", 
                        reservation.getConsumableName(), reason))
                .reservationId(reservationId)
                .reservationType("CONSUMABLE")
                .createTime(LocalDateTime.now())
                .build();
        
        webSocketService.sendToUser(reservation.getUserId(), message);
        
        // 记录操作日志
        saveOperationLog(operatorId, "FORCE_CANCEL", "CONSUMABLE_RESERVATION", reservationId, 
                "强制取消耗材预约：" + reservation.getConsumableName() + "，原因：" + reason);
        
        log.info("管理员 {} 强制取消耗材预约 {}", operatorId, reservationId);
        return Result.success(null);
    }
    
    @Override
    public boolean canCancel(Long reservationId, String type, Long userId) {
        if ("CONSUMABLE".equals(type)) {
            ConsumableReservationDO reservation = consumableReservationRepository.findById(reservationId).orElse(null);
            if (reservation == null || !reservation.getUserId().equals(userId)) {
                return false;
            }
            return "PENDING".equals(reservation.getStatus());
        } else {
            ReservationDO reservation = reservationRepository.findById(reservationId).orElse(null);
            if (reservation == null || !reservation.getUserId().equals(userId)) {
                return false;
            }
            // 待审核或已通过状态可以取消
            return "PENDING".equals(reservation.getStatus()) || "APPROVED".equals(reservation.getStatus());
        }
    }
    
    private void saveOperationLog(Long userId, String operation, String resourceType, Long resourceId, String description) {
        OperationLogDO operationLog = new OperationLogDO();
        operationLog.setUserId(userId);
        operationLog.setOperationType(operation);
        operationLog.setOperationDesc("[" + resourceType + "] " + description);
        operationLogRepository.save(operationLog);
    }
}