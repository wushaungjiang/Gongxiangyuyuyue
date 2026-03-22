package com.shiyanshiziyuan.controller;

import com.shiyanshiziyuan.common.Result;
import com.shiyanshiziyuan.dto.OvertimeReminderDTO;
import com.shiyanshiziyuan.interceptor.entity.OvertimeReminderDO;
import com.shiyanshiziyuan.service.OvertimeReminderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 超时提醒Controller
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@RestController
@RequestMapping("/api/overtime-reminder")
public class OvertimeReminderController {

    @Autowired
    private OvertimeReminderService overtimeReminderService;

    /**
     * 获取未读提醒
     */
    @GetMapping("/unread/{userId}")
    public Result<List<OvertimeReminderDO>> getUnreadReminders(@PathVariable Long userId) {
        return Result.success(overtimeReminderService.getUnreadReminders(userId));
    }

    /**
     * 获取所有提醒
     */
    @GetMapping("/all/{userId}")
    public Result<List<OvertimeReminderDO>> getAllReminders(@PathVariable Long userId) {
        return Result.success(overtimeReminderService.getAllReminders(userId));
    }

    /**
     * 标记为已读
     */
    @PutMapping("/read/{reminderId}")
    public Result<Void> markAsRead(@PathVariable Long reminderId) {
        overtimeReminderService.markAsRead(reminderId);
        return Result.success();
    }

    /**
     * 全部标记为已读
     */
    @PutMapping("/read-all/{userId}")
    public Result<Void> markAllAsRead(@PathVariable Long userId) {
        overtimeReminderService.markAllAsRead(userId);
        return Result.success();
    }

    /**
     * 获取未读数量
     */
    @GetMapping("/unread-count/{userId}")
    public Result<Long> getUnreadCount(@PathVariable Long userId) {
        return Result.success(overtimeReminderService.getUnreadCount(userId));
    }

    /**
     * 删除提醒
     */
    @DeleteMapping("/delete/{reminderId}")
    public Result<Void> deleteReminder(@PathVariable Long reminderId) {
        overtimeReminderService.deleteReminder(reminderId);
        return Result.success();
    }
}