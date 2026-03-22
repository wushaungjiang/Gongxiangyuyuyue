package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.common.exception.BusinessException;
import com.shiyanshiziyuan.dto.*;
import com.shiyanshiziyuan.interceptor.entity.ConsumableDO;
import com.shiyanshiziyuan.interceptor.entity.ConsumableWarningDO;
import com.shiyanshiziyuan.interceptor.entity.DepartmentDO;
import com.shiyanshiziyuan.repository.ConsumableRepository;
import com.shiyanshiziyuan.repository.ConsumableWarningRepository;
import com.shiyanshiziyuan.repository.DepartmentRepository;
import com.shiyanshiziyuan.repository.UserRepository;
import com.shiyanshiziyuan.service.ConsumableService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 耗材服务实现类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ConsumableServiceImpl implements ConsumableService {

    private final ConsumableRepository consumableRepository;
    private final ConsumableWarningRepository warningRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createConsumable(ConsumableCreateDTO dto) {
        log.info("创建耗材，耗材名称：{}", dto.getConsumableName());
        
        // 校验耗材编号唯一性
        if (dto.getConsumableCode() != null && consumableRepository.findByConsumableCode(dto.getConsumableCode()).isPresent()) {
            throw new BusinessException("耗材编号已存在");
        }
        
        // 校验院系是否存在
        DepartmentDO department = departmentRepository.findById(dto.getDeptId())
                .orElseThrow(() -> new BusinessException("院系不存在"));
        
        // 创建耗材实体
        ConsumableDO consumable = new ConsumableDO();
        consumable.setConsumableName(dto.getConsumableName());
        consumable.setConsumableCode(dto.getConsumableCode());
        consumable.setCategoryId(dto.getCategoryId());
        consumable.setDeptId(dto.getDeptId());
        consumable.setSpecification(dto.getSpecification());
        consumable.setUnit(dto.getUnit());
        consumable.setStockQuantity(dto.getStockQuantity() != null ? dto.getStockQuantity() : 0);
        consumable.setWarningThreshold(dto.getWarningThreshold() != null ? dto.getWarningThreshold() : 0);
        consumable.setStatus("0"); // 默认正常
        consumable.setImageUrl(dto.getImageUrl());
        consumable.setManagerId(dto.getManagerId());
        consumable.setRemark(dto.getRemark());
        
        // 保存耗材
        consumable = consumableRepository.save(consumable);
        
        // 检查库存预警
        checkAndCreateWarning(consumable);
        
        log.info("耗材创建成功，ID：{}", consumable.getId());
        return consumable.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateConsumable(ConsumableUpdateDTO dto) {
        log.info("更新耗材信息，ID：{}", dto.getId());
        
        // 查询耗材
        ConsumableDO consumable = consumableRepository.findById(dto.getId())
                .orElseThrow(() -> new BusinessException("耗材不存在"));
        
        // 更新耗材信息
        if (dto.getConsumableName() != null) {
            consumable.setConsumableName(dto.getConsumableName());
        }
        if (dto.getConsumableCode() != null) {
            // 校验耗材编号唯一性
            consumableRepository.findByConsumableCode(dto.getConsumableCode())
                    .filter(c -> !c.getId().equals(dto.getId()))
                    .ifPresent(c -> {
                        throw new BusinessException("耗材编号已存在");
                    });
            consumable.setConsumableCode(dto.getConsumableCode());
        }
        if (dto.getCategoryId() != null) {
            consumable.setCategoryId(dto.getCategoryId());
        }
        if (dto.getDeptId() != null) {
            // 校验院系是否存在
            if (!departmentRepository.existsById(dto.getDeptId())) {
                throw new BusinessException("院系不存在");
            }
            consumable.setDeptId(dto.getDeptId());
        }
        if (dto.getSpecification() != null) {
            consumable.setSpecification(dto.getSpecification());
        }
        if (dto.getUnit() != null) {
            consumable.setUnit(dto.getUnit());
        }
        if (dto.getStockQuantity() != null) {
            consumable.setStockQuantity(dto.getStockQuantity());
        }
        if (dto.getWarningThreshold() != null) {
            consumable.setWarningThreshold(dto.getWarningThreshold());
        }
        if (dto.getStatus() != null) {
            consumable.setStatus(dto.getStatus());
        }
        if (dto.getImageUrl() != null) {
            consumable.setImageUrl(dto.getImageUrl());
        }
        if (dto.getManagerId() != null) {
            consumable.setManagerId(dto.getManagerId());
        }
        if (dto.getRemark() != null) {
            consumable.setRemark(dto.getRemark());
        }
        
        // 保存更新
        consumableRepository.save(consumable);
        
        // 检查库存预警
        checkAndCreateWarning(consumable);
        
        log.info("耗材信息更新成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteConsumable(Long id) {
        log.info("删除耗材，ID：{}", id);
        
        // 查询耗材
        ConsumableDO consumable = consumableRepository.findById(id)
                .orElseThrow(() -> new BusinessException("耗材不存在"));
        
        // 删除耗材
        consumableRepository.delete(consumable);
        
        log.info("耗材删除成功");
    }

    @Override
    public ConsumableVO getConsumableById(Long id) {
        log.info("查询耗材详情，ID：{}", id);
        
        // 查询耗材
        ConsumableDO consumable = consumableRepository.findById(id)
                .orElseThrow(() -> new BusinessException("耗材不存在"));
        
        return convertToVO(consumable);
    }

    @Override
    public PageResult<ConsumableVO> listConsumables(ConsumableQueryDTO dto) {
        log.info("分页查询耗材列表，条件：{}", dto);
        
        // 构建分页参数
        Pageable pageable = PageRequest.of(
                dto.getPageNum() - 1,
                dto.getPageSize(),
                Sort.by(Sort.Direction.DESC, "createTime")
        );
        
        // 查询耗材列表
        Page<ConsumableDO> page = consumableRepository.findByConditions(
                dto.getConsumableName(),
                dto.getConsumableCode(),
                dto.getCategoryId(),
                dto.getDeptId(),
                dto.getStatus(),
                pageable
        );
        
        // 转换为VO
        List<ConsumableVO> voList = page.getContent().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return new PageResult<>(voList, page.getTotalElements(), dto.getPageNum(), dto.getPageSize());
    }

    @Override
    public List<ConsumableWarningVO> listLowStockWarnings() {
        log.info("查询库存预警耗材列表");
        
        // 查询库存低于阈值的耗材
        List<ConsumableDO> lowStockConsumables = consumableRepository.findLowStockConsumables();
        
        return lowStockConsumables.stream()
                .map(consumable -> {
                    ConsumableWarningVO vo = new ConsumableWarningVO();
                    vo.setConsumableId(consumable.getId());
                    vo.setConsumableName(consumable.getConsumableName());
                    vo.setCurrentStock(consumable.getStockQuantity());
                    vo.setThreshold(consumable.getWarningThreshold());
                    vo.setWarningTime(LocalDateTime.now());
                    vo.setStatus("0"); // 未处理
                    return vo;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStock(Long id, Integer quantity) {
        log.info("更新耗材库存，ID：{}，变动数量：{}", id, quantity);
        
        // 查询耗材
        ConsumableDO consumable = consumableRepository.findById(id)
                .orElseThrow(() -> new BusinessException("耗材不存在"));
        
        // 计算新库存
        int newStock = consumable.getStockQuantity() + quantity;
        if (newStock < 0) {
            throw new BusinessException("库存不足");
        }
        
        // 更新库存
        consumable.setStockQuantity(newStock);
        
        // 更新状态
        if (newStock == 0) {
            consumable.setStatus("1"); // 缺货
        } else {
            consumable.setStatus("0"); // 正常
        }
        
        consumableRepository.save(consumable);
        
        // 检查库存预警
        checkAndCreateWarning(consumable);
        
        log.info("耗材库存更新成功，新库存：{}", newStock);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleWarning(Long warningId) {
        log.info("处理库存预警，预警ID：{}", warningId);
        
        // 查询预警记录
        ConsumableWarningDO warning = warningRepository.findById(warningId)
                .orElseThrow(() -> new BusinessException("预警记录不存在"));
        
        // 更新预警状态为已处理
        warning.setStatus("1");
        warningRepository.save(warning);
        
        log.info("库存预警处理成功");
    }

    @Override
    public PageResult<ConsumableWarningVO> listWarnings(String consumableName, String status, Integer pageNum, Integer pageSize) {
        log.info("分页查询耗材预警记录");
        
        // 构建分页参数
        Pageable pageable = PageRequest.of(
                pageNum - 1,
                pageSize,
                Sort.by(Sort.Direction.DESC, "warningTime")
        );
        
        // 查询预警记录
        Page<ConsumableWarningDO> page = warningRepository.findByConditions(consumableName, status, pageable);
        
        // 转换为VO
        List<ConsumableWarningVO> voList = page.getContent().stream()
                .map(this::convertWarningToVO)
                .collect(Collectors.toList());
        
        return new PageResult<>(voList, page.getTotalElements(), pageNum, pageSize);
    }

    /**
     * 检查并创建库存预警
     * 
     * @param consumable 耗材实体
     */
    private void checkAndCreateWarning(ConsumableDO consumable) {
        // 判断库存是否低于阈值
        if (consumable.getStockQuantity() <= consumable.getWarningThreshold()) {
            // 检查是否已存在未处理的预警记录
            List<ConsumableWarningDO> existingWarnings = warningRepository
                    .findByConsumableIdAndStatus(consumable.getId(), "0");
            
            if (existingWarnings.isEmpty()) {
                // 创建预警记录
                ConsumableWarningDO warning = new ConsumableWarningDO();
                warning.setConsumableId(consumable.getId());
                warning.setConsumableName(consumable.getConsumableName());
                warning.setCurrentStock(consumable.getStockQuantity());
                warning.setThreshold(consumable.getWarningThreshold());
                warning.setWarningTime(LocalDateTime.now());
                warning.setStatus("0"); // 未处理
                warningRepository.save(warning);
                
                log.warn("耗材库存预警：{}，当前库存：{}，阈值：{}", 
                        consumable.getConsumableName(), consumable.getStockQuantity(), consumable.getWarningThreshold());
            }
        }
    }

    /**
     * 转换耗材实体为VO
     * 
     * @param consumable 耗材实体
     * @return 耗材VO
     */
    private ConsumableVO convertToVO(ConsumableDO consumable) {
        ConsumableVO vo = new ConsumableVO();
        vo.setId(consumable.getId());
        vo.setConsumableName(consumable.getConsumableName());
        vo.setConsumableCode(consumable.getConsumableCode());
        vo.setCategoryId(consumable.getCategoryId());
        vo.setDeptId(consumable.getDeptId());
        vo.setSpecification(consumable.getSpecification());
        vo.setUnit(consumable.getUnit());
        vo.setStockQuantity(consumable.getStockQuantity());
        vo.setWarningThreshold(consumable.getWarningThreshold());
        // 处理预警阈值可能为null的情况
        boolean isWarning = consumable.getWarningThreshold() != null 
            && consumable.getStockQuantity() <= consumable.getWarningThreshold();
        vo.setIsWarning(isWarning);
        vo.setStatus(consumable.getStatus());
        vo.setImageUrl(consumable.getImageUrl());
        vo.setManagerId(consumable.getManagerId());
        vo.setCreateTime(consumable.getCreateTime());
        vo.setUpdateTime(consumable.getUpdateTime());
        vo.setRemark(consumable.getRemark());
        
        // 查询院系名称
        if (consumable.getDeptId() != null) {
            departmentRepository.findById(consumable.getDeptId())
                    .ifPresent(dept -> vo.setDeptName(dept.getDeptName()));
        }
        
        // 查询负责人姓名
        if (consumable.getManagerId() != null) {
            userRepository.findById(consumable.getManagerId())
                    .ifPresent(user -> vo.setManagerName(user.getRealName()));
        }
        
        return vo;
    }

    /**
     * 转换预警实体为VO
     * 
     * @param warning 预警实体
     * @return 预警VO
     */
    private ConsumableWarningVO convertWarningToVO(ConsumableWarningDO warning) {
        ConsumableWarningVO vo = new ConsumableWarningVO();
        vo.setId(warning.getId());
        vo.setConsumableId(warning.getConsumableId());
        vo.setConsumableName(warning.getConsumableName());
        vo.setCurrentStock(warning.getCurrentStock());
        vo.setThreshold(warning.getThreshold());
        vo.setWarningTime(warning.getWarningTime());
        vo.setStatus(warning.getStatus());
        return vo;
    }

}