package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.interceptor.entity.OvertimeReminderDO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 超时提醒Repository
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface OvertimeReminderRepository extends JpaRepository<OvertimeReminderDO, Long> {

    /**
     * 根据用户ID查询未读提醒
     */
    List<OvertimeReminderDO> findByUserIdAndIsReadOrderByReminderTimeDesc(Long userId, String isRead);

    /**
     * 根据用户ID查询未读提醒（按创建时间排序）
     */
    List<OvertimeReminderDO> findByUserIdAndIsReadOrderByCreateTimeDesc(Long userId, String isRead);

    /**
     * 根据用户ID查询所有提醒
     */
    List<OvertimeReminderDO> findByUserIdOrderByReminderTimeDesc(Long userId);

    /**
     * 根据用户ID查询所有提醒（按创建时间排序）
     */
    List<OvertimeReminderDO> findByUserIdOrderByCreateTimeDesc(Long userId);

    /**
     * 根据用户ID和是否已读查询
     */
    List<OvertimeReminderDO> findByUserIdAndIsRead(Long userId, String isRead);

    /**
     * 根据预约ID查询
     */
    List<OvertimeReminderDO> findByReservationId(Long reservationId);

    /**
     * 统计用户未读提醒数量
     */
    @Query("SELECT COUNT(r) FROM OvertimeReminderDO r WHERE r.userId = :userId AND r.isRead = '0'")
    Long countUnreadByUserId(@Param("userId") Long userId);

    /**
     * 根据状态查询
     */
    List<OvertimeReminderDO> findByStatus(String status);

    /**
     * 根据是否已读和创建时间查询
     */
    List<OvertimeReminderDO> findByIsReadAndCreateTimeBefore(String isRead, java.time.LocalDateTime createTime);
    /**
     * 根据用户ID和已读状态统计数量
     */
    long countByUserIdAndIsRead(Long userId, String isRead);
}