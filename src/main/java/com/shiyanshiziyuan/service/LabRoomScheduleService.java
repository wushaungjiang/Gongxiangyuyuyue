package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.dto.LabRoomScheduleDTO;
import com.shiyanshiziyuan.interceptor.entity.LabRoomScheduleDO;

import java.util.List;

/**
 * 场地开放时间Service
 * 
 * @author deqi1
 * @since 2024-01-01
 */
public interface LabRoomScheduleService {

    /**
     * 设置场地开放时间
     */
    void setSchedule(Long roomId, List<LabRoomScheduleDTO> schedules);

    /**
     * 获取场地开放时间
     */
    List<LabRoomScheduleDO> getScheduleByRoomId(Long roomId);

    /**
     * 检查场地在指定时间是否开放
     */
    boolean isRoomOpen(Long roomId, Integer weekDay, String time);

    /**
     * 删除场地开放时间
     */
    void deleteByRoomId(Long roomId);

    /**
     * 批量设置开放时间
     */
    void batchSetSchedule(List<Long> roomIds, List<LabRoomScheduleDTO> schedules);
}