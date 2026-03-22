package com.shiyanshiziyuan.controller;

import com.shiyanshiziyuan.common.Result;
import com.shiyanshiziyuan.dto.SafetyConfirmDTO;
import com.shiyanshiziyuan.interceptor.entity.UserDO;
import com.shiyanshiziyuan.repository.UserRepository;
import com.shiyanshiziyuan.service.SafetyConfirmService;
import com.shiyanshiziyuan.common.util.JwtUtils;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 安全须知确认Controller
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@RestController
@RequestMapping("/api/safety-confirm")
@RequiredArgsConstructor
public class SafetyConfirmController {
    
    private final SafetyConfirmService safetyConfirmService;
    private final UserRepository userRepository;
    private final JwtUtils jwtUtils;
    
    /**
     * 确认安全须知
     */
    @PostMapping("/confirm")
    public Result<SafetyConfirmDTO> confirmSafety(
            @RequestBody Map<String, String> request,
            HttpServletRequest httpRequest) {
        
        String safetyType = request.get("safetyType");
        if (safetyType == null || safetyType.isEmpty()) {
            return Result.error("安全须知类型不能为空");
        }
        
        Long userId = getCurrentUserId(httpRequest);
        UserDO user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        String ipAddress = getClientIp(httpRequest);
        String deviceInfo = httpRequest.getHeader("User-Agent");
        
        SafetyConfirmDTO result = safetyConfirmService.confirmSafety(
                userId, user.getRealName(), safetyType, ipAddress, deviceInfo);
        
        return Result.success(result);
    }
    
    /**
     * 检查是否有有效的确认
     */
    @GetMapping("/check")
    public Result<Map<String, Object>> checkValidConfirm(
            @RequestParam String safetyType,
            HttpServletRequest httpRequest) {
        
        Long userId = getCurrentUserId(httpRequest);
        boolean hasValid = safetyConfirmService.hasValidConfirm(userId, safetyType);
        SafetyConfirmDTO latestConfirm = safetyConfirmService.getLatestValidConfirm(userId, safetyType);
        
        Map<String, Object> result = new HashMap<>();
        result.put("hasValidConfirm", hasValid);
        result.put("latestConfirm", latestConfirm);
        
        return Result.success(result);
    }
    
    /**
     * 获取安全须知内容
     */
    @GetMapping("/content")
    public Result<Map<String, Object>> getSafetyContent(@RequestParam String safetyType) {
        String content = safetyConfirmService.getSafetyContent(safetyType);
        
        Map<String, Object> result = new HashMap<>();
        result.put("safetyType", safetyType);
        result.put("content", content);
        
        return Result.success(result);
    }
    
    /**
     * 获取用户确认历史
     */
    @GetMapping("/history")
    public Result<List<SafetyConfirmDTO>> getConfirmHistory(
            @RequestParam(required = false) String safetyType,
            HttpServletRequest httpRequest) {
        
        Long userId = getCurrentUserId(httpRequest);
        List<SafetyConfirmDTO> history;
        
        if (safetyType != null && !safetyType.isEmpty()) {
            history = safetyConfirmService.getUserConfirmHistory(userId, safetyType);
        } else {
            history = safetyConfirmService.getUserConfirmHistory(userId);
        }
        
        return Result.success(history);
    }
    
    /**
     * 获取所有安全须知类型
     */
    @GetMapping("/types")
    public Result<List<Map<String, String>>> getSafetyTypes() {
        List<Map<String, String>> types = List.of(
                Map.of("code", "LAB", "name", "实验室安全须知"),
                Map.of("code", "EQUIPMENT", "name", "设备使用安全须知"),
                Map.of("code", "CHEMICAL", "name", "化学品安全须知"),
                Map.of("code", "GENERAL", "name", "通用安全须知")
        );
        return Result.success(types);
    }
    
    private Long getCurrentUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            Claims claims = jwtUtils.parseToken(token);
            return claims.get("userId", Long.class);
        }
        return null;
    }
    
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}