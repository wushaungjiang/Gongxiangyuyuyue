package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.dto.AnnouncementDTO;
import com.shiyanshiziyuan.interceptor.entity.AnnouncementDO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * 公告服务接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
public interface AnnouncementService {
    
    /**
     * 创建公告
     */
    AnnouncementDTO createAnnouncement(AnnouncementDO announcement);
    
    /**
     * 更新公告
     */
    AnnouncementDTO updateAnnouncement(Long id, AnnouncementDO announcement);
    
    /**
     * 删除公告
     */
    void deleteAnnouncement(Long id);
    
    /**
     * 发布公告
     */
    AnnouncementDTO publishAnnouncement(Long id, Long publisherId, String publisherName);
    
    /**
     * 撤回公告
     */
    AnnouncementDTO unpublishAnnouncement(Long id);
    
    /**
     * 获取公告详情
     */
    AnnouncementDTO getAnnouncementById(Long id);
    
    /**
     * 增加浏览次数
     */
    void incrementViewCount(Long id);
    
    /**
     * 获取已发布的公告列表（分页）
     */
    Page<AnnouncementDTO> getPublishedAnnouncements(Pageable pageable);
    
    /**
     * 获取活跃公告（未过期）
     */
    List<AnnouncementDTO> getActiveAnnouncements();
    
    /**
     * 获取置顶公告
     */
    List<AnnouncementDTO> getTopAnnouncements();
    
    /**
     * 搜索公告
     */
    Page<AnnouncementDTO> searchAnnouncements(String keyword, String type, String status, Pageable pageable);
    
    /**
     * 设置置顶
     */
    AnnouncementDTO setTop(Long id, boolean isTop);
}