package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.interceptor.entity.NotificationLogDO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * 通知日志数据访问层接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface NotificationLogRepository extends JpaRepository<NotificationLogDO, Long>, JpaSpecificationExecutor<NotificationLogDO> {

    /**
     * 查询所有通知日志（带筛选条件）
     */
    @Query(value = "SELECT id, user_id as userId, user_name as userName, type, channel, title, " +
            "content, receiver, status, send_time as sendTime, is_read as isRead, read_time as readTime, " +
            "error_message as errorMessage, create_time as createTime " +
            "FROM t_notification_log " +
            "WHERE (:type IS NULL OR type = :type) " +
            "AND (:channel IS NULL OR channel = :channel) " +
            "AND (:status IS NULL OR status = :status) " +
            "AND (:receiver IS NULL OR receiver LIKE CONCAT('%', :receiver, '%')) " +
            "AND (:startDate IS NULL OR DATE(create_time) >= :startDate) " +
            "AND (:endDate IS NULL OR DATE(create_time) <= :endDate) " +
            "ORDER BY create_time DESC " +
            "LIMIT :size OFFSET :offset", nativeQuery = true)
    List<Map<String, Object>> findAll(@Param("type") String type,
                                        @Param("channel") String channel,
                                        @Param("status") String status,
                                        @Param("receiver") String receiver,
                                        @Param("startDate") String startDate,
                                        @Param("endDate") String endDate,
                                        @Param("offset") Integer offset,
                                        @Param("size") Integer size);

    /**
     * 统计通知日志数量（带筛选条件）
     */
    @Query(value = "SELECT COUNT(*) FROM t_notification_log " +
            "WHERE (:type IS NULL OR type = :type) " +
            "AND (:channel IS NULL OR channel = :channel) " +
            "AND (:status IS NULL OR status = :status) " +
            "AND (:receiver IS NULL OR receiver LIKE CONCAT('%', :receiver, '%')) " +
            "AND (:startDate IS NULL OR DATE(create_time) >= :startDate) " +
            "AND (:endDate IS NULL OR DATE(create_time) <= :endDate)", nativeQuery = true)
    Long countAll(@Param("type") String type,
                  @Param("channel") String channel,
                  @Param("status") String status,
                  @Param("receiver") String receiver,
                  @Param("startDate") String startDate,
                  @Param("endDate") String endDate);

    /**
     * 标记通知为已读
     */
    @Modifying
    @Query("UPDATE NotificationLogDO n SET n.isRead = 1, n.readTime = CURRENT_TIMESTAMP WHERE n.id = :id")
    void markAsRead(@Param("id") Long id);

    /**
     * 统计用户未读通知数量
     */
    @Query("SELECT COUNT(n) FROM NotificationLogDO n WHERE n.userId = :userId AND n.isRead = 0")
    Long countUnread(@Param("userId") Long userId);

    /**
     * 查询用户的通知列表
     */
    @Query(value = "SELECT id, user_id as userId, user_name as userName, type, channel, title, " +
            "content, receiver, status, send_time as sendTime, is_read as isRead, read_time as readTime, " +
            "error_message as errorMessage, create_time as createTime " +
            "FROM t_notification_log " +
            "WHERE user_id = :userId " +
            "ORDER BY create_time DESC " +
            "LIMIT :size OFFSET :offset", nativeQuery = true)
    List<Map<String, Object>> findByUserId(@Param("userId") Long userId,
                                            @Param("offset") Integer offset,
                                            @Param("size") Integer size);

    /**
     * 统计用户通知数量
     */
    @Query("SELECT COUNT(n) FROM NotificationLogDO n WHERE n.userId = :userId")
    Long countByUserId(@Param("userId") Long userId);

    /**
     * 查询用户未读通知列表
     */
    List<NotificationLogDO> findByUserIdAndIsReadOrderByCreateTimeDesc(Long userId, Integer isRead);

    /**
     * 批量标记用户所有通知为已读
     */
    @Modifying
    @Query("UPDATE NotificationLogDO n SET n.isRead = 1, n.readTime = CURRENT_TIMESTAMP WHERE n.userId = :userId AND n.isRead = 0")
    int markAllAsReadByUserId(@Param("userId") Long userId);
}