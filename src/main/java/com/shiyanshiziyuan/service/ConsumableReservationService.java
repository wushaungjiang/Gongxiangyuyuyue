package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.dto.ConsumableReservationRequestDTO;
import com.shiyanshiziyuan.dto.ConsumableReservationResponseDTO;
import com.shiyanshiziyuan.interceptor.entity.ConsumableDO;
import com.shiyanshiziyuan.interceptor.entity.ConsumableReservationDO;
import com.shiyanshiziyuan.interceptor.entity.UserDO;
import com.shiyanshiziyuan.repository.ConsumableRepository;
import com.shiyanshiziyuan.repository.ConsumableReservationRepository;
import com.shiyanshiziyuan.repository.UserRepository;
import com.shiyanshiziyuan.common.util.UserContextUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 耗材预约服务层
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@Service
public class ConsumableReservationService {

    @Autowired
    private ConsumableReservationRepository consumableReservationRepository;

    @Autowired
    private ConsumableRepository consumableRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * 创建耗材预约
     * 
     * @param requestDTO 预约请求
     * @return 预约ID
     */
    @Transactional
    public Long createReservation(ConsumableReservationRequestDTO requestDTO) {
        // 获取当前用户
        Long userId = UserContextUtil.getCurrentUserId();
        UserDO user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // 查询耗材信息
        ConsumableDO consumable = consumableRepository.findById(requestDTO.getConsumableId())
                .orElseThrow(() -> new RuntimeException("耗材不存在"));

        // 检查库存
        if (consumable.getStockQuantity() < requestDTO.getQuantity()) {
            throw new RuntimeException("库存不足");
        }

        // 检查限量管控（假设每个用户每月最多预约100个单位）
        LocalDateTime monthStart = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        LocalDateTime monthEnd = monthStart.plusMonths(1);
        Integer usedQuantity = consumableReservationRepository.sumQuantityByUserAndConsumableAndTimeRange(
                userId, requestDTO.getConsumableId(), monthStart, monthEnd);
        if (usedQuantity == null) {
            usedQuantity = 0;
        }
        if (usedQuantity + requestDTO.getQuantity() > 100) {
            throw new RuntimeException("超过每月限量管控");
        }

        // 创建预约记录
        ConsumableReservationDO reservation = new ConsumableReservationDO();
        reservation.setUserId(userId);
        reservation.setUserName(user.getRealName());
        reservation.setConsumableId(requestDTO.getConsumableId());
        reservation.setConsumableName(consumable.getConsumableName());
        reservation.setQuantity(requestDTO.getQuantity());
        reservation.setDeptId(user.getDeptId());
        reservation.setPurpose(requestDTO.getPurpose());
        reservation.setExpectedUseTime(requestDTO.getExpectedUseTime());
        reservation.setRemark(requestDTO.getRemark());
        reservation.setStatus("0"); // 待审批
        reservation.setCreateBy(user.getUserName());

        ConsumableReservationDO saved = consumableReservationRepository.save(reservation);
        return saved.getId();
    }

    /**
     * 取消预约
     * 
     * @param reservationId 预约ID
     * @param cancelReason 取消原因
     */
    @Transactional
    public void cancelReservation(Long reservationId, String cancelReason) {
        ConsumableReservationDO reservation = consumableReservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("预约记录不存在"));

        // 只有待审批或已通过的预约可以取消
        if (!"0".equals(reservation.getStatus()) && !"1".equals(reservation.getStatus())) {
            throw new RuntimeException("当前状态不允许取消");
        }

        reservation.setStatus("3"); // 已取消
        reservation.setCancelReason(cancelReason);
        reservation.setCancelTime(LocalDateTime.now());
        reservation.setUpdateBy(UserContextUtil.getCurrentUsername());

        consumableReservationRepository.save(reservation);
    }

    /**
     * 审批预约
     * 
     * @param reservationId 预约ID
     * @param approved 是否通过
     * @param comment 审批意见
     */
    @Transactional
    public void approveReservation(Long reservationId, Boolean approved, String comment) {
        ConsumableReservationDO reservation = consumableReservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("预约记录不存在"));

        if (!"0".equals(reservation.getStatus())) {
            throw new RuntimeException("只有待审批的预约可以审批");
        }

        Long userId = UserContextUtil.getCurrentUserId();
        UserDO user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        reservation.setStatus(approved ? "1" : "2"); // 1已通过 2已驳回
        reservation.setApproverId(userId);
        reservation.setApproverName(user.getRealName());
        reservation.setApprovalTime(LocalDateTime.now());
        reservation.setApprovalComment(comment);
        reservation.setUpdateBy(user.getUserName());

        // 如果通过，扣减库存
        if (approved) {
            ConsumableDO consumable = consumableRepository.findById(reservation.getConsumableId())
                    .orElseThrow(() -> new RuntimeException("耗材不存在"));
            
            if (consumable.getStockQuantity() < reservation.getQuantity()) {
                throw new RuntimeException("库存不足");
            }
            
            consumable.setStockQuantity(consumable.getStockQuantity() - reservation.getQuantity());
            consumableRepository.save(consumable);
        }

        consumableReservationRepository.save(reservation);
    }

    /**
     * 完成预约（领用确认）
     * 
     * @param reservationId 预约ID
     */
    @Transactional
    public void completeReservation(Long reservationId) {
        ConsumableReservationDO reservation = consumableReservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("预约记录不存在"));

        if (!"1".equals(reservation.getStatus())) {
            throw new RuntimeException("只有已通过的预约可以完成");
        }

        reservation.setStatus("4"); // 已完成
        reservation.setActualPickupTime(LocalDateTime.now());
        reservation.setUpdateBy(UserContextUtil.getCurrentUsername());

        consumableReservationRepository.save(reservation);
    }

    /**
     * 查询我的预约
     * 
     * @param consumableName 耗材名称（可选）
     * @param status 状态（可选）
     * @param page 页码
     * @param size 每页大小
     * @return 预约列表
     */
    public PageResult<ConsumableReservationResponseDTO> getMyReservations(String consumableName, String status, Integer page, Integer size) {
        try {
            Long userId = UserContextUtil.getCurrentUserId();
            
            // 使用 id 作为排序字段，避免 createTime 字段映射问题
            Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "id"));
            Page<ConsumableReservationDO> pageResult;
            
            // 处理空字符串，将其转换为null
            String validStatus = (status != null && status.trim().isEmpty()) ? null : status;
            String validConsumableName = (consumableName != null && consumableName.trim().isEmpty()) ? null : consumableName;
            
            // 构建查询条件
            if (validConsumableName != null && validStatus != null) {
                pageResult = consumableReservationRepository.findByUserIdAndConsumableNameContainingAndStatus(userId, validConsumableName, validStatus, pageable);
            } else if (validConsumableName != null) {
                pageResult = consumableReservationRepository.findByUserIdAndConsumableNameContaining(userId, validConsumableName, pageable);
            } else if (validStatus != null) {
                pageResult = consumableReservationRepository.findByUserIdAndStatus(userId, validStatus, pageable);
            } else {
                pageResult = consumableReservationRepository.findByUserId(userId, pageable);
            }

            List<ConsumableReservationResponseDTO> list = pageResult.getContent().stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());

            return new PageResult<>(list, pageResult.getTotalElements(), page);
        } catch (Exception e) {
            log.error("查询我的耗材预约列表失败", e);
            // 如果查询失败，返回空结果
            return new PageResult<>(new ArrayList<>(), 0L, page);
        }
    }

    /**
     * 查询待审批的预约列表（教师/管理员）
     * 
     * @param page 页码
     * @param size 每页大小
     * @return 预约列表
     */
    public PageResult<ConsumableReservationResponseDTO> getPendingReservations(Integer page, Integer size) {
        try {
            // 使用 id 作为排序字段，避免 createTime 字段映射问题
            Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "id"));
            Page<ConsumableReservationDO> pageResult = consumableReservationRepository.findByStatus("0", pageable);

            List<ConsumableReservationResponseDTO> list = pageResult.getContent().stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());

            return new PageResult<>(list, pageResult.getTotalElements(), page);
        } catch (Exception e) {
            log.error("查询待审批耗材预约列表失败", e);
            // 如果查询失败，返回空结果
            return new PageResult<>(new ArrayList<>(), 0L, page);
        }
    }

    /**
     * 多条件查询预约记录
     * 
     * @param userName 用户姓名
     * @param consumableName 耗材名称
     * @param status 状态
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param page 页码
     * @param size 每页大小
     * @return 预约列表
     */
    public PageResult<ConsumableReservationResponseDTO> searchReservations(
            String userName, String consumableName, String status,
            LocalDateTime startTime, LocalDateTime endTime,
            Integer page, Integer size) {
        
        // 使用 id 作为排序字段，避免 createTime 字段映射问题
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<ConsumableReservationDO> pageResult = consumableReservationRepository.findByConditions(
                null, userName, null, consumableName, null, status, startTime, endTime, pageable);

        List<ConsumableReservationResponseDTO> list = pageResult.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return new PageResult<>(list, pageResult.getTotalElements(), page);
    }

    /**
     * 获取预约详情
     * 
     * @param reservationId 预约ID
     * @return 预约详情
     */
    public ConsumableReservationResponseDTO getReservationDetail(Long reservationId) {
        ConsumableReservationDO reservation = consumableReservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("预约记录不存在"));
        
        return convertToDTO(reservation);
    }

    /**
     * 转换为DTO
     */
    private ConsumableReservationResponseDTO convertToDTO(ConsumableReservationDO reservation) {
        ConsumableReservationResponseDTO dto = new ConsumableReservationResponseDTO();
        BeanUtils.copyProperties(reservation, dto);

        // 设置状态名称
        Map<String, String> statusMap = new HashMap<>();
        statusMap.put("0", "待审批");
        statusMap.put("1", "已通过");
        statusMap.put("2", "已驳回");
        statusMap.put("3", "已取消");
        statusMap.put("4", "已完成");
        dto.setStatusName(statusMap.getOrDefault(reservation.getStatus(), "未知"));
        
        // 设置创建时间
        dto.setCreateTime(reservation.getCreateTime());

        // 查询耗材信息
        consumableRepository.findById(reservation.getConsumableId()).ifPresent(consumable -> {
            dto.setConsumableCode(consumable.getConsumableCode());
            dto.setSpecification(consumable.getSpecification());
            dto.setUnit(consumable.getUnit());
        });

        return dto;
    }

}