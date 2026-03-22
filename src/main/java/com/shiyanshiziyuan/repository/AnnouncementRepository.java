package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.interceptor.entity.AnnouncementDO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 公告Repository
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface AnnouncementRepository extends JpaRepository<AnnouncementDO, Long> {
    
    /**
     * 查找已发布的公告（分页）
     */
    Page<AnnouncementDO> findByStatusOrderByIsTopDescPriorityDescPublishTimeDesc(String status, Pageable pageable);
    
    /**
     * 查找已发布且未过期的公告
     */
    @Query("SELECT a FROM AnnouncementDO a WHERE a.status = 'PUBLISHED' " +
           "AND (a.expireTime IS NULL OR a.expireTime > :now) " +
           "ORDER BY a.isTop DESC, a.priority DESC, a.publishTime DESC")
    List<AnnouncementDO> findActiveAnnouncements(@Param("now") LocalDateTime now);
    
    /**
     * 根据类型查找公告
     */
    Page<AnnouncementDO> findByTypeAndStatusOrderByPriorityDescPublishTimeDesc(
            String type, String status, Pageable pageable);
    
    /**
     * 查找置顶公告
     */
    @Query("SELECT a FROM AnnouncementDO a WHERE a.status = 'PUBLISHED' AND a.isTop = true " +
           "AND (a.expireTime IS NULL OR a.expireTime > :now)")
    List<AnnouncementDO> findTopAnnouncements(@Param("now") LocalDateTime now);
    
    /**
     * 根据状态查找
     */
    Page<AnnouncementDO> findByStatusOrderByCreateTimeDesc(String status, Pageable pageable);
    
    /**
     * 搜索公告
     */
    @Query("SELECT a FROM AnnouncementDO a WHERE " +
           "(:keyword IS NULL OR a.title LIKE %:keyword% OR a.content LIKE %:keyword%) " +
           "AND (:type IS NULL OR a.type = :type) " +
           "AND (:status IS NULL OR a.status = :status) " +
           "ORDER BY a.isTop DESC, a.priority DESC, a.createTime DESC")
    Page<AnnouncementDO> searchAnnouncements(@Param("keyword") String keyword,
                                             @Param("type") String type,
                                             @Param("status") String status,
                                             Pageable pageable);
}