package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.dto.ReservationCreateDTO;
import com.shiyanshiziyuan.dto.ReservationQueryDTO;
import com.shiyanshiziyuan.dto.ReservationVO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 预约申请服务接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
public interface ReservationService {

    /**
     * 提交预约申请
     * 包含跨院系预约校验和预约冲突检测
     * 
     * @param dto 预约创建DTO
     * @param userId 用户ID
     * @param userDeptId 用户院系ID
     * @return 预约ID
     */
    Long submitReservation(ReservationCreateDTO dto, Long userId, Long userDeptId);

    /**
     * 取消预约申请
     * 
     * @param id 预约ID
     * @param userId 用户ID
     */
    void cancelReservation(Long id, Long userId);

    /**
     * 根据ID查询预约详情
     * 
     * @param id 预约ID
     * @return 预约详情
     */
    ReservationVO getReservationById(Long id);

    /**
     * 分页查询预约列表
     * 
     * @param dto 查询条件DTO
     * @return 分页结果
     */
    PageResult<ReservationVO> listReservations(ReservationQueryDTO dto);

    /**
     * 查询用户自己的预约列表
     * 
     * @param userId 用户ID
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param resourceType 资源类型（可选，1=场地，2=设备）
     * @param status 预约状态（可选）
     * @return 分页结果
     */
    PageResult<ReservationVO> listMyReservations(Long userId, Integer pageNum, Integer pageSize, String resourceType, String status);

    /**
     * 查询可用资源列表
     * 根据时间、地点或设备类型查询未被预约的资源
     * 
     * @param resourceType 资源类型
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param deptId 院系ID（可选）
     * @param categoryId 分类ID（可选）
     * @return 可用资源列表
     */
    List<ReservationVO> listAvailableResources(String resourceType, LocalDateTime startTime, 
                                                 LocalDateTime endTime, Long deptId, Long categoryId);

    /**
     * 检查预约时间段是否冲突
     * 
     * @param resourceId 资源ID
     * @param resourceType 资源类型
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param excludeReservationId 排除的预约ID（用于更新时）
     * @return true表示冲突，false表示不冲突
     */
    boolean checkTimeConflict(Long resourceId, String resourceType, LocalDateTime startTime, 
                              LocalDateTime endTime, Long excludeReservationId);

    /**
     * 更新预约状态
     * 
     * @param id 预约ID
     * @param status 状态
     */
    void updateReservationStatus(Long id, String status);

    /**
     * 强制取消预约（管理员）
     * 
     * @param id 预约ID
     * @param reason 取消原因
     */
    void forceCancelReservation(Long id, String reason);

    /**
     * 调整预约时间
     * 
     * @param id 预约ID
     * @param startTime 新开始时间
     * @param endTime 新结束时间
     */
    void adjustReservationTime(Long id, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 发送超时提醒
     * 
     * @param id 预约ID
     */
    void sendTimeoutReminder(Long id);

    /**
     * 标记预约超时
     * 
     * @param id 预约ID
     */
    void markAsTimeout(Long id);

    /**
     * 完成预约
     * 
     * @param id 预约ID
     */
    void completeReservation(Long id);

    /**
     * 统计指定状态的预约数量
     * 
     * @param status 状态
     * @return 数量
     */
    long countByStatus(String status);

    /**
     * 统计指定时间段内的预约数量
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 数量
     */
    long countByTimeRange(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 统计指定院系在指定时间段内的预约数量
     * 
     * @param deptId 院系ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 数量
     */
    long countByDeptIdAndTimeRange(Long deptId, LocalDateTime startTime, LocalDateTime endTime);

}