package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.dto.MaintenancePlanDTO;
import com.shiyanshiziyuan.dto.MaintenancePlanVO;
import com.shiyanshiziyuan.dto.MaintenanceRecordDTO;
import com.shiyanshiziyuan.dto.MaintenanceRecordVO;
import com.shiyanshiziyuan.interceptor.entity.MaintenancePlanDO;
import com.shiyanshiziyuan.interceptor.entity.MaintenanceRecordDO;
import com.shiyanshiziyuan.repository.MaintenancePlanRepository;
import com.shiyanshiziyuan.repository.MaintenanceRecordRepository;
import com.shiyanshiziyuan.service.MaintenanceService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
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

/**
 * 维护管理Service实现类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Service
public class MaintenanceServiceImpl implements MaintenanceService {

    @Autowired
    private MaintenancePlanRepository planRepository;

    @Autowired
    private MaintenanceRecordRepository recordRepository;

    @Override
    @Transactional
    public Long createPlan(MaintenancePlanDTO dto, Long userId, String userName) {
        MaintenancePlanDO entity = new MaintenancePlanDO();
        BeanUtils.copyProperties(dto, entity);
        entity.setCreatorId(userId);
        entity.setCreatorName(userName);
        entity.setCreateTime(LocalDateTime.now());
        entity.setUpdateTime(LocalDateTime.now());
        entity.setStatus("ACTIVE");
        planRepository.save(entity);
        return entity.getId();
    }

    @Override
    @Transactional
    public void updatePlan(Long id, MaintenancePlanDTO dto) {
        MaintenancePlanDO entity = planRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("维护计划不存在"));
        BeanUtils.copyProperties(dto, entity, "id", "creatorId", "creatorName", "createTime");
        entity.setUpdateTime(LocalDateTime.now());
        planRepository.save(entity);
    }

    @Override
    @Transactional
    public void deletePlan(Long id) {
        planRepository.deleteById(id);
    }

    @Override
    public MaintenancePlanVO getPlanById(Long id) {
        MaintenancePlanDO entity = planRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("维护计划不存在"));
        MaintenancePlanVO vo = new MaintenancePlanVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    @Override
    public PageResult<MaintenancePlanVO> listPlans(Long equipmentId, String status, Integer page, Integer size) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createTime"));

        Specification<MaintenancePlanDO> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (equipmentId != null) {
                predicates.add(cb.equal(root.get("resourceId"), equipmentId));
            }
            if (StringUtils.hasText(status)) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<MaintenancePlanDO> pageResult = planRepository.findAll(spec, pageable);

        List<MaintenancePlanVO> voList = new ArrayList<>();
        for (MaintenancePlanDO entity : pageResult.getContent()) {
            MaintenancePlanVO vo = new MaintenancePlanVO();
            BeanUtils.copyProperties(entity, vo);
            voList.add(vo);
        }

        return new PageResult<>(voList, pageResult.getTotalElements(), page, size);
    }

    @Override
    public List<MaintenancePlanDTO> listPlansByEquipment(Long equipmentId) {
        List<MaintenancePlanDO> entities = planRepository.findByResourceId(equipmentId);
        List<MaintenancePlanDTO> dtoList = new ArrayList<>();
        for (MaintenancePlanDO entity : entities) {
            MaintenancePlanDTO dto = new MaintenancePlanDTO();
            BeanUtils.copyProperties(entity, dto);
            dtoList.add(dto);
        }
        return dtoList;
    }

    @Override
    @Transactional
    public Long createRecord(MaintenanceRecordDTO dto, Long userId, String userName) {
        MaintenanceRecordDO entity = new MaintenanceRecordDO();
        BeanUtils.copyProperties(dto, entity);
        entity.setExecutorId(userId);
        entity.setExecutorName(userName);
        entity.setCreateTime(LocalDateTime.now());
        entity.setUpdateTime(LocalDateTime.now());
        recordRepository.save(entity);
        return entity.getId();
    }

    @Override
    @Transactional
    public void updateRecord(Long id, MaintenanceRecordDTO dto) {
        MaintenanceRecordDO entity = recordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("维护记录不存在"));
        BeanUtils.copyProperties(dto, entity, "id", "executorId", "executorName", "createTime");
        entity.setUpdateTime(LocalDateTime.now());
        recordRepository.save(entity);
    }

    @Override
    public MaintenanceRecordVO getRecordById(Long id) {
        MaintenanceRecordDO entity = recordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("维护记录不存在"));
        MaintenanceRecordVO vo = new MaintenanceRecordVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    @Override
    public PageResult<MaintenanceRecordVO> listRecords(Long equipmentId, Long planId, Integer page, Integer size) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createTime"));

        Specification<MaintenanceRecordDO> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (equipmentId != null) {
                predicates.add(cb.equal(root.get("resourceId"), equipmentId));
            }
            if (planId != null) {
                predicates.add(cb.equal(root.get("planId"), planId));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<MaintenanceRecordDO> pageResult = recordRepository.findAll(spec, pageable);

        List<MaintenanceRecordVO> voList = new ArrayList<>();
        for (MaintenanceRecordDO entity : pageResult.getContent()) {
            MaintenanceRecordVO vo = new MaintenanceRecordVO();
            BeanUtils.copyProperties(entity, vo);
            voList.add(vo);
        }

        return new PageResult<>(voList, pageResult.getTotalElements(), page, size);
    }

    @Override
    public List<MaintenanceRecordDTO> listRecordsByEquipment(Long equipmentId) {
        List<MaintenanceRecordDO> entities = recordRepository.findByResourceIdOrderByCreateTimeDesc(equipmentId);
        List<MaintenanceRecordDTO> dtoList = new ArrayList<>();
        for (MaintenanceRecordDO entity : entities) {
            MaintenanceRecordDTO dto = new MaintenanceRecordDTO();
            BeanUtils.copyProperties(entity, dto);
            dtoList.add(dto);
        }
        return dtoList;
    }
}
