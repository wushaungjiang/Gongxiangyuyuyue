package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.common.exception.BusinessException;
import com.shiyanshiziyuan.dto.*;
import com.shiyanshiziyuan.interceptor.entity.EquipmentDO;
import com.shiyanshiziyuan.repository.EquipmentRepository;
import com.shiyanshiziyuan.service.EquipmentService;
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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 设备服务实现类
 *
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EquipmentServiceImpl implements EquipmentService {

    private final EquipmentRepository equipmentRepository;
    private final com.shiyanshiziyuan.repository.DepartmentRepository departmentRepository;
    private final com.shiyanshiziyuan.repository.ResourceCategoryRepository categoryRepository;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createEquipment(EquipmentCreateDTO dto) {
        log.info("创建设备，设备名称：{}", dto.getEquipmentName());

        // 检查设备编号是否已存在
        if (dto.getEquipmentNo() != null && equipmentRepository.findByEquipmentNo(dto.getEquipmentNo()).isPresent()) {
            throw new BusinessException("设备编号已存在");
        }

        // 检查实验室是否存在（如果指定了实验室）
        if (dto.getLabRoomId() != null) {
            // TODO: 添加实验室存在性检查
        }
        
        // 校验院系是否存在（允许为空或0，表示公共资源）
        if (dto.getDeptId() != null && dto.getDeptId() > 0) {
            departmentRepository.findById(dto.getDeptId())
                    .orElseThrow(() -> new BusinessException("院系不存在"));
        }

        // 创建设备实体
        EquipmentDO equipment = new EquipmentDO();
        equipment.setEquipmentName(dto.getEquipmentName());
        equipment.setEquipmentNo(dto.getEquipmentNo());
        equipment.setCategory(dto.getCategory());
        equipment.setLabRoomId(dto.getLabRoomId());
        equipment.setSpecification(dto.getSpecification());
        equipment.setSupplier(dto.getSupplier());
        equipment.setPurchasePrice(dto.getPurchasePrice());
        equipment.setQuantity(dto.getQuantity() != null ? dto.getQuantity() : 1);
        equipment.setAvailableQuantity(dto.getAvailableQuantity() != null ? dto.getAvailableQuantity() : dto.getQuantity() != null ? dto.getQuantity() : 1);
        equipment.setDescription(dto.getDescription());
        equipment.setStatus("0"); // 默认正常状态
        equipment.setImageUrl(dto.getImageUrl());
        equipment.setDeptId(dto.getDeptId());

        // 保存设备
        EquipmentDO savedEquipment = equipmentRepository.save(equipment);
        log.info("设备创建成功，设备ID：{}", savedEquipment.getId());

        return savedEquipment.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateEquipment(EquipmentUpdateDTO dto) {
        log.info("更新设备信息，设备ID：{}", dto.getId());

        // 查询设备
        EquipmentDO equipment = equipmentRepository.findById(dto.getId())
                .orElseThrow(() -> new BusinessException("设备不存在"));

        // 检查设备编号是否已被其他设备使用
        if (dto.getEquipmentNo() != null && !dto.getEquipmentNo().equals(equipment.getEquipmentNo())) {
            equipmentRepository.findByEquipmentNo(dto.getEquipmentNo())
                    .ifPresent(e -> {
                        throw new BusinessException("设备编号已存在");
                    });
        }

        // 更新设备信息
        if (dto.getEquipmentName() != null) {
            equipment.setEquipmentName(dto.getEquipmentName());
        }
        if (dto.getEquipmentNo() != null) {
            equipment.setEquipmentNo(dto.getEquipmentNo());
        }
        if (dto.getCategory() != null) {
            equipment.setCategory(dto.getCategory());
        }
        if (dto.getLabRoomId() != null) {
            equipment.setLabRoomId(dto.getLabRoomId());
        }
        if (dto.getSpecification() != null) {
            equipment.setSpecification(dto.getSpecification());
        }
        if (dto.getSupplier() != null) {
            equipment.setSupplier(dto.getSupplier());
        }
        if (dto.getPurchasePrice() != null) {
            equipment.setPurchasePrice(dto.getPurchasePrice());
        }
        if (dto.getQuantity() != null) {
            equipment.setQuantity(dto.getQuantity());
        }
        if (dto.getAvailableQuantity() != null) {
            equipment.setAvailableQuantity(dto.getAvailableQuantity());
        }
        if (dto.getDescription() != null) {
            equipment.setDescription(dto.getDescription());
        }
        if (dto.getStatus() != null) {
            equipment.setStatus(dto.getStatus());
        }
        if (dto.getImageUrl() != null) {
            equipment.setImageUrl(dto.getImageUrl());
        }
        if (dto.getDeptId() != null) {
            // 校验院系是否存在（允许为空或0，表示公共资源）
            if (dto.getDeptId() > 0 && !departmentRepository.existsById(dto.getDeptId())) {
                throw new BusinessException("院系不存在");
            }
            equipment.setDeptId(dto.getDeptId());
        }

        // 保存更新
        equipmentRepository.save(equipment);
        log.info("设备信息更新成功");

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteEquipment(Long id) {
        log.info("删除设备，设备ID：{}", id);

        // 查询设备
        EquipmentDO equipment = equipmentRepository.findById(id)
                .orElseThrow(() -> new BusinessException("设备不存在"));

        // 检查设备状态（维修中的设备不能删除）
        if ("1".equals(equipment.getStatus())) {
            throw new BusinessException("维修中的设备不能删除");
        }

        // 删除设备
        equipmentRepository.delete(equipment);
        log.info("设备删除成功");

        return true;
    }

    @Override
    public EquipmentVO getEquipmentById(Long id) {
        log.info("查询设备详情，设备ID：{}", id);

        EquipmentDO equipment = equipmentRepository.findById(id)
                .orElseThrow(() -> new BusinessException("设备不存在"));

        return convertToVO(equipment);
    }

    @Override
    public PageResult<EquipmentVO> getEquipmentPage(EquipmentQueryDTO dto) {
        log.info("分页查询设备列表，条件：{}", dto);

        // 构建分页参数
        Pageable pageable = PageRequest.of(
                dto.getPageNum() - 1,
                dto.getPageSize(),
                Sort.by(Sort.Direction.DESC, "createTime")
        );

        // 处理空字符串参数，将其转换为null
        String equipmentName = StringUtils.hasText(dto.getEquipmentName()) ? dto.getEquipmentName() : null;
        String equipmentNo = StringUtils.hasText(dto.getEquipmentNo()) ? dto.getEquipmentNo() : null;
        String category = StringUtils.hasText(dto.getCategory()) ? dto.getCategory() : null;
        String status = StringUtils.hasText(dto.getStatus()) ? dto.getStatus() : null;

        // 查询设备列表
        Page<EquipmentDO> page = equipmentRepository.findByConditions(
                equipmentName,
                equipmentNo,
                category,
                dto.getLabRoomId(),
                status,
                pageable
        );

        // 转换为VO列表
        List<EquipmentVO> voList = page.getContent().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return new PageResult<>(voList, page.getTotalElements(), dto.getPageNum(), dto.getPageSize());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateEquipmentStatus(Long id, String status) {
        log.info("更新设备状态，设备ID：{}，状态：{}", id, status);

        // 验证状态值
        if (!isValidStatus(status)) {
            throw new BusinessException("无效的设备状态");
        }

        // 查询设备
        EquipmentDO equipment = equipmentRepository.findById(id)
                .orElseThrow(() -> new BusinessException("设备不存在"));

        // 更新状态
        equipment.setStatus(status);
        equipmentRepository.save(equipment);

        log.info("设备状态更新成功");
        return true;
    }

    @Override
    public List<EquipmentVO> getEquipmentByStatus(String status) {
        log.info("查询状态为{}的设备列表", status);

        List<EquipmentDO> equipmentList = equipmentRepository.findByStatus(status);
        return equipmentList.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<EquipmentVO> getEquipmentByDeptId(Long deptId) {
        log.info("查询院系ID为{}的设备列表", deptId);

        List<EquipmentDO> equipmentList = equipmentRepository.findByDeptId(deptId);
        return equipmentList.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<EquipmentVO> getCrossDeptEquipment() {
        log.info("查询可跨院系预约的设备列表");

        List<EquipmentDO> equipmentList = equipmentRepository.findByStatusAndIsCrossDept("0", "1");
        return equipmentList.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public PageResult<EquipmentVO> listAvailableEquipmentPaged(Long deptId, Long categoryId, Integer minStock,
                                                                Integer pageNum, Integer pageSize) {
        log.info("分页查询可用设备列表，deptId={}, categoryId={}, minStock={}, pageNum={}, pageSize={}",
                deptId, categoryId, minStock, pageNum, pageSize);

        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<EquipmentDO> page;

        // 构建查询条件
        Specification<EquipmentDO> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            // 只查询状态正常的设备
            predicates.add(cb.equal(root.get("status"), "0"));
            
            // 所属院系
            if (deptId != null) {
                predicates.add(cb.equal(root.get("deptId"), deptId));
            }
            
            // 分类
            if (categoryId != null) {
                predicates.add(cb.equal(root.get("categoryId"), categoryId));
            }
            
            // 最小库存
            if (minStock != null) {
                predicates.add(cb.ge(root.get("availableQuantity"), minStock));
            }
            
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        
        page = equipmentRepository.findAll(spec, pageable);

        List<EquipmentVO> voList = page.getContent().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return new PageResult<>(voList, page.getTotalElements(), pageNum, pageSize);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean uploadEquipmentImage(Long id, String imageUrl) {
        log.info("上传设备图片，设备ID：{}，图片路径：{}", id, imageUrl);

        EquipmentDO equipment = equipmentRepository.findById(id)
                .orElseThrow(() -> new BusinessException("设备不存在"));

        equipment.setImageUrl(imageUrl);
        equipmentRepository.save(equipment);

        log.info("设备图片上传成功");
        return true;
    }

    @Override
    public Object getEquipmentStatusStatistics() {
        log.info("统计各状态设备数量");

        Map<String, Object> statistics = new HashMap<>();
        statistics.put("idle", equipmentRepository.countByStatus("0"));
        statistics.put("occupied", equipmentRepository.countByStatus("1"));
        statistics.put("maintenance", equipmentRepository.countByStatus("2"));
        statistics.put("scrapped", equipmentRepository.countByStatus("3"));

        return statistics;
    }

    @Override
    public long countEquipmentByDeptId(Long deptId) {
        return equipmentRepository.countByDeptId(deptId);
    }

    /**
     * 将实体转换为VO
     *
     * @param equipment 设备实体
     * @return 设备VO
     */
    private EquipmentVO convertToVO(EquipmentDO equipment) {
        EquipmentVO vo = new EquipmentVO();
        vo.setId(equipment.getId());
        vo.setEquipmentName(equipment.getEquipmentName());
        vo.setEquipmentNo(equipment.getEquipmentNo());
        vo.setCategory(equipment.getCategory());
        vo.setLabRoomId(equipment.getLabRoomId());
        vo.setSpecification(equipment.getSpecification());
        vo.setSupplier(equipment.getSupplier());
        vo.setPurchasePrice(equipment.getPurchasePrice());
        vo.setQuantity(equipment.getQuantity());
        vo.setAvailableQuantity(equipment.getAvailableQuantity());
        vo.setDescription(equipment.getDescription());
        vo.setStatus(equipment.getStatus());
        vo.setImageUrl(equipment.getImageUrl());
        vo.setCreateTime(equipment.getCreateTime());
        vo.setUpdateTime(equipment.getUpdateTime());
        vo.setDeptId(equipment.getDeptId());

        // 设置状态名称
        vo.setStatusName(getStatusName(equipment.getStatus()));

        // 查询院系名称
        if (equipment.getDeptId() != null) {
            departmentRepository.findById(equipment.getDeptId())
                    .ifPresent(dept -> vo.setDeptName(dept.getDeptName()));
        }

        // 查询分类名称
        if (equipment.getCategory() != null) {
            try {
                Long categoryId = Long.parseLong(equipment.getCategory());
                categoryRepository.findById(categoryId)
                        .ifPresent(category -> vo.setCategoryName(category.getCategoryName()));
            } catch (NumberFormatException e) {
                // 如果category不是数字ID，直接使用作为名称
                vo.setCategoryName(equipment.getCategory());
            }
        }

        return vo;
    }

    /**
     * 获取状态名称
     *
     * @param status 状态码
     * @return 状态名称
     */
    private String getStatusName(String status) {
        switch (status) {
            case "0":
                return "正常";
            case "1":
                return "维修中";
            case "2":
                return "报废";
            default:
                return "未知";
        }
    }

    /**
     * 验证状态值是否有效
     *
     * @param status 状态码
     * @return 是否有效
     */
    private boolean isValidStatus(String status) {
        return "0".equals(status) || "1".equals(status) || "2".equals(status);
    }

}