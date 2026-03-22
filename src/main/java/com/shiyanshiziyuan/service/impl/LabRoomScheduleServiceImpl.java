package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.dto.LabRoomScheduleDTO;
import com.shiyanshiziyuan.interceptor.entity.LabRoomScheduleDO;
import com.shiyanshiziyuan.repository.LabRoomScheduleRepository;
import com.shiyanshiziyuan.service.LabRoomScheduleService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 场地开放时间Service实现
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Service
public class LabRoomScheduleServiceImpl implements LabRoomScheduleService {

    @Autowired
    private LabRoomScheduleRepository labRoomScheduleRepository;

    @Override
    @Transactional
    public void setSchedule(Long roomId, List<LabRoomScheduleDTO> schedules) {
        // 先删除原有设置
        labRoomScheduleRepository.deleteByRoomId(roomId);
        
        // 保存新设置
        List<LabRoomScheduleDO> scheduleDOs = schedules.stream().map(dto -> {
            LabRoomScheduleDO scheduleDO = new LabRoomScheduleDO();
            BeanUtils.copyProperties(dto, scheduleDO);
            scheduleDO.setRoomId(roomId);
            return scheduleDO;
        }).collect(Collectors.toList());
        
        labRoomScheduleRepository.saveAll(scheduleDOs);
    }

    @Override
    public List<LabRoomScheduleDO> getScheduleByRoomId(Long roomId) {
        return labRoomScheduleRepository.findByRoomIdOrderByWeekDayAscOpenStartTimeAsc(roomId);
    }

    @Override
    public boolean isRoomOpen(Long roomId, Integer weekDay, String time) {
        List<LabRoomScheduleDO> schedules = labRoomScheduleRepository.findByRoomIdAndWeekDay(roomId, weekDay);
        return schedules.stream().anyMatch(s -> 
            time.compareTo(s.getOpenStartTime().toString()) >= 0 && time.compareTo(s.getOpenEndTime().toString()) <= 0
        );
    }

    @Override
    @Transactional
    public void deleteByRoomId(Long roomId) {
        labRoomScheduleRepository.deleteByRoomId(roomId);
    }

    @Override
    @Transactional
    public void batchSetSchedule(List<Long> roomIds, List<LabRoomScheduleDTO> schedules) {
        roomIds.forEach(roomId -> setSchedule(roomId, schedules));
    }
}