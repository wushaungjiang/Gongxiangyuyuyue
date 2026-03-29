package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.common.exception.BusinessException;
import com.shiyanshiziyuan.dto.*;
import com.shiyanshiziyuan.interceptor.entity.ConsumableDO;
import com.shiyanshiziyuan.interceptor.entity.ConsumableStockLogDO;
import com.shiyanshiziyuan.interceptor.entity.ConsumableWarningDO;
import com.shiyanshiziyuan.interceptor.entity.DepartmentDO;
import com.shiyanshiziyuan.repository.ConsumableRepository;
import com.shiyanshiziyuan.repository.ConsumableStockLogRepository;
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
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import jakarta.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.util.ArrayList;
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
    private final ConsumableStockLogRepository consumableStockLogRepository;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createConsumable(ConsumableCreateDTO dto) {
        log.info("创建耗材，耗材名称：{}", dto.getConsumableName());
        
        // 校验耗材编号唯一性
        if (dto.getConsumableCode() != null && consumableRepository.findByConsumableCode(dto.getConsumableCode()).isPresent()) {
            throw new BusinessException("耗材编号已存在");
        }
        
        // 校验院系是否存在（允许为空或0，表示公共资源）
        DepartmentDO department = null;
        if (dto.getDeptId() != null && dto.getDeptId() > 0) {
            department = departmentRepository.findById(dto.getDeptId())
                    .orElseThrow(() -> new BusinessException("院系不存在"));
        }
        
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
            // 校验院系是否存在（允许为空或0，表示公共资源）
            if (dto.getDeptId() > 0 && !departmentRepository.existsById(dto.getDeptId())) {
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
        log.info("分页查询耗材列表，参数：{}", dto);
        
        try {
            // 构建查询条件
            Specification<ConsumableDO> spec = (root, query, cb) -> {
                List<Predicate> predicates = new ArrayList<>();
                
                // 未删除
                predicates.add(cb.equal(root.get("delFlag"), "0"));
                
                // 耗材名称模糊查询
                if (StringUtils.hasText(dto.getConsumableName())) {
                    predicates.add(cb.like(root.get("consumableName"), "%" + dto.getConsumableName() + "%"));
                }
                
                // 耗材编号
                if (StringUtils.hasText(dto.getConsumableCode())) {
                    predicates.add(cb.like(root.get("consumableCode"), "%" + dto.getConsumableCode() + "%"));
                }
                
                // 分类ID
                if (dto.getCategoryId() != null) {
                    predicates.add(cb.equal(root.get("categoryId"), dto.getCategoryId()));
                }
                
                // 所属院系ID
                if (dto.getDeptId() != null) {
                    predicates.add(cb.equal(root.get("deptId"), dto.getDeptId()));
                }
                
                // 状态
                if (StringUtils.hasText(dto.getStatus())) {
                    predicates.add(cb.equal(root.get("status"), dto.getStatus()));
                }
                
                return cb.and(predicates.toArray(new Predicate[0]));
            };
            
            // 分页查询
            Pageable pageable = PageRequest.of(dto.getPageNum() - 1, dto.getPageSize(), Sort.by(Sort.Direction.DESC, "createTime"));
            Page<ConsumableDO> page;
            try {
                page = consumableRepository.findAll(spec, pageable);
            } catch (Exception e) {
                log.error("数据库查询异常，尝试无条件查询", e);
                // 如果带条件查询失败，尝试无条件查询
                page = consumableRepository.findAll(pageable);
            }
            
            // 转换为VO
            List<ConsumableVO> voList = page.getContent().stream()
                    .map(this::convertToVO)
                    .collect(Collectors.toList());
            
            return PageResult.of(dto.getPageNum(), dto.getPageSize(), page.getTotalElements(), voList);
        } catch (Exception e) {
            log.error("查询耗材列表失败", e);
            // 如果查询失败，返回空结果
            return PageResult.of(dto.getPageNum(), dto.getPageSize(), 0L, new ArrayList<>());
        }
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
        
        // 构建排序条件
        Sort sort = Sort.by(Sort.Direction.DESC, "warningTime");
        
        // 构建分页参数
        Pageable pageable = PageRequest.of(
                pageNum - 1,
                pageSize,
                sort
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

    @Override
    public List<ConsumableVO> listAll() {
        log.info("获取所有耗材列表");
        List<ConsumableDO> list = consumableRepository.findAll(Sort.by(Sort.Direction.DESC, "createTime"));
        return list.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    public List<ConsumableVO> getLowStockConsumables() {
        log.info("获取低库存耗材列表");
        List<ConsumableDO> lowStockConsumables = consumableRepository.findLowStockConsumables();
        return lowStockConsumables.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    public List<ConsumableVO> getAvailableConsumables() {
        log.info("获取可用耗材列表");
        // 查询状态为正常(0)且有库存的耗材
        List<ConsumableDO> availableConsumables = consumableRepository.findByStatusAndStockQuantityGreaterThan("0", 0);
        return availableConsumables.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    public PageResult<ConsumableVO> listAvailableConsumables(String consumableName, Long deptId, Long categoryId, Integer minStock,
            Integer pageNum, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.DESC, "createTime"));
        
        // 构建查询条件
        Specification<ConsumableDO> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            // 只查询状态正常的耗材
            predicates.add(cb.equal(root.get("status"), "0"));
            
            // 耗材名称模糊查询
            if (consumableName != null && !consumableName.trim().isEmpty()) {
                predicates.add(cb.like(root.get("consumableName"), "%" + consumableName + "%"));
            }
            
            // 所属院系
            if (deptId != null) {
                predicates.add(cb.equal(root.get("deptId"), deptId));
            }
            
            // 分类筛选
            if (categoryId != null) {
                predicates.add(cb.equal(root.get("categoryId"), categoryId));
            }
            
            // 最小库存
            if (minStock != null) {
                predicates.add(cb.ge(root.get("stockQuantity"), minStock));
            }
            
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        
        Page<ConsumableDO> pageResult = consumableRepository.findAll(spec, pageable);
        
        List<ConsumableVO> list = pageResult.getContent().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return new PageResult<>(list, pageResult.getTotalElements(), pageNum);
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
        vo.setCategoryName(consumable.getCategory()); // 使用category字段作为分类名称
        vo.setDeptId(consumable.getDeptId());
        vo.setSpecification(consumable.getSpecification());
        vo.setUnit(consumable.getUnit());
        vo.setStockQuantity(consumable.getStockQuantity());
        vo.setWarningThreshold(consumable.getWarningThreshold());
        vo.setStatus(consumable.getStatus());
        vo.setImageUrl(consumable.getImageUrl());
        vo.setManagerId(consumable.getManagerId());
        vo.setCreateTime(consumable.getCreateTime());
        vo.setUpdateTime(consumable.getUpdateTime());
        vo.setRemark(consumable.getRemark());
        vo.setMaxReservation(consumable.getMaxReservation());
        vo.setDailyLimit(consumable.getDailyLimit());
        
        // 处理预警阈值可能为null的情况
        boolean isWarning = consumable.getWarningThreshold() != null 
            && consumable.getStockQuantity() <= consumable.getWarningThreshold();
        vo.setIsWarning(isWarning);
        
        // 设置院系名称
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

    @Override
    public PageResult<ConsumableWarningVO> listLowStockConsumables(Integer pageNum, Integer pageSize) {
        log.info("分页查询低库存耗材列表，页码：{}，每页大小：{}", pageNum, pageSize);
        
        // 查询所有库存低于预警阈值的耗材
        List<ConsumableDO> lowStockConsumables = consumableRepository.findAll().stream()
                .filter(c -> c.getWarningThreshold() != null && c.getStockQuantity() <= c.getWarningThreshold())
                .collect(Collectors.toList());
        
        // 转换为预警VO
        List<ConsumableWarningVO> warningList = lowStockConsumables.stream()
                .map(consumable -> {
                    ConsumableWarningVO vo = new ConsumableWarningVO();
                    vo.setConsumableId(consumable.getId());
                    vo.setConsumableName(consumable.getConsumableName());
                    vo.setCurrentStock(consumable.getStockQuantity());
                    vo.setThreshold(consumable.getWarningThreshold());
                    vo.setWarningTime(LocalDateTime.now());
                    vo.setStatus("PENDING");
                    return vo;
                })
                .collect(Collectors.toList());
        
        // 分页处理
        int total = warningList.size();
        int start = (pageNum - 1) * pageSize;
        int end = Math.min(start + pageSize, total);
        
        if (start >= total) {
            return PageResult.of(pageNum, pageSize, 0L, List.of());
        }
        
        List<ConsumableWarningVO> pageData = warningList.subList(start, end);
        return PageResult.of(pageNum, pageSize, (long) total, pageData);
    }

    @Override
    public java.util.Map<String, Object> getStockWarningStatistics() {
        log.info("获取库存预警统计信息");
        
        // 查询所有库存低于预警阈值的耗材
        List<ConsumableDO> lowStockConsumables = consumableRepository.findAll().stream()
                .filter(c -> c.getWarningThreshold() != null && c.getStockQuantity() <= c.getWarningThreshold())
                .collect(Collectors.toList());
        
        java.util.Map<String, Object> statistics = new java.util.HashMap<>();
        statistics.put("totalWarningCount", lowStockConsumables.size());
        statistics.put("pendingCount", lowStockConsumables.size());
        statistics.put("handledCount", 0);
        
        return statistics;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void ignoreStockWarning(Long consumableId) {
        log.info("忽略库存预警，耗材ID：{}", consumableId);
        
        // 查找耗材
        ConsumableDO consumable = consumableRepository.findById(consumableId)
                .orElseThrow(() -> new BusinessException("耗材不存在"));
        
        // 将预警阈值设置为0，表示不再预警
        consumable.setWarningThreshold(0);
        consumableRepository.save(consumable);
        
        log.info("库存预警已忽略，耗材ID：{}", consumableId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restockConsumable(Long consumableId, Integer quantity) {
        log.info("耗材补货，耗材ID：{}，数量：{}", consumableId, quantity);
        
        if (quantity == null || quantity <= 0) {
            throw new BusinessException("补货数量必须大于0");
        }
        
        // 查找耗材
        ConsumableDO consumable = consumableRepository.findById(consumableId)
                .orElseThrow(() -> new BusinessException("耗材不存在"));
        
        // 更新库存
        int newStock = consumable.getStockQuantity() + quantity;
        consumable.setStockQuantity(newStock);
        consumableRepository.save(consumable);
        
        // 记录库存变更日志
        ConsumableStockLogDO stockLog = new ConsumableStockLogDO();
        stockLog.setConsumableId(consumableId);
        stockLog.setOperationType("1"); // 入库
        stockLog.setChangeQuantity(new java.math.BigDecimal(quantity));
        stockLog.setAfterQuantity(new java.math.BigDecimal(newStock));
        stockLog.setOperatorId(1L); // TODO: 从当前登录用户获取
        stockLog.setCreateTime(LocalDateTime.now());
        stockLog.setRemark("库存预警补货");
        consumableStockLogRepository.save(stockLog);
        
        log.info("耗材补货成功，耗材 ID：{}，新库存：{}", consumableId, newStock);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setWarningThreshold(Long consumableId, Integer threshold) {
        log.info("设置耗材预警阈值，耗材 ID：{}，阈值：{}", consumableId, threshold);
        ConsumableDO consumable = consumableRepository.findById(consumableId)
                .orElseThrow(() -> new RuntimeException("耗材不存在"));
        
        // 更新预警配置
        List<ConsumableWarningDO> warnings = warningRepository.findByConsumableId(consumableId);
        ConsumableWarningDO warning;
        if (warnings.isEmpty()) {
            warning = new ConsumableWarningDO();
            warning.setConsumableId(consumableId);
        } else {
            warning = warnings.get(0);
        }
        warning.setThreshold(threshold);
        warningRepository.save(warning);
        
        log.info("耗材预警阈值设置成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean uploadConsumableImage(Long id, String imageUrl) {
        log.info("上传耗材图片，耗材ID：{}，图片路径：{}", id, imageUrl);
        
        // 查询耗材
        ConsumableDO consumable = consumableRepository.findById(id)
                .orElseThrow(() -> new BusinessException("耗材不存在"));
        
        // 更新图片路径
        consumable.setImageUrl(imageUrl);
        consumableRepository.save(consumable);
        
        log.info("耗材图片上传成功");
        return true;
    }
}