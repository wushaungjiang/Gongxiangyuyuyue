package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.dto.ConsumablePickupDTO;
import com.shiyanshiziyuan.interceptor.entity.ConsumableDO;
import com.shiyanshiziyuan.interceptor.entity.ConsumablePickupDO;
import com.shiyanshiziyuan.interceptor.entity.UserDO;
import com.shiyanshiziyuan.repository.ConsumablePickupRepository;
import com.shiyanshiziyuan.repository.ConsumableRepository;
import com.shiyanshiziyuan.repository.UserRepository;
import com.shiyanshiziyuan.service.ConsumablePickupService;
import com.shiyanshiziyuan.service.OperationLogService;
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
 * 耗材领用登记服务实现
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ConsumablePickupServiceImpl implements ConsumablePickupService {

    private final ConsumablePickupRepository pickupRepository;
    private final ConsumableRepository consumableRepository;
    private final UserRepository userRepository;
    private final OperationLogService operationLogService;

    @Override
    @Transactional
    public ConsumablePickupDTO createPickupRequest(ConsumablePickupDTO dto, Long userId, String userName) {
        // 检查耗材是否存在
        ConsumableDO consumable = consumableRepository.findById(dto.getConsumableId())
                .orElseThrow(() -> new RuntimeException("耗材不存在"));

        // 检查库存是否充足
        if (consumable.getStock() < dto.getQuantity()) {
            throw new RuntimeException("库存不足");
        }

        // 创建领用记录
        ConsumablePickupDO pickup = new ConsumablePickupDO();
        pickup.setConsumableId(dto.getConsumableId());
        pickup.setConsumableName(consumable.getConsumableName());
        pickup.setUserId(userId);
        pickup.setUserName(userName);
        pickup.setQuantity(dto.getQuantity());
        pickup.setPurpose(dto.getPurpose());
        pickup.setStatus("PENDING"); // 待确认
        pickup.setRemark(dto.getRemark());
        pickup.setCreateTime(LocalDateTime.now());
        pickup.setUpdateTime(LocalDateTime.now());

        pickup = pickupRepository.save(pickup);

        return convertToDTO(pickup);
    }

    @Override
    @Transactional
    public void approvePickupRequest(Long id, Long approverId, String approverName, String status, String remark) {
        ConsumablePickupDO pickup = pickupRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("领用记录不存在"));

        if (!"PENDING".equals(pickup.getStatus())) {
            throw new RuntimeException("该领用申请已处理");
        }

        // 如果是批准，检查库存
        if ("APPROVED".equals(status)) {
            ConsumableDO consumable = consumableRepository.findById(pickup.getConsumableId())
                    .orElseThrow(() -> new RuntimeException("耗材不存在"));

            if (consumable.getStock() < pickup.getQuantity()) {
                throw new RuntimeException("库存不足，无法确认");
            }

            // 扣减库存
            consumable.setStock(consumable.getStock() - pickup.getQuantity());
            consumableRepository.save(consumable);
        }

        // 更新领用记录
        pickup.setStatus(status);
        pickup.setConfirmerId(approverId);
        pickup.setConfirmerName(approverName);
        pickup.setConfirmTime(LocalDateTime.now());
        if (remark != null) {
            pickup.setRemark(remark);
        }
        pickup.setUpdateTime(LocalDateTime.now());

        pickupRepository.save(pickup);
    }

    @Override
    @Transactional
    public void cancelPickup(Long id, Long userId) {
        ConsumablePickupDO pickup = pickupRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("领用记录不存在"));

        if (!"PENDING".equals(pickup.getStatus())) {
            throw new RuntimeException("该领用申请已处理，无法取消");
        }

        pickup.setStatus("CANCELLED");
        pickup.setUpdateTime(LocalDateTime.now());
        pickupRepository.save(pickup);
    }

    @Override
    @Transactional
    public void confirmPickup(Long id) {
        ConsumablePickupDO pickup = pickupRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("领用记录不存在"));

        if (!"APPROVED".equals(pickup.getStatus())) {
            throw new RuntimeException("该领用申请未批准，无法确认");
        }

        pickup.setStatus("CONFIRMED");
        pickup.setPickupTime(LocalDateTime.now());
        pickup.setUpdateTime(LocalDateTime.now());
        pickupRepository.save(pickup);
    }

    @Override
    public ConsumablePickupDTO getById(Long id) {
        ConsumablePickupDO pickup = pickupRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("领用记录不存在"));
        return convertToDTO(pickup);
    }

    @Override
    public PageResult<ConsumablePickupDTO> list(Integer page, Integer size, Long consumableId, Long userId, String status) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createTime"));

        Specification<ConsumablePickupDO> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (consumableId != null) {
                predicates.add(cb.equal(root.get("consumableId"), consumableId));
            }
            if (userId != null) {
                predicates.add(cb.equal(root.get("userId"), userId));
            }
            if (status != null && !status.isEmpty()) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<ConsumablePickupDO> pageResult = pickupRepository.findAll(spec, pageable);

        List<ConsumablePickupDTO> list = pageResult.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return new PageResult<>(pageResult.getTotalElements(), pageResult.getTotalPages(), list);
    }

    @Override
    public List<ConsumablePickupDTO> listByUser(Long userId) {
        return pickupRepository.findByUserIdOrderByCreateTimeDesc(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ConsumablePickupDTO> listByConsumable(Long consumableId) {
        return pickupRepository.findByConsumableIdOrderByCreateTimeDesc(consumableId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private ConsumablePickupDTO convertToDTO(ConsumablePickupDO pickup) {
        ConsumablePickupDTO dto = new ConsumablePickupDTO();
        dto.setId(pickup.getId());
        dto.setConsumableId(pickup.getConsumableId());
        dto.setConsumableName(pickup.getConsumableName());
        dto.setUserId(pickup.getUserId());
        dto.setUserName(pickup.getUserName());
        dto.setQuantity(pickup.getQuantity());
        dto.setPurpose(pickup.getPurpose());
        dto.setStatus(pickup.getStatus());
        dto.setPickupTime(pickup.getPickupTime());
        dto.setConfirmerId(pickup.getConfirmerId());
        dto.setConfirmerName(pickup.getConfirmerName());
        dto.setConfirmTime(pickup.getConfirmTime());
        dto.setRemark(pickup.getRemark());
        dto.setCreateTime(pickup.getCreateTime());
        dto.setUpdateTime(pickup.getUpdateTime());
        return dto;
    }
}