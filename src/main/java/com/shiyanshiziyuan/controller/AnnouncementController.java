package com.shiyanshiziyuan.controller;

import com.shiyanshiziyuan.dto.AnnouncementDTO;
import com.shiyanshiziyuan.common.Result;
import com.shiyanshiziyuan.interceptor.entity.AnnouncementDO;
import com.shiyanshiziyuan.interceptor.entity.UserDO;
import com.shiyanshiziyuan.repository.UserRepository;
import com.shiyanshiziyuan.service.AnnouncementService;
import com.shiyanshiziyuan.common.util.JwtUtils;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 公告Controller
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@RestController
@RequestMapping("/api/announcements")
@RequiredArgsConstructor
public class AnnouncementController {
    
    private final AnnouncementService announcementService;
    private final UserRepository userRepository;
    private final JwtUtils jwtUtils;
    
    /**
     * 创建公告（管理员）
     */
    @PostMapping
    public Result<AnnouncementDTO> createAnnouncement(@RequestBody AnnouncementDO announcement) {
        AnnouncementDTO result = announcementService.createAnnouncement(announcement);
        return Result.success(result);
    }
    
    /**
     * 更新公告（管理员）
     */
    @PutMapping("/{id}")
    public Result<AnnouncementDTO> updateAnnouncement(
            @PathVariable Long id,
            @RequestBody AnnouncementDO announcement) {
        AnnouncementDTO result = announcementService.updateAnnouncement(id, announcement);
        return Result.success(result);
    }
    
    /**
     * 删除公告（管理员）
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteAnnouncement(@PathVariable Long id) {
        announcementService.deleteAnnouncement(id);
        return Result.success(null);
    }
    
    /**
     * 发布公告（管理员）
     */
    @PostMapping("/{id}/publish")
    public Result<AnnouncementDTO> publishAnnouncement(
            @PathVariable Long id,
            HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        UserDO user = userRepository.findById(userId).orElse(null);
        String publisherName = user != null ? user.getRealName() : "管理员";
        
        AnnouncementDTO result = announcementService.publishAnnouncement(id, userId, publisherName);
        return Result.success(result);
    }
    
    /**
     * 撤回公告（管理员）
     */
    @PostMapping("/{id}/unpublish")
    public Result<AnnouncementDTO> unpublishAnnouncement(@PathVariable Long id) {
        AnnouncementDTO result = announcementService.unpublishAnnouncement(id);
        return Result.success(result);
    }
    
    /**
     * 设置置顶（管理员）
     */
    @PostMapping("/{id}/top")
    public Result<AnnouncementDTO> setTop(
            @PathVariable Long id,
            @RequestParam boolean isTop) {
        AnnouncementDTO result = announcementService.setTop(id, isTop);
        return Result.success(result);
    }
    
    /**
     * 获取公告详情
     */
    @GetMapping("/{id}")
    public Result<AnnouncementDTO> getAnnouncement(@PathVariable Long id) {
        announcementService.incrementViewCount(id);
        AnnouncementDTO result = announcementService.getAnnouncementById(id);
        return Result.success(result);
    }
    
    /**
     * 获取已发布公告列表（用户）
     */
    @GetMapping("/published")
    public Result<Map<String, Object>> getPublishedAnnouncements(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "isTop", "priority", "publishTime"));
        Page<AnnouncementDTO> pageResult = announcementService.getPublishedAnnouncements(pageable);
        
        Map<String, Object> result = new HashMap<>();
        result.put("content", pageResult.getContent());
        result.put("totalElements", pageResult.getTotalElements());
        result.put("totalPages", pageResult.getTotalPages());
        result.put("currentPage", pageResult.getNumber());
        
        return Result.success(result);
    }
    
    /**
     * 获取活跃公告（未过期）
     */
    @GetMapping("/active")
    public Result<List<AnnouncementDTO>> getActiveAnnouncements() {
        List<AnnouncementDTO> result = announcementService.getActiveAnnouncements();
        return Result.success(result);
    }
    
    /**
     * 获取置顶公告
     */
    @GetMapping("/top")
    public Result<List<AnnouncementDTO>> getTopAnnouncements() {
        List<AnnouncementDTO> result = announcementService.getTopAnnouncements();
        return Result.success(result);
    }
    
    /**
     * 搜索公告（管理员）
     */
    @GetMapping("/search")
    public Result<Map<String, Object>> searchAnnouncements(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "isTop", "priority", "createTime"));
        Page<AnnouncementDTO> pageResult = announcementService.searchAnnouncements(keyword, type, status, pageable);
        
        Map<String, Object> result = new HashMap<>();
        result.put("content", pageResult.getContent());
        result.put("totalElements", pageResult.getTotalElements());
        result.put("totalPages", pageResult.getTotalPages());
        result.put("currentPage", pageResult.getNumber());
        
        return Result.success(result);
    }
    
    /**
     * 获取公告类型列表
     */
    @GetMapping("/types")
    public Result<List<Map<String, String>>> getAnnouncementTypes() {
        List<Map<String, String>> types = List.of(
                Map.of("code", "NOTICE", "name", "通知公告"),
                Map.of("code", "POLICY", "name", "政策制度"),
                Map.of("code", "SAFETY", "name", "安全须知"),
                Map.of("code", "OTHER", "name", "其他")
        );
        return Result.success(types);
    }
    
    private Long getCurrentUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            return jwtUtils.getUserIdFromToken(token);
        }
        return null;
    }
}