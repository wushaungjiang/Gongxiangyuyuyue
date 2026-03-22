package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.interceptor.entity.ReservationReminderDO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 预约提醒Repository
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface ReservationReminderRepository extends JpaRepository<ReservationReminderDO, Long> {

    /**
     * 根据预约ID查询提醒记录
     */
    List<ReservationReminderDO> findByReservationIdOrderByReminderTimeAsc(Long reservationId);

    /**
     * 根据用户ID查询提醒记录
     */
    List<ReservationReminderDO> findByUserIdOrderByReminderTimeDesc(Long userId);

    /**
     * 查询未发送的提醒
     */
    List<ReservationReminderDO> findByIsSentAndReminderTimeBefore(String isSent, LocalDateTime time);

    /**
     * 根据预约ID和提醒类型查询
     */
    ReservationReminderDO findByReservationIdAndReminderType(Long reservationId, String reminderType);
    
    /**
     * 删除已读且创建时间在指定时间之前的提醒
     */
    void deleteByIsReadTrueAndCreateTimeBefore(LocalDateTime createTime);
}