package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.common.exception.BusinessException;
import com.shiyanshiziyuan.dto.DamageReportDTO;
import com.shiyanshiziyuan.dto.EquipmentDamageVO;
import com.shiyanshiziyuan.interceptor.entity.EquipmentDamageDO;
import com.shiyanshiziyuan.interceptor.entity.EquipmentDO;
import com.shiyanshiziyuan.interceptor.entity.UserDO;
import com.shiyanshiziyuan.repository.EquipmentDamageRepository;
import com.shiyanshiziyuan.repository.EquipmentRepository;
import com.shiyanshiziyuan.repository.UserRepository;
import com.shiyanshiziyuan.service.EquipmentDamageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 设备损耗Service实现类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EquipmentDamageServiceImpl implements EquipmentDamageService {

    private final EquipmentDamageRepository damageRepository;
    private final EquipmentRepository equipmentRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long reportDamage(DamageReportDTO dto, Long userId, String userName) {
        // 查询设备信息
        EquipmentDO equipment = equipmentRepository.findById(dto.getEquipmentId())
                .orElseThrow(() -> new BusinessException("设备不存在"));

        // 创建损耗记录
        EquipmentDamageDO damage = new EquipmentDamageDO();
        damage.setEquipmentId(dto.getEquipmentId());
        damage.setEquipmentName(equipment.getEquipmentName());
        damage.setReporterId(userId);
        damage.setReporterName(userName);
        damage.setDamageDegree(dto.getDamageDegree());
        damage.setDamageDesc(dto.getDamageDesc());
        damage.setImageUrl(dto.getImageUrl());
        damage.setStatus("0"); // 待处理

        EquipmentDamageDO savedDamage = damageRepository.save(damage);
        log.info("设备损耗上报成功，损耗ID：{}", savedDamage.getId());

        return savedDamage.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleDamage(Long id, String handleResult, String handleComment) {
        EquipmentDamageDO damage = damageRepository.findById(id)
                .orElseThrow(() -> new BusinessException("损耗记录不存在"));

        if ("1".equals(damage.getStatus())) {
            throw new BusinessException("该损耗已处理");
        }

        // 更新处理状态
        damage.setStatus("1");
        damage.setHandleResult(handleResult);
        damage.setHandleComment(handleComment);
        damageRepository.save(damage);

        log.info("设备损耗处理成功，损耗ID：{}", id);
    }

    @Override
    public PageResult<EquipmentDamageVO> listDamages(Long equipmentId, String status, Integer pageNum, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.DESC, "createTime"));

        Page<EquipmentDamageDO> page;
        if (equipmentId != null && status != null) {
            page = damageRepository.findByEquipmentIdAndStatus(equipmentId, status, pageable);
        } else if (equipmentId != null) {
            page = damageRepository.findByEquipmentId(equipmentId, pageable);
        } else if (status != null) {
            page = damageRepository.findByStatus(status, pageable);
        } else {
            page = damageRepository.findAll(pageable);
        }

        List<EquipmentDamageVO> voList = page.getContent().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return new PageResult<>(page.getTotalElements(), page.getTotalPages(), voList);
    }

    @Override
    public EquipmentDamageVO getDamageById(Long id) {
        EquipmentDamageDO damage = damageRepository.findById(id)
                .orElseThrow(() -> new BusinessException("损耗记录不存在"));
        return convertToVO(damage);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String uploadDamageImage(Long id, org.springframework.web.multipart.MultipartFile file) {
        EquipmentDamageDO damage = damageRepository.findById(id)
                .orElseThrow(() -> new BusinessException("损耗记录不存在"));
        
        // 这里应该调用文件存储服务，暂时返回模拟URL
        String imageUrl = "/uploads/damage/" + id + "/" + file.getOriginalFilename();
        damage.setImageUrl(imageUrl);
        damageRepository.save(damage);
        
        return imageUrl;
    }

    /**
     * 实体转VO
     */
    private EquipmentDamageVO convertToVO(EquipmentDamageDO damage) {
        EquipmentDamageVO vo = new EquipmentDamageVO();
        vo.setId(damage.getId());
        vo.setEquipmentId(damage.getEquipmentId());
        vo.setEquipmentName(damage.getEquipmentName());
        vo.setReporterId(damage.getReporterId());
        vo.setReporterName(damage.getReporterName());
        vo.setDamageDegree(damage.getDamageDegree());
        vo.setDamageDesc(damage.getDamageDesc());
        vo.setImageUrl(damage.getImageUrl());
        vo.setStatus(damage.getStatus());
        vo.setCreateTime(damage.getCreateTime());
        vo.setUpdateTime(damage.getUpdateTime());
        return vo;
    }

}