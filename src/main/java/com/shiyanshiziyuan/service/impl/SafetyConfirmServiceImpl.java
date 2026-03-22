package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.dto.SafetyConfirmDTO;
import com.shiyanshiziyuan.entity.SafetyConfirmDO;
import com.shiyanshiziyuan.repository.SafetyConfirmRepository;
import com.shiyanshiziyuan.service.SafetyConfirmService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 安全须知确认服务实现
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SafetyConfirmServiceImpl implements SafetyConfirmService {
    
    private final SafetyConfirmRepository safetyConfirmRepository;
    
    // 安全须知有效期（月）
    private static final int VALID_MONTHS = 6;
    
    @Override
    @Transactional
    public SafetyConfirmDTO confirmSafety(Long userId, String userName, String safetyType, String ipAddress, String deviceInfo) {
        SafetyConfirmDO confirm = new SafetyConfirmDO();
        confirm.setUserId(userId);
        confirm.setUserName(userName);
        confirm.setSafetyType(safetyType);
        confirm.setSafetyVersion("v1.0");
        confirm.setConfirmTime(LocalDateTime.now());
        confirm.setExpireTime(LocalDateTime.now().plusMonths(VALID_MONTHS));
        confirm.setIpAddress(ipAddress);
        confirm.setDeviceInfo(deviceInfo);
        confirm.setIsValid(true);
        
        SafetyConfirmDO saved = safetyConfirmRepository.save(confirm);
        log.info("用户 {} 确认安全须知: {}", userName, safetyType);
        
        return convertToDTO(saved);
    }
    
    @Override
    public boolean hasValidConfirm(Long userId, String safetyType) {
        return safetyConfirmRepository.hasValidConfirm(userId, safetyType, LocalDateTime.now());
    }
    
    @Override
    public SafetyConfirmDTO getLatestValidConfirm(Long userId, String safetyType) {
        return safetyConfirmRepository.findLatestValidConfirm(userId, safetyType, LocalDateTime.now())
                .map(this::convertToDTO)
                .orElse(null);
    }
    
    @Override
    public List<SafetyConfirmDTO> getUserConfirmHistory(Long userId) {
        return safetyConfirmRepository.findByUserIdOrderByConfirmTimeDesc(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<SafetyConfirmDTO> getUserConfirmHistory(Long userId, String safetyType) {
        return safetyConfirmRepository.findByUserIdAndSafetyTypeOrderByConfirmTimeDesc(userId, safetyType).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public void invalidateConfirm(Long confirmId) {
        safetyConfirmRepository.findById(confirmId).ifPresent(confirm -> {
            confirm.setIsValid(false);
            safetyConfirmRepository.save(confirm);
            log.info("安全须知确认 {} 已失效", confirmId);
        });
    }
    
    @Override
    @Transactional
    public void cleanExpiredConfirms() {
        List<SafetyConfirmDO> expired = safetyConfirmRepository.findExpiredConfirms(LocalDateTime.now());
        expired.forEach(confirm -> {
            confirm.setIsValid(false);
            safetyConfirmRepository.save(confirm);
        });
        log.info("清理了 {} 条过期的安全须知确认", expired.size());
    }
    
    @Override
    public String getSafetyContent(String safetyType) {
        // 返回对应类型的安全须知内容
        return switch (safetyType) {
            case "LAB" -> """
                实验室安全须知
                
                1. 进入实验室必须穿着实验服，佩戴护目镜
                2. 禁止在实验室内饮食、吸烟
                3. 实验前必须了解实验步骤和注意事项
                4. 使用危险化学品时必须在通风橱内操作
                5. 实验结束后必须清理实验台面，关闭水电
                6. 发现异常情况立即报告指导老师
                7. 熟悉实验室紧急出口和消防设施位置
                """;
            case "EQUIPMENT" -> """
                设备使用安全须知
                
                1. 使用设备前必须接受培训并取得操作资格
                2. 严格按照操作规程使用设备
                3. 发现设备异常立即停止使用并报告
                4. 禁止擅自拆卸、改装设备
                5. 使用完毕后按要求关闭设备并清理
                6. 记录设备使用情况
                """;
            case "CHEMICAL" -> """
                化学品安全须知
                
                1. 使用化学品前必须了解其危险特性
                2. 按要求佩戴个人防护装备
                3. 易燃易爆化学品远离火源
                4. 化学品废弃物按规定分类处理
                5. 化学品泄漏时按应急预案处理
                6. 禁止将化学品带出实验室
                """;
            default -> """
                实验室通用安全须知
                
                1. 遵守实验室各项规章制度
                2. 注意人身和财产安全
                3. 保持实验室整洁
                4. 节约使用实验材料
                5. 如实记录实验数据
                6. 发生事故及时报告
                """;
        };
    }
    
    private SafetyConfirmDTO convertToDTO(SafetyConfirmDO entity) {
        SafetyConfirmDTO dto = new SafetyConfirmDTO();
        dto.setId(entity.getId());
        dto.setUserId(entity.getUserId());
        dto.setUserName(entity.getUserName());
        dto.setSafetyType(entity.getSafetyType());
        dto.setSafetyTypeText(getSafetyTypeText(entity.getSafetyType()));
        dto.setSafetyVersion(entity.getSafetyVersion());
        dto.setConfirmTime(entity.getConfirmTime());
        dto.setExpireTime(entity.getExpireTime());
        dto.setIpAddress(entity.getIpAddress());
        dto.setIsValid(entity.getIsValid());
        dto.setIsExpired(entity.getExpireTime() != null && entity.getExpireTime().isBefore(LocalDateTime.now()));
        dto.setCreateTime(entity.getCreateTime());
        return dto;
    }
    
    private String getSafetyTypeText(String safetyType) {
        return switch (safetyType) {
            case "LAB" -> "实验室安全";
            case "EQUIPMENT" -> "设备使用安全";
            case "CHEMICAL" -> "化学品安全";
            default -> "通用安全";
        };
    }
}