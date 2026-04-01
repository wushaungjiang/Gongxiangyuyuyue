package com.shiyanshiziyuan.controller;

import com.shiyanshiziyuan.common.Result;
import com.shiyanshiziyuan.dto.NotificationDTO;
import com.shiyanshiziyuan.interceptor.entity.UserDO;
import com.shiyanshiziyuan.repository.NotificationLogRepository;
import com.shiyanshiziyuan.service.NotificationService;
import com.shiyanshiziyuan.common.util.UserContextUtil;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 通知管理 Controller
 */
@RestController
@RequestMapping("/api/notification")
public class NotificationController {

    @Resource
    private NotificationService notificationService;

    @Resource
    private NotificationLogRepository notificationLogRepository;

    /**
     * 发送测试通知
     */
    @PostMapping("/test")
    public Result<String> sendTest() {
        UserDO currentUser = UserContextUtil.getCurrentUser();
        if (currentUser == null) {
            return Result.error("用户未登录");
        }

        // 发送测试通知到所有启用的渠道
        notificationService.sendInAppNotification(
            currentUser.getId(),
            "测试通知",
            "这是一条测试通知，用于验证通知系统是否正常工作。",
            "SYSTEM"
        );

        if (notificationService.isEmailEnabled()) {
            notificationService.sendEmailNotification(
                currentUser.getEmail(),
                "测试通知 - 实验室管理系统",
                "您好！\n\n这是一条测试通知，用于验证邮件通知功能是否正常工作。\n\n实验室管理系统"
            );
        }

        return Result.success("测试通知已发送");
    }

    /**
     * 获取用户的通知偏好设置
     */
    @GetMapping("/preference")
    public Result<Map<String, Object>> getUserNotificationPreference() {
        UserDO currentUser = UserContextUtil.getCurrentUser();
        if (currentUser == null) {
            return Result.error("用户未登录");
        }

        Map<String, Object> preference = new HashMap<>();
        preference.put("enableEmail", currentUser.getEnableEmailNotification() != null && currentUser.getEnableEmailNotification());
        preference.put("enableSms", currentUser.getEnableSmsNotification() != null && currentUser.getEnableSmsNotification());
        preference.put("enableInApp", currentUser.getEnableInAppNotification() != null && currentUser.getEnableInAppNotification());
        preference.put("enableWebSocket", currentUser.getEnableWebSocketNotification() != null && currentUser.getEnableWebSocketNotification());

        return Result.success(preference);
    }

    /**
     * 更新用户的通知偏好设置
     */
    @PutMapping("/preference")
    public Result<String> updateUserNotificationPreference(@RequestBody Map<String, Object> preference) {
        UserDO currentUser = UserContextUtil.getCurrentUser();
        if (currentUser == null) {
            return Result.error("用户未登录");
        }

        Boolean enableEmail = (Boolean) preference.get("enableEmail");
        Boolean enableSms = (Boolean) preference.get("enableSms");
        Boolean enableInApp = (Boolean) preference.get("enableInApp");
        Boolean enableWebSocket = (Boolean) preference.get("enableWebSocket");

        currentUser.setEnableEmailNotification(enableEmail);
        currentUser.setEnableSmsNotification(enableSms);
        currentUser.setEnableInAppNotification(enableInApp);
        currentUser.setEnableWebSocketNotification(enableWebSocket);

        // TODO: 保存用户设置
        // userRepository.update(currentUser);

        return Result.success("设置已更新");
    }

    /**
     * 获取通知日志列表
     */
    @GetMapping("/logs")
    public Result<Map<String, Object>> getNotificationLogs(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String channel,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String receiver,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {

        try {
            List<Map<String, Object>> logs = notificationLogRepository.findAll(
                type, channel, status, receiver, startDate, endDate, page, size);
            
            Long total = notificationLogRepository.countAll(
                type, channel, status, receiver, startDate, endDate);

            Map<String, Object> result = new HashMap<>();
            result.put("records", logs);
            result.put("total", total);
            result.put("page", page);
            result.put("size", size);

            return Result.success(result);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 标记通知为已读
     */
    @PutMapping("/{id}/read")
    public Result<String> markNotificationAsRead(@PathVariable Long id) {
        try {
            notificationLogRepository.markAsRead(id);
            return Result.success("已标记为已读");
        } catch (Exception e) {
            return Result.error("操作失败：" + e.getMessage());
        }
    }

    /**
     * 批量标记通知为已读
     */
    @PutMapping("/read-batch")
    public Result<String> markNotificationsAsRead(@RequestBody Map<String, List<Long>> data) {
        try {
            List<Long> ids = data.get("ids");
            if (ids == null || ids.isEmpty()) {
                return Result.error("请选择要标记的通知");
            }

            for (Long id : ids) {
                notificationLogRepository.markAsRead(id);
            }

            return Result.success("批量标记成功");
        } catch (Exception e) {
            return Result.error("操作失败：" + e.getMessage());
        }
    }

    /**
     * 获取未读通知数量
     */
    @GetMapping("/unread-count")
    public Result<Map<String, Object>> getUnreadCount() {
        UserDO currentUser = UserContextUtil.getCurrentUser();
        if (currentUser == null) {
            return Result.error("用户未登录");
        }

        Long count = notificationLogRepository.countUnread(currentUser.getId());
        
        Map<String, Object> result = new HashMap<>();
        result.put("count", count);

        return Result.success(result);
    }

    /**
     * 获取我的通知列表
     */
    @GetMapping("/my-notifications")
    public Result<Map<String, Object>> getMyNotifications(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        
        UserDO currentUser = UserContextUtil.getCurrentUser();
        if (currentUser == null) {
            return Result.error("用户未登录");
        }

        List<Map<String, Object>> notifications = notificationLogRepository.findByUserId(
            currentUser.getId(), page, size);
        
        Long total = notificationLogRepository.countByUserId(currentUser.getId());

        Map<String, Object> result = new HashMap<>();
        result.put("records", notifications);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);

        return Result.success(result);
    }
}