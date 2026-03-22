package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.common.Result;

/**
 * 预约取消服务接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
public interface ReservationCancelService {
    
    /**
     * 取消场地预约
     * 
     * @param reservationId 预约ID
     * @param userId 用户ID
     * @param reason 取消原因
     * @return 操作结果
     */
    Result<Void> cancelVenueReservation(Long reservationId, Long userId, String reason);
    
    /**
     * 取消设备预约
     * 
     * @param reservationId 预约ID
     * @param userId 用户ID
     * @param reason 取消原因
     * @return 操作结果
     */
    Result<Void> cancelEquipmentReservation(Long reservationId, Long userId, String reason);
    
    /**
     * 取消耗材预约
     * 
     * @param reservationId 预约ID
     * @param userId 用户ID
     * @param reason 取消原因
     * @return 操作结果
     */
    Result<Void> cancelConsumableReservation(Long reservationId, Long userId, String reason);
    
    /**
     * 强制取消场地预约（管理员）
     * 
     * @param reservationId 预约ID
     * @param operatorId 操作人ID
     * @param reason 取消原因
     * @return 操作结果
     */
    Result<Void> forceCancelVenueReservation(Long reservationId, Long operatorId, String reason);
    
    /**
     * 强制取消设备预约（管理员）
     * 
     * @param reservationId 预约ID
     * @param operatorId 操作人ID
     * @param reason 取消原因
     * @return 操作结果
     */
    Result<Void> forceCancelEquipmentReservation(Long reservationId, Long operatorId, String reason);
    
    /**
     * 强制取消耗材预约（管理员）
     * 
     * @param reservationId 预约ID
     * @param operatorId 操作人ID
     * @param reason 取消原因
     * @return 操作结果
     */
    Result<Void> forceCancelConsumableReservation(Long reservationId, Long operatorId, String reason);
    
    /**
     * 检查是否可以取消预约
     * 
     * @param reservationId 预约ID
     * @param type 预约类型
     * @param userId 用户ID
     * @return 是否可以取消
     */
    boolean canCancel(Long reservationId, String type, Long userId);
}