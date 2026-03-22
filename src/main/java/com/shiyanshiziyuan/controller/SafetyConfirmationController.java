package com.shiyanshiziyuan.controller;

import com.shiyanshiziyuan.common.Result;
import com.shiyanshiziyuan.dto.SafetyConfirmationDTO;
import com.shiyanshiziyuan.service.SafetyConfirmationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 安全须知确认控制器
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@RestController
@RequestMapping("/api/safety-confirmations")
public class SafetyConfirmationController {
    
    @Autowired
    private SafetyConfirmationService confirmationService;
    
    /**
     * 确认安全须知
     */
    @PostMapping
    public Result<Void> confirm(@RequestBody SafetyConfirmationDTO dto) {
        confirmationService.confirm(dto);
        return Result.success();
    }
    
    /**
     * 检查是否已确认
     */
    @GetMapping("/check")
    public Result<Boolean> hasConfirmed(
            @RequestParam Long userId,
            @RequestParam Long reservationId) {
        return Result.success(confirmationService.hasConfirmed(userId, reservationId));
    }
    
    /**
     * 获取确认记录
     */
    @GetMapping
    public Result<SafetyConfirmationDTO> getConfirmation(
            @RequestParam Long userId,
            @RequestParam Long reservationId) {
        return Result.success(confirmationService.getConfirmation(userId, reservationId));
    }
    
    /**
     * 获取当前用户的安全须知确认状态
     */
    @GetMapping("/status")
    public Result<SafetyConfirmationDTO.Status> getStatus() {
        return Result.success(confirmationService.getCurrentUserStatus());
    }
    
    /**
     * 获取安全须知内容
     */
    @GetMapping("/content")
    public Result<SafetyConfirmationDTO.Content> getContent() {
        return Result.success(confirmationService.getSafetyContent());
    }
}