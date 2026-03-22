package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.dto.SafetyConfirmationDTO;
import com.shiyanshiziyuan.interceptor.entity.SafetyConfirmationDO;
import com.shiyanshiziyuan.repository.SafetyConfirmationRepository;
import com.shiyanshiziyuan.service.SafetyConfirmationService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 安全须知确认服务实现
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Service
public class SafetyConfirmationServiceImpl implements SafetyConfirmationService {
    
    @Autowired
    private SafetyConfirmationRepository confirmationRepository;
    
    @Override
    @Transactional
    public void confirm(SafetyConfirmationDTO dto) {
        // 检查是否已确认
        if (hasConfirmed(dto.getUserId(), dto.getReservationId())) {
            throw new RuntimeException("已确认过安全须知");
        }
        
        SafetyConfirmationDO confirmation = new SafetyConfirmationDO();
        BeanUtils.copyProperties(dto, confirmation);
        confirmation.setConfirmTime(LocalDateTime.now());
        confirmation.setCreateTime(LocalDateTime.now());
        confirmationRepository.save(confirmation);
    }
    
    @Override
    public boolean hasConfirmed(Long userId, Long reservationId) {
        return confirmationRepository.findByUserIdAndReservationId(userId, reservationId).isPresent();
    }
    
    @Override
    public SafetyConfirmationDTO getConfirmation(Long userId, Long reservationId) {
        return confirmationRepository.findByUserIdAndReservationId(userId, reservationId)
                .map(entity -> {
                    SafetyConfirmationDTO dto = new SafetyConfirmationDTO();
                    BeanUtils.copyProperties(entity, dto);
                    return dto;
                })
                .orElse(null);
    }
    
    @Override
    public SafetyConfirmationDTO.Status getCurrentUserStatus() {
        // TODO: 获取当前登录用户
        SafetyConfirmationDTO.Status status = new SafetyConfirmationDTO.Status();
        status.setConfirmed(false);
        status.setTotalConfirmations(0);
        return status;
    }
    
    @Override
    public SafetyConfirmationDTO.Content getSafetyContent() {
        SafetyConfirmationDTO.Content content = new SafetyConfirmationDTO.Content();
        content.setTitle("实验室安全须知");
        content.setContent("1. 进入实验室必须穿戴实验服和防护眼镜\n" +
                "2. 严禁在实验室内进食、饮水\n" +
                "3. 使用危险化学品时必须在通风橱内操作\n" +
                "4. 实验结束后必须清理实验台面和器材\n" +
                "5. 发现异常情况立即报告指导老师\n" +
                "6. 熟悉紧急出口和消防器材位置\n" +
                "7. 未经允许不得擅自使用他人实验器材\n" +
                "8. 实验废弃物按规定分类处理");
        content.setVersion("1.0");
        content.setUpdateTime(LocalDateTime.now());
        return content;
    }
}