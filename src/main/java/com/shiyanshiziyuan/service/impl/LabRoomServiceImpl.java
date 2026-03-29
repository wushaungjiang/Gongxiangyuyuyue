package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.common.exception.BusinessException;
import com.shiyanshiziyuan.dto.LabRoomCreateDTO;
import com.shiyanshiziyuan.dto.LabRoomQueryDTO;
import com.shiyanshiziyuan.dto.LabRoomUpdateDTO;
import com.shiyanshiziyuan.dto.LabRoomVO;
import com.shiyanshiziyuan.interceptor.entity.DepartmentDO;
import com.shiyanshiziyuan.interceptor.entity.LabRoomDO;
import com.shiyanshiziyuan.interceptor.entity.ResourceCategoryDO;
import com.shiyanshiziyuan.interceptor.entity.UserDO;
import com.shiyanshiziyuan.repository.DepartmentRepository;
import com.shiyanshiziyuan.repository.LabRoomRepository;
import com.shiyanshiziyuan.repository.ResourceCategoryRepository;
import com.shiyanshiziyuan.repository.UserRepository;
import com.shiyanshiziyuan.service.LabRoomService;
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
import java.util.List;
import java.util.stream.Collectors;

/**
 * 实验室场地服务实现类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LabRoomServiceImpl implements LabRoomService {

    private final LabRoomRepository labRoomRepository;
    private final ResourceCategoryRepository resourceCategoryRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LabRoomVO createLabRoom(LabRoomCreateDTO createDTO) {
        log.info("创建场地，场地名称：{}", createDTO.getRoomName());

        // 检查场地编号是否已存在
        if (StringUtils.hasText(createDTO.getRoomCode())) {
            labRoomRepository.findByRoomCode(createDTO.getRoomCode())
                    .ifPresent(room -> {
                        throw new BusinessException("场地编号已存在");
                    });
        }

        // 验证院系是否存在（如果指定了院系ID且不为空）
        DepartmentDO department = null;
        if (createDTO.getDeptId() != null && createDTO.getDeptId() > 0) {
            department = departmentRepository.findById(createDTO.getDeptId())
                    .orElseThrow(() -> new BusinessException("院系不存在"));
        }

        // 验证分类是否存在（如果指定了分类）
        ResourceCategoryDO category = null;
        if (createDTO.getCategoryId() != null) {
            category = resourceCategoryRepository.findById(createDTO.getCategoryId())
                    .orElseThrow(() -> new BusinessException("资源分类不存在"));
            // 验证分类类型是否为场地类型
            if (!"1".equals(category.getResourceType())) {
                throw new BusinessException("资源分类类型不匹配，应为场地类型");
            }
        }

        // 验证负责人是否存在（如果指定了负责人）
        UserDO manager = null;
        if (createDTO.getManagerId() != null) {
            manager = userRepository.findById(createDTO.getManagerId())
                    .orElseThrow(() -> new BusinessException("负责人不存在"));
        }

        // 创建场地实体
        LabRoomDO labRoom = new LabRoomDO();
        labRoom.setRoomName(createDTO.getRoomName());
        labRoom.setRoomCode(createDTO.getRoomCode());
        labRoom.setCategoryId(createDTO.getCategoryId());
        labRoom.setDeptId(createDTO.getDeptId());
        labRoom.setLocation(createDTO.getLocation());
        labRoom.setArea(createDTO.getArea());
        labRoom.setCapacity(createDTO.getCapacity());
        labRoom.setStatus("0"); // 默认空闲状态
        labRoom.setIsCrossDept(StringUtils.hasText(createDTO.getIsCrossDept()) ? createDTO.getIsCrossDept() : "0");
        labRoom.setImageUrl(createDTO.getImageUrl());
        labRoom.setManagerId(createDTO.getManagerId());
        labRoom.setRemark(createDTO.getRemark());

        // 保存场地
        labRoom = labRoomRepository.save(labRoom);

        // 转换为VO并返回
        return convertToVO(labRoom, department, category, manager);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LabRoomVO updateLabRoom(LabRoomUpdateDTO updateDTO) {
        log.info("更新场地，场地ID：{}", updateDTO.getId());

        // 查询场地
        LabRoomDO labRoom = labRoomRepository.findById(updateDTO.getId())
                .orElseThrow(() -> new BusinessException("场地不存在"));

        // 检查场地编号是否已被其他场地使用
        if (StringUtils.hasText(updateDTO.getRoomCode()) && !updateDTO.getRoomCode().equals(labRoom.getRoomCode())) {
            labRoomRepository.findByRoomCode(updateDTO.getRoomCode())
                    .ifPresent(room -> {
                        throw new BusinessException("场地编号已存在");
                    });
        }

        // 验证院系是否存在（如果要更新院系且院系ID不为空）
        DepartmentDO department = null;
        if (updateDTO.getDeptId() != null && updateDTO.getDeptId() > 0) {
            department = departmentRepository.findById(updateDTO.getDeptId())
                    .orElseThrow(() -> new BusinessException("院系不存在"));
        }

        // 验证分类是否存在（如果要更新分类）
        ResourceCategoryDO category = null;
        if (updateDTO.getCategoryId() != null) {
            category = resourceCategoryRepository.findById(updateDTO.getCategoryId())
                    .orElseThrow(() -> new BusinessException("资源分类不存在"));
            // 验证分类类型是否为场地类型
            if (!"1".equals(category.getResourceType())) {
                throw new BusinessException("资源分类类型不匹配，应为场地类型");
            }
        }

        // 验证负责人是否存在（如果要更新负责人）
        UserDO manager = null;
        if (updateDTO.getManagerId() != null) {
            manager = userRepository.findById(updateDTO.getManagerId())
                    .orElseThrow(() -> new BusinessException("负责人不存在"));
        }

        // 更新场地信息
        if (StringUtils.hasText(updateDTO.getRoomName())) {
            labRoom.setRoomName(updateDTO.getRoomName());
        }
        if (StringUtils.hasText(updateDTO.getRoomCode())) {
            labRoom.setRoomCode(updateDTO.getRoomCode());
        }
        if (updateDTO.getCategoryId() != null) {
            labRoom.setCategoryId(updateDTO.getCategoryId());
        }
        if (updateDTO.getDeptId() != null) {
            labRoom.setDeptId(updateDTO.getDeptId());
        }
        if (updateDTO.getLocation() != null) {
            labRoom.setLocation(updateDTO.getLocation());
        }
        if (updateDTO.getArea() != null) {
            labRoom.setArea(updateDTO.getArea());
        }
        if (updateDTO.getCapacity() != null) {
            labRoom.setCapacity(updateDTO.getCapacity());
        }
        if (StringUtils.hasText(updateDTO.getIsCrossDept())) {
            labRoom.setIsCrossDept(updateDTO.getIsCrossDept());
        }
        if (updateDTO.getImageUrl() != null) {
            labRoom.setImageUrl(updateDTO.getImageUrl());
        }
        if (updateDTO.getManagerId() != null) {
            labRoom.setManagerId(updateDTO.getManagerId());
        }
        if (updateDTO.getRemark() != null) {
            labRoom.setRemark(updateDTO.getRemark());
        }

        // 保存更新
        labRoom = labRoomRepository.save(labRoom);

        // 获取关联信息
        if (department == null && labRoom.getDeptId() != null) {
            department = departmentRepository.findById(labRoom.getDeptId()).orElse(null);
        }
        if (category == null && labRoom.getCategoryId() != null) {
            category = resourceCategoryRepository.findById(labRoom.getCategoryId()).orElse(null);
        }
        if (manager == null && labRoom.getManagerId() != null) {
            manager = userRepository.findById(labRoom.getManagerId()).orElse(null);
        }

        // 转换为VO并返回
        return convertToVO(labRoom, department, category, manager);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteLabRoom(Long id) {
        log.info("删除场地，场地ID：{}", id);

        // 查询场地
        LabRoomDO labRoom = labRoomRepository.findById(id)
                .orElseThrow(() -> new BusinessException("场地不存在"));

        // 检查场地状态，占用中的场地不能删除
        if ("1".equals(labRoom.getStatus())) {
            throw new BusinessException("占用中的场地不能删除");
        }

        // 删除场地
        labRoomRepository.deleteById(id);
    }

    @Override
    public LabRoomVO getLabRoomById(Long id) {
        log.info("查询场地详情，场地ID：{}", id);

        LabRoomDO labRoom = labRoomRepository.findById(id)
                .orElseThrow(() -> new BusinessException("场地不存在"));

        // 获取关联信息
        DepartmentDO department = null;
        ResourceCategoryDO category = null;
        UserDO manager = null;

        if (labRoom.getDeptId() != null) {
            department = departmentRepository.findById(labRoom.getDeptId()).orElse(null);
        }
        if (labRoom.getCategoryId() != null) {
            category = resourceCategoryRepository.findById(labRoom.getCategoryId()).orElse(null);
        }
        if (labRoom.getManagerId() != null) {
            manager = userRepository.findById(labRoom.getManagerId()).orElse(null);
        }

        return convertToVO(labRoom, department, category, manager);
    }

    @Override
    public PageResult<LabRoomVO> listLabRooms(LabRoomQueryDTO queryDTO) {
        log.info("分页查询场地列表，查询条件：{}", queryDTO);

        // 构建分页参数
        Pageable pageable = PageRequest.of(
                queryDTO.getPageNum() - 1,
                queryDTO.getPageSize(),
                Sort.by(Sort.Direction.DESC, "createTime")
        );

        // 处理空字符串参数，将其转换为null
        String roomName = StringUtils.hasText(queryDTO.getRoomName()) ? queryDTO.getRoomName() : null;
        String roomCode = StringUtils.hasText(queryDTO.getRoomCode()) ? queryDTO.getRoomCode() : null;
        String status = StringUtils.hasText(queryDTO.getStatus()) ? queryDTO.getStatus() : null;

        // 查询场地列表
        Page<LabRoomDO> page = labRoomRepository.findByConditions(
                roomName,
                roomCode,
                queryDTO.getCategoryId(),
                queryDTO.getDeptId(),
                status,
                pageable
        );

        // 转换为VO列表
        List<LabRoomVO> voList = page.getContent().stream()
                .map(labRoom -> {
                    DepartmentDO department = null;
                    ResourceCategoryDO category = null;
                    UserDO manager = null;

                    if (labRoom.getDeptId() != null) {
                        department = departmentRepository.findById(labRoom.getDeptId()).orElse(null);
                    }
                    if (labRoom.getCategoryId() != null) {
                        category = resourceCategoryRepository.findById(labRoom.getCategoryId()).orElse(null);
                    }
                    if (labRoom.getManagerId() != null) {
                        manager = userRepository.findById(labRoom.getManagerId()).orElse(null);
                    }

                    return convertToVO(labRoom, department, category, manager);
                })
                .collect(Collectors.toList());

        // 返回分页结果
        return PageResult.<LabRoomVO>builder()
                .list(voList)
                .total(page.getTotalElements())
                .pageNum(queryDTO.getPageNum())
                .pageSize(queryDTO.getPageSize())
                .build();
    }

    @Override
    public List<LabRoomVO> listLabRoomsByStatus(String status) {
        log.info("根据状态查询场地列表，状态：{}", status);

        List<LabRoomDO> labRooms = labRoomRepository.findAllByStatus(status);

        return labRooms.stream()
                .map(labRoom -> {
                    DepartmentDO department = null;
                    ResourceCategoryDO category = null;
                    UserDO manager = null;

                    if (labRoom.getDeptId() != null) {
                        department = departmentRepository.findById(labRoom.getDeptId()).orElse(null);
                    }
                    if (labRoom.getCategoryId() != null) {
                        category = resourceCategoryRepository.findById(labRoom.getCategoryId()).orElse(null);
                    }
                    if (labRoom.getManagerId() != null) {
                        manager = userRepository.findById(labRoom.getManagerId()).orElse(null);
                    }

                    return convertToVO(labRoom, department, category, manager);
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<LabRoomVO> listLabRoomsByDeptId(Long deptId) {
        log.info("根据院系ID查询场地列表，院系ID：{}", deptId);

        List<LabRoomDO> labRooms = labRoomRepository.findByDeptId(deptId);

        return labRooms.stream()
                .map(labRoom -> {
                    DepartmentDO department = null;
                    ResourceCategoryDO category = null;
                    UserDO manager = null;

                    if (labRoom.getDeptId() != null) {
                        department = departmentRepository.findById(labRoom.getDeptId()).orElse(null);
                    }
                    if (labRoom.getCategoryId() != null) {
                        category = resourceCategoryRepository.findById(labRoom.getCategoryId()).orElse(null);
                    }
                    if (labRoom.getManagerId() != null) {
                        manager = userRepository.findById(labRoom.getManagerId()).orElse(null);
                    }

                    return convertToVO(labRoom, department, category, manager);
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, String status) {
        log.info("更新场地状态，场地ID：{}，状态：{}", id, status);

        // 验证状态值
        if (!"0".equals(status) && !"1".equals(status) && !"2".equals(status)) {
            throw new BusinessException("状态值无效，应为：0-空闲，1-占用，2-维护中");
        }

        // 查询场地
        LabRoomDO labRoom = labRoomRepository.findById(id)
                .orElseThrow(() -> new BusinessException("场地不存在"));

        // 更新状态
        labRoom.setStatus(status);
        labRoomRepository.save(labRoom);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void uploadImage(Long id, String imageUrl) {
        log.info("上传场地图片，场地ID：{}，图片路径：{}", id, imageUrl);

        // 查询场地
        LabRoomDO labRoom = labRoomRepository.findById(id)
                .orElseThrow(() -> new BusinessException("场地不存在"));

        // 更新图片路径
        labRoom.setImageUrl(imageUrl);
        labRoomRepository.save(labRoom);
    }

    @Override
    public List<LabRoomVO> listCrossDeptLabRooms() {
        log.info("查询可跨院系的场地列表");

        // 查询空闲状态且可跨院系的场地
        List<LabRoomDO> labRooms = labRoomRepository.findByStatusAndIsCrossDept("0", "1");

        return labRooms.stream()
                .map(labRoom -> {
                    DepartmentDO department = null;
                    ResourceCategoryDO category = null;
                    UserDO manager = null;

                    if (labRoom.getDeptId() != null) {
                        department = departmentRepository.findById(labRoom.getDeptId()).orElse(null);
                    }
                    if (labRoom.getCategoryId() != null) {
                        category = resourceCategoryRepository.findById(labRoom.getCategoryId()).orElse(null);
                    }
                    if (labRoom.getManagerId() != null) {
                        manager = userRepository.findById(labRoom.getManagerId()).orElse(null);
                    }

                    return convertToVO(labRoom, department, category, manager);
                })
                .collect(Collectors.toList());
    }

    /**
     * 查询空闲状态的场地列表
     */
    public List<LabRoomVO> listAvailableLabRooms() {
        log.info("查询空闲状态的场地列表");

        List<LabRoomDO> labRooms = labRoomRepository.findAllByStatus("0");

        return labRooms.stream()
                .map(labRoom -> {
                    DepartmentDO department = null;
                    ResourceCategoryDO category = null;
                    UserDO manager = null;

                    if (labRoom.getDeptId() != null) {
                        department = departmentRepository.findById(labRoom.getDeptId()).orElse(null);
                    }
                    if (labRoom.getCategoryId() != null) {
                        category = resourceCategoryRepository.findById(labRoom.getCategoryId()).orElse(null);
                    }
                    if (labRoom.getManagerId() != null) {
                        manager = userRepository.findById(labRoom.getManagerId()).orElse(null);
                    }

                    return convertToVO(labRoom, department, category, manager);
                })
                .collect(Collectors.toList());
    }

    /**
     * 将实体转换为VO
     * 
     * @param labRoom 场地实体
     * @param department 院系
     * @param category 分类
     * @param manager 负责人
     * @return 场地VO
     */
    private LabRoomVO convertToVO(LabRoomDO labRoom, DepartmentDO department, ResourceCategoryDO category, UserDO manager) {
        LabRoomVO vo = new LabRoomVO();
        vo.setId(labRoom.getId());
        vo.setRoomName(labRoom.getRoomName());
        vo.setRoomCode(labRoom.getRoomCode());
        vo.setCategoryId(labRoom.getCategoryId());
        vo.setCategoryName(category != null ? category.getCategoryName() : null);
        vo.setDeptId(labRoom.getDeptId());
        vo.setDeptName(department != null ? department.getDeptName() : null);
        vo.setLocation(labRoom.getLocation());
        vo.setArea(labRoom.getArea());
        vo.setCapacity(labRoom.getCapacity());
        vo.setStatus(labRoom.getStatus());
        vo.setStatusDesc(getStatusDesc(labRoom.getStatus()));
        vo.setIsCrossDept(labRoom.getIsCrossDept());
        vo.setIsCrossDeptDesc("1".equals(labRoom.getIsCrossDept()) ? "是" : "否");
        vo.setImageUrl(labRoom.getImageUrl());
        vo.setManagerId(labRoom.getManagerId());
        vo.setManagerName(manager != null ? manager.getRealName() : null);
        vo.setCreateTime(labRoom.getCreateTime());
        vo.setUpdateTime(labRoom.getUpdateTime());
        vo.setRemark(labRoom.getRemark());
        return vo;
    }
    
    /**
     * 转换为VO
     */
    private LabRoomVO convertToVO(LabRoomDO labRoom) {
        LabRoomVO vo = new LabRoomVO();
        vo.setId(labRoom.getId());
        vo.setRoomName(labRoom.getRoomName());
        vo.setRoomCode(labRoom.getRoomCode());
        vo.setCategoryId(labRoom.getCategoryId());
        vo.setDeptId(labRoom.getDeptId());
        vo.setLocation(labRoom.getLocation());
        vo.setArea(labRoom.getArea());
        vo.setCapacity(labRoom.getCapacity());
        vo.setStatus(labRoom.getStatus());
        vo.setIsCrossDept(labRoom.getIsCrossDept());
        vo.setImageUrl(labRoom.getImageUrl());
        vo.setManagerId(labRoom.getManagerId());
        vo.setCreateTime(labRoom.getCreateTime());
        vo.setUpdateTime(labRoom.getUpdateTime());
        
        // 设置院系名称
        if (labRoom.getDeptId() != null) {
            departmentRepository.findById(labRoom.getDeptId())
                    .ifPresent(dept -> vo.setDeptName(dept.getDeptName()));
        }
        
        // 设置分类名称
        if (labRoom.getCategoryId() != null) {
            resourceCategoryRepository.findById(labRoom.getCategoryId())
                    .ifPresent(category -> vo.setCategoryName(category.getCategoryName()));
        }
        
        // 设置负责人姓名
        if (labRoom.getManagerId() != null) {
            userRepository.findById(labRoom.getManagerId())
                    .ifPresent(user -> vo.setManagerName(user.getRealName()));
        }
        
        // 设置状态描述
        if ("0".equals(labRoom.getStatus())) {
            vo.setStatusDesc("空闲");
        } else if ("1".equals(labRoom.getStatus())) {
            vo.setStatusDesc("占用");
        } else if ("2".equals(labRoom.getStatus())) {
            vo.setStatusDesc("维护中");
        }
        
        return vo;
    }

    /**
     * 获取状态描述
     * 
     * @param status 状态
     * @return 状态描述
     */
    private String getStatusDesc(String status) {
        if ("0".equals(status)) {
            return "空闲";
        } else if ("1".equals(status)) {
            return "占用";
        } else if ("2".equals(status)) {
            return "维护中";
        }
        return "未知";
    }

    @Override
    public PageResult<LabRoomVO> listAvailableLabRoomsPaged(Long deptId, Long categoryId, Integer minCapacity, Integer pageNum, Integer pageSize) {
        try {
            // 使用 id 作为排序字段，避免 createTime 字段映射问题
            Pageable pageable = PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.DESC, "id"));
            
            // 构建查询条件
            Specification<LabRoomDO> spec = (root, query, cb) -> {
                List<Predicate> predicates = new ArrayList<>();
                
                // 只查询状态正常的实验室
                predicates.add(cb.equal(root.get("status"), "0"));
                
                // 所属院系
                if (deptId != null) {
                    predicates.add(cb.equal(root.get("deptId"), deptId));
                }
                
                // 分类
                if (categoryId != null) {
                    predicates.add(cb.equal(root.get("categoryId"), categoryId));
                }
                
                // 最小容纳人数
                if (minCapacity != null) {
                    predicates.add(cb.ge(root.get("capacity"), minCapacity));
                }
                
                return cb.and(predicates.toArray(new Predicate[0]));
            };
            
            Page<LabRoomDO> pageResult = labRoomRepository.findAll(spec, pageable);
            
            List<LabRoomVO> list = pageResult.getContent().stream()
                    .map(this::convertToVO)
                    .collect(Collectors.toList());
            
            return new PageResult<>(list, pageResult.getTotalElements(), pageNum);
        } catch (Exception e) {
            log.error("查询可用场地列表失败", e);
            // 如果查询失败，返回空结果
            return new PageResult<>(new ArrayList<>(), 0L, pageNum);
        }
    }
}