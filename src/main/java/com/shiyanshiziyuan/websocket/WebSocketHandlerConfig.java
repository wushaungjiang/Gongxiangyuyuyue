package com.shiyanshiziyuan.websocket;

import com.shiyanshiziyuan.common.util.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

/**
 * WebSocket处理器配置
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@Configuration
@EnableWebSocket
public class WebSocketHandlerConfig implements WebSocketConfigurer {
    
    @Autowired
    private NotificationWebSocketHandler notificationWebSocketHandler;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        // 注册WebSocket处理器
        registry.addHandler(notificationWebSocketHandler, "/ws/notification")
                .addInterceptors(new WebSocketInterceptor())
                .setAllowedOrigins("*");
    }
    
    /**
     * WebSocket握手拦截器
     */
    public class WebSocketInterceptor implements HandshakeInterceptor {
        
        @Override
        public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response, 
                                      WebSocketHandler wsHandler, Map<String, Object> attributes) {
            // 从请求中获取token
            if (request instanceof ServletServerHttpRequest) {
                ServletServerHttpRequest servletRequest = (ServletServerHttpRequest) request;
                String token = servletRequest.getServletRequest().getParameter("token");
                
                if (token != null) {
                    try {
                        // 验证token并获取用户ID
                        Long userId = jwtUtils.getUserIdFromToken(token);
                        if (userId != null) {
                            attributes.put("userId", userId);
                            log.info("WebSocket连接建立，用户ID: {}", userId);
                            return true;
                        }
                    } catch (Exception e) {
                        log.error("WebSocket握手失败，token验证失败: {}", e.getMessage());
                    }
                }
            }
            log.warn("WebSocket握手失败，无效的token");
            return false;
        }
        
        @Override
        public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response, 
                                   WebSocketHandler wsHandler, Exception exception) {
            // 握手后的处理（可选）
        }
    }
}