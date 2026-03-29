package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.common.exception.BusinessException;
import com.shiyanshiziyuan.constant.SystemConstants;
import com.shiyanshiziyuan.dto.ReservationCreateDTO;
import com.shiyanshiziyuan.dto.ReservationQueryDTO;
import com.shiyanshiziyuan.dto.ReservationVO;
import com.shiyanshiziyuan.interceptor.entity.*;
import com.shiyanshiziyuan.repository.*;
import com.shiyanshiziyuan.service.ReservationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 预约申请服务实现类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final LabRoomRepository labRoomRepository;
    private final EquipmentRepository equipmentRepository;
    private final ConsumableRepository consumableRepository;
    private final ResourceCategoryRepository resourceCategoryRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final MaintenancePlanRepository maintenancePlanRepository;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitReservation(ReservationCreateDTO dto, Long userId, Long userDeptId) {
        log.info("提交预约申请，用户ID：{}，资源类型：{}，资源ID：{}", userId, dto.getResourceType(), dto.getResourceId());
        
        // 1. 基本参数校验
        if (dto.getResourceId() == null) {
            throw new BusinessException("资源ID不能为空");
        }
        if (dto.getResourceType() == null) {
            throw new BusinessException("资源类型不能为空");
        }
        
        // 解析时间
        LocalDateTime startTime = parseDateTime(dto.getStartTime());
        LocalDateTime endTime = parseDateTime(dto.getEndTime());
        
        // 2. 时间校验
        if (startTime == null || endTime == null) {
            throw new BusinessException("预约时间不能为空");
        }
        if (!startTime.isBefore(endTime)) {
            throw new BusinessException("开始时间必须早于结束时间");
        }
        if (startTime.toLocalTime().isBefore(LocalTime.of(8, 0))) {
            throw new BusinessException("预约时间必须在开放时间内（08:00-22:00）");
        }
        if (endTime.toLocalTime().isAfter(LocalTime.of(22, 0))) {
            throw new BusinessException("预约时间必须在开放时间内（08:00-22:00）");
        }
        
        // 3. 获取资源信息并校验资源状态
        String resourceName;
        Long resourceDeptId;
        boolean isCrossDept;
        
        if (SystemConstants.RESOURCE_TYPE_LAB_ROOM.equals(dto.getResourceType())) {
            LabRoomDO labRoom = labRoomRepository.findById(dto.getResourceId())
                    .orElseThrow(() -> new BusinessException("场地不存在"));
            
            if (!SystemConstants.RESOURCE_STATUS_AVAILABLE.equals(labRoom.getStatus())) {
                throw new BusinessException("该场地当前不可预约");
            }
            
            resourceName = labRoom.getRoomName();
            resourceDeptId = labRoom.getDeptId();
            isCrossDept = SystemConstants.YES.equals(labRoom.getIsCrossDept());
        } else if (SystemConstants.RESOURCE_TYPE_EQUIPMENT.equals(dto.getResourceType())) {
            EquipmentDO equipment = equipmentRepository.findById(dto.getResourceId())
                    .orElseThrow(() -> new BusinessException("设备不存在"));
            
            if (!SystemConstants.RESOURCE_STATUS_AVAILABLE.equals(equipment.getStatus())) {
                throw new BusinessException("该设备当前不可预约");
            }
            
            resourceName = equipment.getEquipmentName();
            resourceDeptId = equipment.getDeptId();
            isCrossDept = SystemConstants.YES.equals(equipment.getIsCrossDept());
        } else if (SystemConstants.RESOURCE_TYPE_CONSUMABLE.equals(dto.getResourceType())) {
            // 耗材预约
            ConsumableDO consumable = consumableRepository.findById(dto.getResourceId())
                    .orElseThrow(() -> new BusinessException("耗材不存在"));
            
            if (!SystemConstants.RESOURCE_STATUS_AVAILABLE.equals(consumable.getStatus())) {
                throw new BusinessException("该耗材当前不可预约");
            }
            
            // 检查库存
            Integer quantity = dto.getQuantity() != null ? dto.getQuantity() : 1;
            if (consumable.getStockQuantity() < quantity) {
                throw new BusinessException("耗材库存不足，当前库存：" + consumable.getStockQuantity());
            }
            
            resourceName = consumable.getConsumableName();
            resourceDeptId = consumable.getDeptId();
            isCrossDept = false;
        } else {
            throw new BusinessException("资源类型不正确");
        }
        
        // 4. 跨院系预约校验
        // 如果用户没有院系或资源没有院系，则跳过跨院系校验
        if (userDeptId != null && resourceDeptId != null 
                && !userDeptId.equals(resourceDeptId) && !isCrossDept) {
            throw new BusinessException("该资源不支持跨院系预约");
        }
        
        // 5. 预约冲突检测
        if (checkTimeConflict(dto.getResourceId(), dto.getResourceType(), 
                            startTime, endTime, null)) {
            throw new BusinessException("该时间段已被预约或与维护计划冲突");
        }
        
        // 6. 获取用户信息
        UserDO user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        // 7. 创建预约记录
        ReservationDO reservation = new ReservationDO();
        reservation.setUserId(userId);
        reservation.setUserName(user.getRealName());
        reservation.setResourceType(dto.getResourceType());
        reservation.setResourceId(dto.getResourceId());
        reservation.setResourceName(resourceName);
        reservation.setDeptId(userDeptId);
        // 设置预约日期（从开始时间提取日期部分）
        if (startTime != null) {
            reservation.setReservationDate(startTime.toLocalDate());
        }
        reservation.setStartTime(startTime);
        reservation.setEndTime(endTime);
        reservation.setReason(dto.getReason());
        reservation.setPurpose(dto.getReason()); // 同时设置purpose字段，兼容旧逻辑
        reservation.setParticipantCount(dto.getParticipantCount());
        reservation.setContactPerson(dto.getContactPerson());
        reservation.setContactPhone(dto.getContactPhone());
        reservation.setStatus("0"); // 待审批
        reservation.setRemark(dto.getRemark());
        reservation.setCreateBy(user.getUserName());
        
        ReservationDO savedReservation = reservationRepository.save(reservation);
        log.info("预约申请提交成功，预约ID：{}", savedReservation.getId());
        
        return savedReservation.getId();
    }
    
    /**
     * 解析日期时间字符串
     * 支持格式：yyyy-MM-ddTHH:mm:ss 或 yyyy-MM-dd HH:mm:ss
     */
    private LocalDateTime parseDateTime(String dateTimeStr) {
        if (dateTimeStr == null || dateTimeStr.trim().isEmpty()) {
            return null;
        }
        try {
            // 替换空格为T，支持两种格式
            String normalized = dateTimeStr.replace(" ", "T");
            return LocalDateTime.parse(normalized);
        } catch (Exception e) {
            log.error("解析日期时间失败：{}", dateTimeStr, e);
            throw new BusinessException("日期时间格式错误：" + dateTimeStr);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelReservation(Long id, Long userId) {
        log.info("取消预约申请，预约ID：{}，用户ID：{}", id, userId);
        
        ReservationDO reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("预约记录不存在"));
        
        // 校验是否是自己的预约
        if (!reservation.getUserId().equals(userId)) {
            throw new BusinessException("无权取消他人的预约");
        }
        
        // 校验预约状态
        if (!SystemConstants.RESERVATION_STATUS_PENDING.equals(reservation.getStatus())) {
            throw new BusinessException("只有待审批状态的预约可以取消");
        }
        
        // 更新状态为已取消
        reservation.setStatus(SystemConstants.RESERVATION_STATUS_CANCELLED);
        reservationRepository.save(reservation);
        
        log.info("预约取消成功，预约ID：{}", id);
    }

    @Override
    public ReservationVO getReservationById(Long id) {
        ReservationDO reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("预约记录不存在"));
        
        return convertToVO(reservation);
    }

    @Override
    public PageResult<ReservationVO> listReservations(ReservationQueryDTO dto) {
        Pageable pageable = PageRequest.of(dto.getPageNum() - 1, dto.getPageSize(), 
                                          Sort.by(Sort.Direction.DESC, "createTime"));
        
        Page<ReservationDO> page = reservationRepository.findByConditions(
                dto.getUserId(), dto.getUserName(), dto.getResourceType(),
                dto.getResourceId(), dto.getResourceName(), dto.getDeptId(),
                dto.getStatus(), dto.getStartTime(), dto.getEndTime(), pageable);
        
        List<ReservationVO> voList = page.getContent().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return PageResult.<ReservationVO>builder()
                .list(voList)
                .total(page.getTotalElements())
                .pages(page.getTotalPages())
                .pageNum(dto.getPageNum())
                .pageSize(dto.getPageSize())
                .build();
    }

    @Override
    public PageResult<ReservationVO> listMyReservations(Long userId, Integer pageNum, Integer pageSize, String resourceType, String status) {
        log.info("【Service层】查询我的预约列表，用户ID：{}，页码：{}，每页大小：{}，资源类型：{}，状态：{}", userId, pageNum, pageSize, resourceType, status);
        
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, 
                                          Sort.by(Sort.Direction.DESC, "createTime"));
        
        Page<ReservationDO> page;
        
        // 根据条件查询
        if (resourceType != null && !resourceType.isEmpty() && status != null && !status.isEmpty()) {
            // 同时过滤资源类型和状态
            log.info("【Service层】查询条件：用户ID + 资源类型 + 状态");
            page = reservationRepository.findByUserIdAndResourceTypeAndStatus(userId, resourceType, status, pageable);
        } else if (resourceType != null && !resourceType.isEmpty()) {
            // 只过滤资源类型
            log.info("【Service层】查询条件：用户ID + 资源类型");
            page = reservationRepository.findByUserIdAndResourceType(userId, resourceType, pageable);
        } else if (status != null && !status.isEmpty()) {
            // 只过滤状态
            log.info("【Service层】查询条件：用户ID + 状态");
            page = reservationRepository.findByUserIdAndStatus(userId, status, pageable);
        } else {
            // 不过滤
            log.info("【Service层】查询条件：仅用户ID");
            page = reservationRepository.findByUserId(userId, pageable);
        }
        
        log.info("【Service层】查询结果：总数 = {}，当前页数据量 = {}", page.getTotalElements(), page.getContent().size());
        
        List<ReservationVO> voList = page.getContent().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        log.info("【Service层】转换后的VO列表大小：{}", voList.size());
        
        return PageResult.<ReservationVO>builder()
                .list(voList)
                .total(page.getTotalElements())
                .pages(page.getTotalPages())
                .pageNum(pageNum)
                .pageSize(pageSize)
                .build();
    }

    @Override
    public List<ReservationVO> listAvailableResources(String resourceType, LocalDateTime startTime, 
                                                      LocalDateTime endTime, Long deptId, Long categoryId) {
        log.info("查询可用资源，资源类型：{}，开始时间：{}，结束时间：{}", resourceType, startTime, endTime);
        
        List<ReservationVO> result = new java.util.ArrayList<>();
        
        // 根据资源类型查询可用资源
        if (resourceType == null || "1".equals(resourceType) || "lab".equals(resourceType)) {
            // 场地
            List<LabRoomDO> labRooms = labRoomRepository.findAllByStatus("0");
            for (LabRoomDO labRoom : labRooms) {
                if (deptId != null && !deptId.equals(labRoom.getDeptId())) continue;
                if (categoryId != null && !categoryId.equals(labRoom.getCategoryId())) continue;
                
                ReservationVO vo = new ReservationVO();
                vo.setResourceId(labRoom.getId());
                vo.setResourceName(labRoom.getRoomName());
                vo.setResourceType("1");
                vo.setResourceTypeName("场地");
                vo.setLocation(labRoom.getLocation());
                vo.setCapacity(labRoom.getCapacity());
                
                // 查询分类名称
                if (labRoom.getCategoryId() != null) {
                    resourceCategoryRepository.findById(labRoom.getCategoryId())
                            .ifPresent(cat -> vo.setCategoryName(cat.getCategoryName()));
                }
                result.add(vo);
            }
        }
        
        if (resourceType == null || "2".equals(resourceType) || "equipment".equals(resourceType)) {
            // 设备
            List<EquipmentDO> equipments = equipmentRepository.findByStatus("0");
            for (EquipmentDO equipment : equipments) {
                if (deptId != null && !deptId.equals(equipment.getDeptId())) continue;
                
                ReservationVO vo = new ReservationVO();
                vo.setResourceId(equipment.getId());
                vo.setResourceName(equipment.getEquipmentName());
                vo.setResourceType("2");
                vo.setResourceTypeName("设备");
                vo.setLocation(equipment.getLabRoomName());
                vo.setAvailableQuantity(equipment.getAvailableQuantity());
                
                // 查询分类名称
                if (equipment.getCategory() != null) {
                    vo.setCategoryName(equipment.getCategory());
                }
                result.add(vo);
            }
        }
        
        if (resourceType == null || "3".equals(resourceType) || "consumable".equals(resourceType)) {
            // 耗材
            List<ConsumableDO> consumables = consumableRepository.findByStatus("0");
            for (ConsumableDO consumable : consumables) {
                if (deptId != null && !deptId.equals(consumable.getDeptId())) continue;
                
                ReservationVO vo = new ReservationVO();
                vo.setResourceId(consumable.getId());
                vo.setResourceName(consumable.getConsumableName());
                vo.setResourceType("3");
                vo.setResourceTypeName("耗材");
                vo.setStock(consumable.getStockQuantity());
                
                // 查询分类名称
                if (consumable.getCategoryId() != null) {
                    resourceCategoryRepository.findById(consumable.getCategoryId())
                            .ifPresent(cat -> vo.setCategoryName(cat.getCategoryName()));
                }
                result.add(vo);
            }
        }
        
        return result;
    }

    @Override
    public boolean checkTimeConflict(Long resourceId, String resourceType, LocalDateTime startTime, 
                                      LocalDateTime endTime, Long excludeReservationId) {
        log.info("检查预约冲突，资源ID：{}，资源类型：{}，开始时间：{}，结束时间：{}", 
                resourceId, resourceType, startTime, endTime);
        
        // 1. 检查与已有预约的冲突
        // 待审批和已通过的预约都需要检查
        List<String> statusList = Arrays.asList(
            SystemConstants.RESERVATION_STATUS_PENDING,
            SystemConstants.RESERVATION_STATUS_APPROVED
        );
        
        List<ReservationDO> conflictingReservations = reservationRepository
                .findConflictingReservations(resourceId, resourceType, startTime, endTime, statusList);
        
        // 如果是更新操作，排除当前预约记录
        if (excludeReservationId != null) {
            conflictingReservations = conflictingReservations.stream()
                    .filter(r -> !r.getId().equals(excludeReservationId))
                    .collect(Collectors.toList());
        }
        
        if (!conflictingReservations.isEmpty()) {
            log.warn("预约时间冲突，冲突预约数量：{}", conflictingReservations.size());
            return true;
        }
        
        // 2. 检查与维护计划的冲突
        List<MaintenancePlanDO> maintenancePlans = maintenancePlanRepository
                .findByResourceIdAndResourceTypeAndStatusIn(resourceId, resourceType,
                        Arrays.asList(SystemConstants.MAINTENANCE_STATUS_PENDING, 
                                    SystemConstants.MAINTENANCE_STATUS_IN_PROGRESS));
        
        for (MaintenancePlanDO plan : maintenancePlans) {
            if (plan.getPlanTime().isBefore(endTime) && plan.getPlanTime().isAfter(startTime)) {
                log.warn("预约时间与维护计划冲突，维护计划ID：{}", plan.getId());
                return true;
            }
        }
        
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateReservationStatus(Long id, String status) {
        ReservationDO reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("预约记录不存在"));
        
        reservation.setStatus(status);
        reservationRepository.save(reservation);
        
        log.info("预约状态更新成功，预约ID：{}，新状态：{}", id, status);
    }

    @Override
    public long countByStatus(String status) {
        return reservationRepository.countByStatus(status);
    }

    @Override
    public long countByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        return reservationRepository.countByTimeRange(startTime, endTime);
    }

    @Override
    public long countByDeptIdAndTimeRange(Long deptId, LocalDateTime startTime, LocalDateTime endTime) {
        return reservationRepository.countByDeptIdAndTimeRange(deptId, startTime, endTime);
    }

    /**
     * 将实体转换为VO
     */
    private ReservationVO convertToVO(ReservationDO reservation) {
        ReservationVO vo = new ReservationVO();
        vo.setId(reservation.getId());
        vo.setUserId(reservation.getUserId());
        vo.setUserName(reservation.getUserName());
        vo.setResourceType(reservation.getResourceType());
        vo.setResourceTypeName(getResourceTypeName(reservation.getResourceType()));
        vo.setResourceId(reservation.getResourceId());
        vo.setResourceName(reservation.getResourceName());
        vo.setDeptId(reservation.getDeptId());
        vo.setReservationDate(reservation.getReservationDate());
        vo.setStartTime(reservation.getStartTime());
        vo.setEndTime(reservation.getEndTime());
        vo.setPurpose(reservation.getPurpose());
        vo.setStatus(reservation.getStatus());
        vo.setStatusName(getReservationStatusName(reservation.getStatus()));
        vo.setCreateTime(reservation.getCreateTime());
        vo.setUpdateTime(reservation.getUpdateTime());
        vo.setRemark(reservation.getRemark());
        vo.setContactPerson(reservation.getContactPerson());
        vo.setContactPhone(reservation.getContactPhone());
        
        // 查询院系名称
        if (reservation.getDeptId() != null) {
            departmentRepository.findById(reservation.getDeptId())
                    .ifPresent(dept -> vo.setDeptName(dept.getDeptName()));
        }
        
        return vo;
    }

    /**
     * 获取资源类型名称
     */
    private String getResourceTypeName(String resourceType) {
        if (SystemConstants.RESOURCE_TYPE_LAB_ROOM.equals(resourceType)) {
            return "场地";
        } else if (SystemConstants.RESOURCE_TYPE_EQUIPMENT.equals(resourceType)) {
            return "设备";
        }
        return "未知";
    }

    /**
     * 获取预约状态名称
     */
    private String getReservationStatusName(String status) {
        switch (status) {
            case SystemConstants.RESERVATION_STATUS_PENDING:
                return "待审批";
            case SystemConstants.RESERVATION_STATUS_APPROVED:
                return "已通过";
            case SystemConstants.RESERVATION_STATUS_REJECTED:
                return "已驳回";
            case SystemConstants.RESERVATION_STATUS_CANCELLED:
                return "已取消";
            case SystemConstants.RESERVATION_STATUS_COMPLETED:
                return "已完成";
            case SystemConstants.RESERVATION_STATUS_TIMEOUT:
                return "已超时";
            default:
                return "未知";
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void forceCancelReservation(Long id, String reason) {
        log.info("强制取消预约，预约ID：{}，原因：{}", id, reason);
        
        ReservationDO reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("预约记录不存在"));
        
        // 更新状态为已取消
        reservation.setStatus(SystemConstants.RESERVATION_STATUS_CANCELLED);
        reservation.setRemark(reservation.getRemark() + " | 管理员强制取消原因：" + reason);
        reservationRepository.save(reservation);
        
        log.info("预约强制取消成功，预约ID：{}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adjustReservationTime(Long id, LocalDateTime startTime, LocalDateTime endTime) {
        log.info("调整预约时间，预约ID：{}，新时间：{} - {}", id, startTime, endTime);
        
        ReservationDO reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("预约记录不存在"));
        
        // 校验时间有效性
        if (startTime.isAfter(endTime)) {
            throw new BusinessException("开始时间不能晚于结束时间");
        }
        
        // 检查时间冲突
        if (checkTimeConflict(reservation.getResourceId(), reservation.getResourceType(), 
                            startTime, endTime, id)) {
            throw new BusinessException("该时间段已被预约或与维护计划冲突");
        }
        
        reservation.setStartTime(startTime);
        reservation.setEndTime(endTime);
        reservationRepository.save(reservation);
        
        log.info("预约时间调整成功，预约ID：{}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendTimeoutReminder(Long id) {
        log.info("发送超时提醒，预约ID：{}", id);
        
        ReservationDO reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("预约记录不存在"));
        
        // TODO: 实现发送提醒逻辑（邮件/短信/站内信）
        // 这里可以集成邮件服务或消息队列
        
        log.info("超时提醒发送成功，预约ID：{}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAsTimeout(Long id) {
        log.info("标记预约超时，预约ID：{}", id);
        
        ReservationDO reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("预约记录不存在"));
        
        reservation.setStatus(SystemConstants.RESERVATION_STATUS_TIMEOUT);
        reservationRepository.save(reservation);
        
        log.info("预约标记超时成功，预约ID：{}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeReservation(Long id) {
        log.info("完成预约，预约ID：{}", id);
        
        ReservationDO reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("预约记录不存在"));
        
        // 只有已通过的预约才能完成
        if (!SystemConstants.RESERVATION_STATUS_APPROVED.equals(reservation.getStatus())) {
            throw new BusinessException("只有已通过的预约才能标记为完成");
        }
        
        reservation.setStatus(SystemConstants.RESERVATION_STATUS_COMPLETED);
        reservationRepository.save(reservation);
        
        log.info("预约完成成功，预约ID：{}", id);
    }

}