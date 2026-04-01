package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.dto.ReminderMessageDTO;
import com.shiyanshiziyuan.interceptor.entity.NotificationLogDO;
import com.shiyanshiziyuan.interceptor.entity.UserDO;
import com.shiyanshiziyuan.repository.NotificationLogRepository;
import com.shiyanshiziyuan.repository.UserRepository;
import com.shiyanshiziyuan.websocket.NotificationWebSocketHandler;
import com.shiyanshiziyuan.service.NotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 通知服务实现
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@Service
public class NotificationServiceImpl implements NotificationService {
    
    @Autowired
    private NotificationWebSocketHandler webSocketHandler;
    
    @Autowired
    private NotificationLogRepository notificationLogRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired(required = false)
    private JavaMailSender mailSender;
    
    @Value("${spring.mail.enabled:false}")
    private boolean emailEnabled;
    
    @Override
    public void sendNotification(Long userId, String title, String content, String type) {
        log.info("发送通知给用户 {}: {}", userId, title);
        webSocketHandler.sendNotification(userId, title, content, type);
    }
    
    @Override
    public void sendReminder(Long userId, ReminderMessageDTO reminder) {
        String title = "预约提醒";
        String content = reminder.getMessage();
        log.info("发送提醒给用户 {}: {}", userId, title);
        webSocketHandler.sendReminder(userId, reminder);
    }
    
    @Override
    public void sendAnnouncement(String title, String content) {
        log.info("发送系统公告: {}", title);
        webSocketHandler.sendAnnouncement(title, content);
    }
    
    @Override
    public int getOnlineUserCount() {
        return webSocketHandler.getOnlineCount();
    }
    
    @Override
    public boolean isUserOnline(Long userId) {
        return webSocketHandler.isUserOnline(userId);
    }
    
    @Override
    public void sendInAppNotification(Long userId, String title, String content, String type) {
        log.info("发送站内通知给用户 {}: {}", userId, title);
        
        // 保存通知日志
        UserDO user = userRepository.findById(userId).orElse(null);
        NotificationLogDO notificationLog = new NotificationLogDO();
        notificationLog.setUserId(userId);
        notificationLog.setUserName(user != null ? user.getRealName() : null);
        notificationLog.setType(type);
        notificationLog.setChannel("IN_APP");
        notificationLog.setTitle(title);
        notificationLog.setContent(content);
        notificationLog.setReceiver(user != null ? user.getUserName() : null);
        notificationLog.setStatus("SENT");
        notificationLog.setSendTime(LocalDateTime.now());
        notificationLog.setIsRead(0);
        notificationLogRepository.save(notificationLog);
        
        // 通过WebSocket发送实时通知
        webSocketHandler.sendNotification(userId, title, content, type);
    }
    
    @Override
    public void sendEmailNotification(String email, String title, String content) {
        log.info("发送邮件通知到 {}: {}", email, title);
        
        if (!emailEnabled || mailSender == null) {
            log.warn("邮件服务未启用或未配置");
            return;
        }
        
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject(title);
            message.setText(content);
            mailSender.send(message);
            log.info("邮件发送成功: {}", email);
        } catch (Exception e) {
            log.error("邮件发送失败: {}", email, e);
        }
    }
    
    @Override
    public boolean isEmailEnabled() {
        return emailEnabled && mailSender != null;
    }
    
    @Override
    public java.util.Map<String, Object> sendStockWarning(Long userId, String userName, String email, String phone,
            Long consumableId, String consumableName, Integer currentStock, Integer threshold,
            String unit, String warningLevel, boolean enableWebSocket, boolean enableEmail, boolean enableSms) {
        
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("success", true);
        
        String title = "库存预警：" + consumableName;
        String content = String.format("耗材【%s】库存不足，当前库存：%d %s，预警阈值：%d %s，预警级别：%s",
                consumableName, currentStock, unit, threshold, unit, warningLevel);
        
        try {
            // 发送站内通知
            if (enableWebSocket) {
                sendInAppNotification(userId, title, content, "STOCK_WARNING");
            }
            
            // 发送邮件通知
            if (enableEmail && email != null && !email.isEmpty()) {
                sendEmailNotification(email, title, content);
            }
            
            log.info("库存预警通知发送成功：userId={}, consumable={}", userId, consumableName);
        } catch (Exception e) {
            log.error("库存预警通知发送失败：userId={}, consumable={}", userId, consumableName, e);
            result.put("success", false);
            result.put("error", e.getMessage());
        }
        
        return result;
    }
}