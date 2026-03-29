package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.dto.ViolationRecordDTO;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 违规记录服务接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
public interface ViolationRecordService {

    /**
     * 创建违规记录
     */
    ViolationRecordDTO createViolation(ViolationRecordDTO dto);

    /**
     * 更新违规记录
     */
    ViolationRecordDTO updateViolation(Long id, ViolationRecordDTO dto);

    /**
     * 删除违规记录
     */
    void deleteViolation(Long id);

    /**
     * 根据ID查询
     */
    ViolationRecordDTO getById(Long id);

    /**
     * 分页查询用户违规记录
     */
    PageResult<ViolationRecordDTO> getUserViolations(Long userId, Pageable pageable);

    /**
     * 多条件搜索
     */
    PageResult<ViolationRecordDTO> search(Long userId, String userName, String userType, String violationType,
                                          String status, LocalDateTime startTime, LocalDateTime endTime,
                                          Pageable pageable);

    /**
     * 确认违规
     */
    ViolationRecordDTO confirmViolation(Long id);

    /**
     * 提交申诉
     */
    ViolationRecordDTO submitAppeal(Long id, String appealContent);

    /**
     * 处理申诉
     */
    ViolationRecordDTO handleAppeal(Long id, String appealResult, boolean accept);

    /**
     * 统计用户违规次数
     */
    Long countUserViolations(Long userId);

    /**
     * 统计用户总扣分
     */
    Integer sumUserPenaltyScore(Long userId);

    /**
     * 获取违规类型统计
     */
    List<Object[]> getViolationTypeStatistics(LocalDateTime start, LocalDateTime end);
}