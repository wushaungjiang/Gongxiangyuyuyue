package com.shiyanshiziyuan.controller;

import com.shiyanshiziyuan.common.Result;
import com.shiyanshiziyuan.dto.LabRoomScheduleDTO;
import com.shiyanshiziyuan.interceptor.entity.LabRoomScheduleDO;
import com.shiyanshiziyuan.service.LabRoomScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 场地开放时间Controller
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@RestController
@RequestMapping("/api/lab-room-schedule")
public class LabRoomScheduleController {

    @Autowired
    private LabRoomScheduleService labRoomScheduleService;

    /**
     * 设置场地开放时间
     */
    @PostMapping("/set/{roomId}")
    public Result<Void> setSchedule(@PathVariable Long roomId, @RequestBody List<LabRoomScheduleDTO> schedules) {
        labRoomScheduleService.setSchedule(roomId, schedules);
        return Result.success();
    }

    /**
     * 获取场地开放时间
     */
    @GetMapping("/get/{roomId}")
    public Result<List<LabRoomScheduleDO>> getSchedule(@PathVariable Long roomId) {
        return Result.success(labRoomScheduleService.getScheduleByRoomId(roomId));
    }

    /**
     * 批量设置场地开放时间
     */
    @PostMapping("/batch-set")
    public Result<Void> batchSetSchedule(@RequestBody BatchSetRequest request) {
        labRoomScheduleService.batchSetSchedule(request.getRoomIds(), request.getSchedules());
        return Result.success();
    }

    /**
     * 删除场地开放时间
     */
    @DeleteMapping("/delete/{roomId}")
    public Result<Void> deleteSchedule(@PathVariable Long roomId) {
        labRoomScheduleService.deleteByRoomId(roomId);
        return Result.success();
    }

    /**
     * 检查场地是否开放
     */
    @GetMapping("/check-open/{roomId}")
    public Result<Boolean> checkRoomOpen(
            @PathVariable Long roomId,
            @RequestParam Integer weekDay,
            @RequestParam String time) {
        return Result.success(labRoomScheduleService.isRoomOpen(roomId, weekDay, time));
    }

    /**
     * 批量设置请求对象
     */
    public static class BatchSetRequest {
        private List<Long> roomIds;
        private List<LabRoomScheduleDTO> schedules;

        public List<Long> getRoomIds() {
            return roomIds;
        }

        public void setRoomIds(List<Long> roomIds) {
            this.roomIds = roomIds;
        }

        public List<LabRoomScheduleDTO> getSchedules() {
            return schedules;
        }

        public void setSchedules(List<LabRoomScheduleDTO> schedules) {
            this.schedules = schedules;
        }
    }
}