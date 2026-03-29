package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.dto.AnnouncementDTO;
import com.shiyanshiziyuan.interceptor.entity.AnnouncementDO;
import com.shiyanshiziyuan.repository.AnnouncementRepository;
import com.shiyanshiziyuan.service.AnnouncementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 公告服务实现
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AnnouncementServiceImpl implements AnnouncementService {
    
    private final AnnouncementRepository announcementRepository;
    
    @Override
    @Transactional
    public AnnouncementDTO createAnnouncement(AnnouncementDO announcement) {
        announcement.setStatus("0"); // 0-草稿
        announcement.setViewCount(0);
        announcement.setDelFlag("0"); // 0-未删除
        AnnouncementDO saved = announcementRepository.save(announcement);
        log.info("创建公告: {}", saved.getTitle());
        return convertToDTO(saved);
    }
    
    @Override
    @Transactional
    public AnnouncementDTO updateAnnouncement(Long id, AnnouncementDO announcement) {
        AnnouncementDO existing = announcementRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("公告不存在"));
        
        existing.setTitle(announcement.getTitle());
        existing.setContent(announcement.getContent());
        existing.setType(announcement.getType());
        existing.setPriority(announcement.getPriority());
        existing.setExpireTime(announcement.getExpireTime());
        
        AnnouncementDO saved = announcementRepository.save(existing);
        log.info("更新公告: {}", saved.getTitle());
        return convertToDTO(saved);
    }
    
    @Override
    @Transactional
    public void deleteAnnouncement(Long id) {
        announcementRepository.deleteById(id);
        log.info("删除公告: {}", id);
    }
    
    @Override
    @Transactional
    public AnnouncementDTO publishAnnouncement(Long id, Long publisherId, String publisherName) {
        AnnouncementDO announcement = announcementRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("公告不存在"));
        
        announcement.setStatus("1"); // 1-已发布
        announcement.setPublisherId(publisherId);
        announcement.setPublisherName(publisherName);
        announcement.setPublishTime(LocalDateTime.now());
        
        AnnouncementDO saved = announcementRepository.save(announcement);
        log.info("发布公告: {}", saved.getTitle());
        return convertToDTO(saved);
    }
    
    @Override
    @Transactional
    public AnnouncementDTO unpublishAnnouncement(Long id) {
        AnnouncementDO announcement = announcementRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("公告不存在"));
        
        announcement.setStatus("2"); // 2-已下线
        AnnouncementDO saved = announcementRepository.save(announcement);
        log.info("撤回公告: {}", saved.getTitle());
        return convertToDTO(saved);
    }
    
    @Override
    public AnnouncementDTO getAnnouncementById(Long id) {
        return announcementRepository.findById(id)
                .map(this::convertToDTO)
                .orElse(null);
    }
    
    @Override
    @Transactional
    public void incrementViewCount(Long id) {
        announcementRepository.findById(id).ifPresent(announcement -> {
            announcement.setViewCount(announcement.getViewCount() + 1);
            announcementRepository.save(announcement);
        });
    }
    
    @Override
    public Page<AnnouncementDTO> getPublishedAnnouncements(Pageable pageable) {
        return announcementRepository.findByStatusOrderByIsTopDescPriorityDescPublishTimeDesc("1", pageable)
                .map(this::convertToDTO);
    }
    
    @Override
    public List<AnnouncementDTO> getActiveAnnouncements() {
        return announcementRepository.findActiveAnnouncements(LocalDateTime.now()).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<AnnouncementDTO> getTopAnnouncements() {
        return announcementRepository.findTopAnnouncements(LocalDateTime.now()).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<AnnouncementDTO> searchAnnouncements(String keyword, String type, String status, Pageable pageable) {
        return announcementRepository.searchAnnouncements(keyword, type, status, pageable)
                .map(this::convertToDTO);
    }
    
    @Override
    @Transactional
    public AnnouncementDTO setTop(Long id, boolean isTop) {
        AnnouncementDO announcement = announcementRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("公告不存在"));
        
        announcement.setIsTop(isTop);
        AnnouncementDO saved = announcementRepository.save(announcement);
        log.info("设置公告置顶状态: {} -> {}", saved.getTitle(), isTop);
        return convertToDTO(saved);
    }
    
    private AnnouncementDTO convertToDTO(AnnouncementDO entity) {
        AnnouncementDTO dto = new AnnouncementDTO();
        dto.setId(entity.getId());
        dto.setTitle(entity.getTitle());
        dto.setContent(entity.getContent());
        dto.setType(entity.getType());
        dto.setTypeText(getTypeText(entity.getType()));
        dto.setPriority(entity.getPriority());
        dto.setStatus(entity.getStatus());
        dto.setStatusText(getStatusText(entity.getStatus()));
        dto.setIsTop(entity.getIsTop());
        dto.setPublisherId(entity.getPublisherId());
        dto.setPublisherName(entity.getPublisherName());
        dto.setPublishTime(entity.getPublishTime());
        dto.setExpireTime(entity.getExpireTime());
        dto.setViewCount(entity.getViewCount());
        dto.setCreateTime(entity.getCreateTime());
        dto.setUpdateTime(entity.getUpdateTime());
        return dto;
    }
    
    private String getTypeText(String type) {
        return switch (type) {
            case "NOTICE" -> "通知公告";
            case "POLICY" -> "政策制度";
            case "SAFETY" -> "安全须知";
            case "OTHER" -> "其他";
            default -> "未知";
        };
    }
    
    private String getStatusText(String status) {
        return switch (status) {
            case "0" -> "草稿";
            case "1" -> "已发布";
            case "2" -> "已下线";
            default -> "未知";
        };
    }
}