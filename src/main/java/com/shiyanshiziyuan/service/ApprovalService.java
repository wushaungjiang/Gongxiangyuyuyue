package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.dto.ApprovalDTO;
import com.shiyanshiziyuan.dto.ApprovalRecordVO;
import com.shiyanshiziyuan.dto.BatchApprovalDTO;

import java.util.List;

/**
 * 预约审批服务接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
public interface ApprovalService {

    /**
     * 审批预约申请
     * 
     * @param dto 审批DTO
     * @param approverId 审批人ID
     * @param approverName 审批人姓名
     * @return 操作结果
     */
    void approveReservation(ApprovalDTO dto, Long approverId, String approverName);

    /**
     * 批量审批预约申请
     * 
     * @param dto 批量审批DTO
     * @param approverId 审批人ID
     * @param approverName 审批人姓名
     * @return 操作结果
     */
    void batchApproveReservations(BatchApprovalDTO dto, Long approverId, String approverName);

    /**
     * 查询待审批列表
     * 
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 待审批列表
     */
    PageResult<ApprovalRecordVO> listPendingApprovals(Integer pageNum, Integer pageSize);

    /**
     * 查询审批记录列表
     * 
     * @param reservationId 预约ID
     * @return 审批记录列表
     */
    List<ApprovalRecordVO> listApprovalRecords(Long reservationId);

    /**
     * 查询我的审批记录
     * 
     * @param approverId 审批人ID
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 审批记录列表
     */
    PageResult<ApprovalRecordVO> listMyApprovals(Long approverId, Integer pageNum, Integer pageSize);

}