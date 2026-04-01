package com.shiyanshiziyuan.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shiyanshiziyuan.dto.ReminderMessageDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket通知处理器
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@Component
public class NotificationWebSocketHandler implements WebSocketHandler {
    
    // 存储用户ID与WebSocket会话的映射
    private static final Map<Long, WebSocketSession> userSessions = new ConcurrentHashMap<>();
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * 连接建立后调用
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        Long userId = (Long) session.getAttributes().get("userId");
        if (userId != null) {
            userSessions.put(userId, session);
            log.info("用户 {} 建立WebSocket连接，当前在线用户数: {}", userId, userSessions.size());
            
            // 发送连接成功消息
            sendMessage(session, Map.of(
                "type", "CONNECTION_ESTABLISHED",
                "message", "WebSocket连接成功",
                "timestamp", System.currentTimeMillis()
            ));
        }
    }
    
    /**
     * 接收消息时调用
     */
    @Override
    public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) throws Exception {
        if (message instanceof TextMessage) {
            String payload = ((TextMessage) message).getPayload();
            log.debug("收到WebSocket消息: {}", payload);
            
            // 这里可以处理客户端发送的消息，比如心跳检测
            try {
                Map<String, Object> data = objectMapper.readValue(payload, Map.class);
                String type = (String) data.get("type");
                
                if ("PING".equals(type)) {
                    // 响应心跳
                    sendMessage(session, Map.of(
                        "type", "PONG",
                        "timestamp", System.currentTimeMillis()
                    ));
                }
            } catch (Exception e) {
                log.error("处理WebSocket消息失败: {}", e.getMessage());
            }
        }
    }
    
    /**
     * 连接出错时调用
     */
    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        Long userId = (Long) session.getAttributes().get("userId");
        log.error("用户 {} WebSocket连接出错: {}", userId, exception.getMessage());
        
        if (session.isOpen()) {
            session.close();
        }
    }
    
    /**
     * 连接关闭后调用
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        Long userId = (Long) session.getAttributes().get("userId");
        if (userId != null) {
            userSessions.remove(userId);
            log.info("用户 {} 断开WebSocket连接，原因: {}，当前在线用户数: {}", 
                    userId, status.getReason(), userSessions.size());
        }
    }
    
    /**
     * 是否支持分片消息
     */
    @Override
    public boolean supportsPartialMessages() {
        return false;
    }
    
    /**
     * 发送消息给指定用户
     */
    public void sendToUser(Long userId, Object message) {
        WebSocketSession session = userSessions.get(userId);
        if (session != null && session.isOpen()) {
            try {
                sendMessage(session, message);
                log.debug("发送消息给用户 {}: {}", userId, message);
            } catch (Exception e) {
                log.error("发送消息给用户 {} 失败: {}", userId, e.getMessage());
            }
        } else {
            log.warn("用户 {} 不在线或会话已关闭", userId);
        }
    }
    
    /**
     * 发送消息给所有在线用户
     */
    public void sendToAll(Object message) {
        userSessions.forEach((userId, session) -> {
            if (session.isOpen()) {
                try {
                    sendMessage(session, message);
                } catch (Exception e) {
                    log.error("发送消息给用户 {} 失败: {}", userId, e.getMessage());
                }
            }
        });
        log.debug("广播消息给所有用户，当前在线用户数: {}", userSessions.size());
    }
    
    /**
     * 发送提醒消息
     */
    public void sendReminder(Long userId, ReminderMessageDTO reminder) {
        sendToUser(userId, Map.of(
            "type", "REMINDER",
            "data", reminder,
            "timestamp", System.currentTimeMillis()
        ));
    }
    
    /**
     * 发送通知消息
     */
    public void sendNotification(Long userId, String title, String content, String type) {
        sendToUser(userId, Map.of(
            "type", "NOTIFICATION",
            "title", title,
            "content", content,
            "notificationType", type,
            "timestamp", System.currentTimeMillis()
        ));
    }
    
    /**
     * 发送系统公告
     */
    public void sendAnnouncement(String title, String content) {
        sendToAll(Map.of(
            "type", "ANNOUNCEMENT",
            "title", title,
            "content", content,
            "timestamp", System.currentTimeMillis()
        ));
    }
    
    /**
     * 获取在线用户数
     */
    public int getOnlineCount() {
        return userSessions.size();
    }
    
    /**
     * 判断用户是否在线
     */
    public boolean isUserOnline(Long userId) {
        return userSessions.containsKey(userId);
    }
    
    /**
     * 发送消息
     */
    private void sendMessage(WebSocketSession session, Object message) throws IOException {
        String json = objectMapper.writeValueAsString(message);
        session.sendMessage(new TextMessage(json));
    }
}
