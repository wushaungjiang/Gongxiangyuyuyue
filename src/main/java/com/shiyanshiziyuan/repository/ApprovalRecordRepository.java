package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.interceptor.entity.ApprovalRecordDO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 预约审批记录数据访问层
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface ApprovalRecordRepository extends JpaRepository<ApprovalRecordDO, Long> {

    /**
     * 根据预约ID查询审批记录列表
     * 
     * @param reservationId 预约ID
     * @return 审批记录列表
     */
    List<ApprovalRecordDO> findByReservationId(Long reservationId);

    /**
     * 根据审批人ID查询审批记录列表
     * 
     * @param approverId 审批人ID
     * @return 审批记录列表
     */
    List<ApprovalRecordDO> findByApproverId(Long approverId);

    /**
     * 根据预约ID和审批结果查询审批记录
     * 
     * @param reservationId 预约ID
     * @param status 审批结果
     * @return 审批记录列表
     */
    List<ApprovalRecordDO> findByReservationIdAndStatus(Long reservationId, String status);

    /**
     * 根据审批人ID分页查询审批记录
     * 
     * @param approverId 审批人ID
     * @param pageable 分页参数
     * @return 审批记录分页列表
     */
    Page<ApprovalRecordDO> findByApproverId(Long approverId, Pageable pageable);

}