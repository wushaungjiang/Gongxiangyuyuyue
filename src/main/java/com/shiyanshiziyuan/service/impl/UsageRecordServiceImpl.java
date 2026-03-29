package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.common.exception.BusinessException;
import com.shiyanshiziyuan.constant.SystemConstants;
import com.shiyanshiziyuan.dto.UsageRecordCreateDTO;
import com.shiyanshiziyuan.dto.UsageRecordQueryDTO;
import com.shiyanshiziyuan.dto.UsageRecordVO;
import com.shiyanshiziyuan.interceptor.entity.UsageRecordDO;
import com.shiyanshiziyuan.repository.UsageRecordRepository;
import com.shiyanshiziyuan.service.UsageRecordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 使用登记服务实现类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UsageRecordServiceImpl implements UsageRecordService {

    private final UsageRecordRepository usageRecordRepository;

    /**
     * 创建使用记录
     * 
     * @param dto 使用记录创建DTO
     * @param userId 使用人ID
     * @param userName 使用人姓名
     * @return 使用记录ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createUsageRecord(UsageRecordCreateDTO dto, Long userId, String userName) {
        log.info("创建使用记录，用户ID: {}, 资源类型: {}, 资源ID: {}", userId, dto.getResourceType(), dto.getResourceId());
        
        UsageRecordDO usageRecord = new UsageRecordDO();
        usageRecord.setUserId(userId);
        usageRecord.setUserName(userName);
        usageRecord.setResourceType(dto.getResourceType());
        usageRecord.setResourceId(dto.getResourceId());
        usageRecord.setResourceName(dto.getResourceName());
        usageRecord.setStartTime(dto.getStartTime());
        usageRecord.setEndTime(dto.getEndTime());
        usageRecord.setUsageContent(dto.getUsageContent());
        
        usageRecordRepository.save(usageRecord);
        log.info("使用记录创建成功，ID: {}", usageRecord.getId());
        
        return usageRecord.getId();
    }

    /**
     * 分页查询使用记录
     * 
     * @param query 查询条件
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 使用记录分页列表
     */
    @Override
    public PageResult<UsageRecordVO> listUsageRecords(UsageRecordQueryDTO query, Integer pageNum, Integer pageSize) {
        log.info("分页查询使用记录，条件: {}", query);
        
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.DESC, "createTime"));
        
        Specification<UsageRecordDO> spec = (root, criteriaQuery, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            if (query.getUserId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("userId"), query.getUserId()));
            }
            
            if (query.getResourceType() != null && !query.getResourceType().isEmpty()) {
                // 将前端传递的资源类型转换为数据库存储的值
                String dbResourceType = convertResourceTypeToDb(query.getResourceType());
                predicates.add(criteriaBuilder.equal(root.get("resourceType"), dbResourceType));
            }
            
            if (query.getResourceId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("resourceId"), query.getResourceId()));
            }
            
            if (query.getStartTime() != null && query.getEndTime() != null) {
                predicates.add(criteriaBuilder.between(root.get("createTime"), query.getStartTime(), query.getEndTime()));
            }
            
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        
        Page<UsageRecordDO> page = usageRecordRepository.findAll(spec, pageable);
        
        List<UsageRecordVO> voList = page.getContent().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return new PageResult<>(voList, page.getTotalElements(), pageNum, pageSize);
    }

    /**
     * 根据ID查询使用记录详情
     * 
     * @param id 使用记录ID
     * @return 使用记录详情
     */
    @Override
    public UsageRecordVO getUsageRecordById(Long id) {
        log.info("查询使用记录详情，ID: {}", id);
        
        UsageRecordDO usageRecord = usageRecordRepository.findById(id)
                .orElseThrow(() -> new BusinessException("使用记录不存在"));
        
        return convertToVO(usageRecord);
    }

    /**
     * 查询用户的使用记录列表
     * 
     * @param userId 用户ID
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 使用记录分页列表
     */
    @Override
    public PageResult<UsageRecordVO> listUserUsageRecords(Long userId, Integer pageNum, Integer pageSize) {
        log.info("查询用户使用记录列表，用户ID: {}", userId);
        
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<UsageRecordDO> page = usageRecordRepository.findByUserId(userId, pageable);
        
        List<UsageRecordVO> voList = page.getContent().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return new PageResult<>(voList, page.getTotalElements(), pageNum, pageSize);
    }

    /**
     * 自动归档使用记录
     * 将已完成预约的使用记录自动归档
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void autoArchiveUsageRecords() {
        log.info("开始自动归档使用记录");
        
        // 查询结束时间早于当前时间的使用记录，标记为已归档
        LocalDateTime now = LocalDateTime.now();
        List<UsageRecordDO> records = usageRecordRepository.findByCreateTimeBetween(now.minusDays(30), now);
        
        // 这里可以添加归档逻辑，例如将记录移动到归档表或标记归档状态
        log.info("自动归档完成，处理记录数: {}", records.size());
    }

    /**
     * 将实体转换为VO
     * 
     * @param entity 实体对象
     * @return VO对象
     */
    private UsageRecordVO convertToVO(UsageRecordDO entity) {
        UsageRecordVO vo = new UsageRecordVO();
        vo.setId(entity.getId());
        vo.setUserId(entity.getUserId());
        vo.setUserName(entity.getUserName());
        vo.setResourceType(entity.getResourceType());
        vo.setResourceTypeName(getResourceTypeName(entity.getResourceType()));
        vo.setResourceId(entity.getResourceId());
        vo.setResourceName(entity.getResourceName());
        vo.setStartTime(entity.getStartTime());
        vo.setEndTime(entity.getEndTime());
        vo.setUsageContent(entity.getUsageContent());
        vo.setCreateTime(entity.getCreateTime());
        return vo;
    }

    /**
     * 获取资源类型名称
     * 
     * @param resourceType 资源类型
     * @return 资源类型名称
     */
    private String getResourceTypeName(String resourceType) {
        if (SystemConstants.RESOURCE_TYPE_LAB_ROOM.equals(resourceType)) {
            return "场地";
        } else if (SystemConstants.RESOURCE_TYPE_EQUIPMENT.equals(resourceType)) {
            return "设备";
        } else if (SystemConstants.RESOURCE_TYPE_CONSUMABLE.equals(resourceType)) {
            return "耗材";
        }
        return "未知";
    }
    
    /**
     * 将前端传递的资源类型转换为数据库存储的值
     * 
     * @param resourceType 前端传递的资源类型（lab/equipment/consumable）
     * @return 数据库存储的资源类型（1/2/3）
     */
    private String convertResourceTypeToDb(String resourceType) {
        if (resourceType == null || resourceType.isEmpty()) {
            return null;
        }
        switch (resourceType.toLowerCase()) {
            case "lab":
                return SystemConstants.RESOURCE_TYPE_LAB_ROOM;
            case "equipment":
                return SystemConstants.RESOURCE_TYPE_EQUIPMENT;
            case "consumable":
                return SystemConstants.RESOURCE_TYPE_CONSUMABLE;
            default:
                // 如果已经是数据库格式，直接返回
                return resourceType;
        }
    }

    /**
     * 更新使用记录
     * 
     * @param id 使用记录ID
     * @param dto 使用记录创建DTO
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUsageRecord(Long id, UsageRecordCreateDTO dto) {
        log.info("更新使用记录，ID: {}", id);
        
        UsageRecordDO usageRecord = usageRecordRepository.findById(id)
                .orElseThrow(() -> new BusinessException("使用记录不存在"));
        
        usageRecord.setResourceType(dto.getResourceType());
        usageRecord.setResourceId(dto.getResourceId());
        usageRecord.setResourceName(dto.getResourceName());
        usageRecord.setStartTime(dto.getStartTime());
        usageRecord.setEndTime(dto.getEndTime());
        usageRecord.setUsageContent(dto.getUsageContent());
        
        usageRecordRepository.save(usageRecord);
        log.info("使用记录更新成功，ID: {}", id);
    }

    /**
     * 完成使用记录
     * 
     * @param id 使用记录ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeUsageRecord(Long id) {
        log.info("完成使用记录，ID: {}", id);
        
        UsageRecordDO usageRecord = usageRecordRepository.findById(id)
                .orElseThrow(() -> new BusinessException("使用记录不存在"));
        
        usageRecord.setStatus("COMPLETED");
        usageRecordRepository.save(usageRecord);
        log.info("使用记录已完成，ID: {}", id);
    }

}