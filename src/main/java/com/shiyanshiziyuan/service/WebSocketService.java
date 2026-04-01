package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.dto.ReminderMessageDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * WebSocket消息推送服务
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Service
public class WebSocketService {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    /**
     * 发送预约提醒给指定用户
     */
    public void sendReminderToUser(Long userId, ReminderMessageDTO message) {
        messagingTemplate.convertAndSendToUser(
                userId.toString(),
                "/queue/reminder",
                message
        );
    }

    /**
     * 发送预约状态变更通知
     */
    public void sendReservationStatusChange(Long userId, Long reservationId, String status, String message) {
        Map<String, Object> data = new HashMap<>();
        data.put("reservationId", reservationId);
        data.put("status", status);
        data.put("message", message);
        data.put("timestamp", System.currentTimeMillis());

        messagingTemplate.convertAndSendToUser(
                userId.toString(),
                "/queue/reservation-status",
                data
        );
    }

    /**
     * 发送系统公告
     */
    public void sendAnnouncement(Long announcementId, String title, String content) {
        Map<String, Object> data = new HashMap<>();
        data.put("announcementId", announcementId);
        data.put("title", title);
        data.put("content", content);
        data.put("timestamp", System.currentTimeMillis());

        messagingTemplate.convertAndSend("/topic/announcement", data);
    }

    /**
     * 发送库存预警（增强版，支持多种通知渠道）
     */
    public void sendStockAlert(Long consumableId, String consumableName, Integer currentStock, Integer minStock) {
        Map<String, Object> data = new HashMap<>();
        data.put("consumableId", consumableId);
        data.put("consumableName", consumableName);
        data.put("currentStock", currentStock);
        data.put("minStock", minStock);
        data.put("timestamp", System.currentTimeMillis());

        // 发送给所有管理员和教师
        messagingTemplate.convertAndSend("/topic/stock-alert", data);
    }

    /**
     * 发送库存预警给指定用户
     * 
     * @param userId 接收人 ID
     * @param consumableId 耗材 ID
     * @param consumableName 耗材名称
     * @param currentStock 当前库存
     * @param threshold 预警阈值
     * @param unit 单位
     * @param warningLevel 预警级别
     */
    public void sendStockWarningToUser(Long userId, Long consumableId, String consumableName, 
                                       Integer currentStock, Integer threshold, String unit,
                                       String warningLevel) {
        String content = String.format("【库存预警】%s库存不足，当前库存：%d%s，预警阈值：%d%s，请及时处理。",
                consumableName, currentStock, unit != null ? unit : "", threshold, unit != null ? unit : "");
        
        Map<String, Object> data = new HashMap<>();
        data.put("type", "STOCK_WARNING");
        data.put("consumableId", consumableId);
        data.put("consumableName", consumableName);
        data.put("currentStock", currentStock);
        data.put("threshold", threshold);
        data.put("unit", unit);
        data.put("warningLevel", warningLevel);
        data.put("title", "库存预警通知");
        data.put("content", content);
        data.put("timestamp", System.currentTimeMillis());

        messagingTemplate.convertAndSendToUser(
                userId.toString(),
                "/queue/notification",
                data
        );
    }

    /**
     * 发送设备维护提醒
     */
    public void sendMaintenanceAlert(Long equipmentId, String equipmentName, String message) {
        Map<String, Object> data = new HashMap<>();
        data.put("equipmentId", equipmentId);
        data.put("equipmentName", equipmentName);
        data.put("message", message);
        data.put("timestamp", System.currentTimeMillis());

        messagingTemplate.convertAndSend("/topic/maintenance-alert", data);
    }

    /**
     * 发送待审核提醒给教师/管理员
     */
    public void sendPendingApprovalNotice(Long userId, Integer pendingCount) {
        Map<String, Object> data = new HashMap<>();
        data.put("pendingCount", pendingCount);
        data.put("timestamp", System.currentTimeMillis());

        messagingTemplate.convertAndSendToUser(
                userId.toString(),
                "/queue/pending-approval",
                data
        );
    }

    /**
     * 发送消息给指定用户（兼容方法）
     */
    public void sendToUser(Long userId, Object message) {
        messagingTemplate.convertAndSendToUser(
                userId.toString(),
                "/queue/message",
                message
        );
    }

    /**
     * 发送通知给指定用户
     */
    public void sendNotification(Long userId, String title, String content, String type) {
        Map<String, Object> data = new HashMap<>();
        data.put("title", title);
        data.put("content", content);
        data.put("type", type);
        data.put("timestamp", System.currentTimeMillis());

        messagingTemplate.convertAndSendToUser(
                userId.toString(),
                "/queue/notification",
                data
        );
    }

    /**
     * 发送系统通知给指定用户
     */
    public void sendSystemNotice(Long userId, String title, String content) {
        sendNotification(userId, title, content, "system");
    }
}