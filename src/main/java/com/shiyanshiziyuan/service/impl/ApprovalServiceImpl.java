package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.common.exception.BusinessException;
import com.shiyanshiziyuan.constant.SystemConstants;
import com.shiyanshiziyuan.dto.ApprovalDTO;
import com.shiyanshiziyuan.dto.ApprovalRecordVO;
import com.shiyanshiziyuan.dto.BatchApprovalDTO;
import com.shiyanshiziyuan.interceptor.entity.*;
import com.shiyanshiziyuan.repository.*;
import com.shiyanshiziyuan.service.ApprovalService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 预约审批服务实现类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ApprovalServiceImpl implements ApprovalService {

    private final ReservationRepository reservationRepository;
    private final ApprovalRecordRepository approvalRecordRepository;
    private final LabRoomRepository labRoomRepository;
    private final EquipmentRepository equipmentRepository;
    private final UserRepository userRepository;

    /**
     * 审批预约申请
     * 
     * @param dto 审批DTO
     * @param approverId 审批人ID
     * @param approverName 审批人姓名
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveReservation(ApprovalDTO dto, Long approverId, String approverName) {
        log.info("审批预约申请，预约ID：{}，审批人：{}，审批结果：{}", dto.getReservationId(), approverName, dto.getStatus());

        // 查询预约申请
        ReservationDO reservation = reservationRepository.findById(dto.getReservationId())
                .orElseThrow(() -> new BusinessException("预约申请不存在"));

        // 校验预约状态
        if (!SystemConstants.RESERVATION_STATUS_PENDING.equals(reservation.getStatus())) {
            throw new BusinessException("该预约申请已处理，无法重复审批");
        }

        // 创建审批记录
        ApprovalRecordDO approvalRecord = new ApprovalRecordDO();
        approvalRecord.setReservationId(dto.getReservationId());
        approvalRecord.setApproverId(approverId);
        approvalRecord.setApproverName(approverName);
        approvalRecord.setApprovalTime(LocalDateTime.now());
        approvalRecord.setStatus(dto.getStatus());
        approvalRecord.setComment(dto.getComment());
        approvalRecordRepository.save(approvalRecord);

        // 更新预约状态
        reservation.setStatus(dto.getStatus());
        reservation.setUpdateBy(approverName);
        reservation.setUpdateTime(LocalDateTime.now());
        reservationRepository.save(reservation);

        // 如果审批通过，更新资源状态为占用
        if (SystemConstants.APPROVAL_STATUS_PASS.equals(dto.getStatus())) {
            updateResourceStatus(reservation, SystemConstants.RESOURCE_STATUS_OCCUPIED);
        }

        log.info("预约审批完成，预约ID：{}，审批结果：{}", dto.getReservationId(), dto.getStatus());
    }

    /**
     * 批量审批预约申请
     * 
     * @param dto 批量审批DTO
     * @param approverId 审批人ID
     * @param approverName 审批人姓名
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchApproveReservations(BatchApprovalDTO dto, Long approverId, String approverName) {
        log.info("批量审批预约申请，预约数量：{}，审批人：{}，审批结果：{}", dto.getReservationIds().size(), approverName, dto.getStatus());

        List<String> errorMessages = new ArrayList<>();
        
        for (Long reservationId : dto.getReservationIds()) {
            try {
                ApprovalDTO approvalDTO = new ApprovalDTO();
                approvalDTO.setReservationId(reservationId);
                approvalDTO.setStatus(dto.getStatus());
                approvalDTO.setComment(dto.getComment());
                
                approveReservation(approvalDTO, approverId, approverName);
            } catch (BusinessException e) {
                errorMessages.add("预约ID " + reservationId + "：" + e.getMessage());
            }
        }

        if (!errorMessages.isEmpty()) {
            log.warn("批量审批部分失败：{}", errorMessages);
            throw new BusinessException("批量审批部分失败：" + String.join("; ", errorMessages));
        }

        log.info("批量审批完成，成功处理 {} 条记录", dto.getReservationIds().size());
    }

    /**
     * 查询待审批列表
     * 
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 待审批列表
     */
    @Override
    public PageResult<ApprovalRecordVO> listPendingApprovals(Integer pageNum, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.DESC, "createTime"));
        
        // 查询待审批的预约申请
        Page<ReservationDO> page = reservationRepository.findByStatus(SystemConstants.RESERVATION_STATUS_PENDING, pageable);
        
        List<ApprovalRecordVO> voList = page.getContent().stream()
                .map(reservation -> {
                    ApprovalRecordVO vo = new ApprovalRecordVO();
                    vo.setReservationId(reservation.getId());
                    vo.setResourceName(reservation.getResourceName());
                    vo.setUserName(reservation.getUserName());
                    vo.setStartTime(reservation.getStartTime());
                    vo.setEndTime(reservation.getEndTime());
                    vo.setPurpose(reservation.getPurpose());
                    
                    // 查询用户电话
                    userRepository.findById(reservation.getUserId()).ifPresent(user -> {
                        vo.setPhone(user.getPhone());
                    });
                    
                    vo.setStatus(SystemConstants.RESERVATION_STATUS_PENDING);
                    vo.setStatusDesc("待审批");
                    vo.setCreateTime(reservation.getCreateTime());
                    return vo;
                })
                .collect(Collectors.toList());

        return new PageResult<>(voList, page.getTotalElements(), pageNum, pageSize);
    }

    /**
     * 查询审批记录列表
     * 
     * @param reservationId 预约ID
     * @return 审批记录列表
     */
    @Override
    public List<ApprovalRecordVO> listApprovalRecords(Long reservationId) {
        List<ApprovalRecordDO> records = approvalRecordRepository.findByReservationId(reservationId);
        
        return records.stream()
                .map(record -> {
                    ApprovalRecordVO vo = new ApprovalRecordVO();
                    vo.setId(record.getId());
                    vo.setReservationId(record.getReservationId());
                    vo.setApproverId(record.getApproverId());
                    vo.setApproverName(record.getApproverName());
                    vo.setApprovalTime(record.getApprovalTime());
                    vo.setStatus(record.getStatus());
                    vo.setStatusDesc(SystemConstants.APPROVAL_STATUS_PASS.equals(record.getStatus()) ? "通过" : "驳回");
                    vo.setComment(record.getComment());
                    vo.setCreateTime(record.getCreateTime());
                    return vo;
                })
                .collect(Collectors.toList());
    }

    /**
     * 查询我的审批记录
     * 
     * @param approverId 审批人ID
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 审批记录列表
     */
    @Override
    public PageResult<ApprovalRecordVO> listMyApprovals(Long approverId, Integer pageNum, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.DESC, "createTime"));
        
        Page<ApprovalRecordDO> page = approvalRecordRepository.findByApproverId(approverId, pageable);
        
        List<ApprovalRecordVO> voList = page.getContent().stream()
                .map(record -> {
                    ApprovalRecordVO vo = new ApprovalRecordVO();
                    vo.setId(record.getId());
                    vo.setReservationId(record.getReservationId());
                    vo.setApproverId(record.getApproverId());
                    vo.setApproverName(record.getApproverName());
                    vo.setApprovalTime(record.getApprovalTime());
                    vo.setStatus(record.getStatus());
                    vo.setStatusDesc(SystemConstants.APPROVAL_STATUS_PASS.equals(record.getStatus()) ? "通过" : "驳回");
                    vo.setComment(record.getComment());
                    vo.setCreateTime(record.getCreateTime());
                    return vo;
                })
                .collect(Collectors.toList());

        return new PageResult<>(voList, page.getTotalElements(), pageNum, pageSize);
    }

    /**
     * 更新资源状态
     * 
     * @param reservation 预约申请
     * @param status 状态
     */
    private void updateResourceStatus(ReservationDO reservation, String status) {
        String resourceType = reservation.getResourceType();
        Long resourceId = reservation.getResourceId();

        if (SystemConstants.RESOURCE_TYPE_LAB_ROOM.equals(resourceType)) {
            // 更新场地状态
            LabRoomDO labRoom = labRoomRepository.findById(resourceId)
                    .orElseThrow(() -> new BusinessException("场地不存在"));
            labRoom.setStatus(status);
            labRoom.setUpdateTime(LocalDateTime.now());
            labRoomRepository.save(labRoom);
        } else if (SystemConstants.RESOURCE_TYPE_EQUIPMENT.equals(resourceType)) {
            // 更新设备状态
            EquipmentDO equipment = equipmentRepository.findById(resourceId)
                    .orElseThrow(() -> new BusinessException("设备不存在"));
            equipment.setStatus(status);
            equipment.setUpdateTime(LocalDateTime.now());
            equipmentRepository.save(equipment);
        }
    }

}