package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.dto.UserFavoriteVO;
import com.shiyanshiziyuan.interceptor.entity.UserFavoriteDO;
import com.shiyanshiziyuan.interceptor.repository.UserFavoriteRepository;
import com.shiyanshiziyuan.repository.LabRoomRepository;
import com.shiyanshiziyuan.repository.EquipmentRepository;
import com.shiyanshiziyuan.repository.ConsumableRepository;
import com.shiyanshiziyuan.service.UserFavoriteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户资源收藏 Service 实现
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserFavoriteServiceImpl implements UserFavoriteService {

    private final UserFavoriteRepository userFavoriteRepository;
    private final LabRoomRepository labRoomRepository;
    private final EquipmentRepository equipmentRepository;
    private final ConsumableRepository consumableRepository;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    @Transactional
    public void addFavorite(Long userId, String resourceType, Long resourceId) {
        log.info("添加收藏，userId: {}, resourceType: {}, resourceId: {}", userId, resourceType, resourceId);
        
        // 检查是否已收藏
        if (userFavoriteRepository.existsByUserIdAndResourceTypeAndResourceId(userId, resourceType, resourceId)) {
            log.warn("用户已收藏该资源，userId: {}, resourceId: {}", userId, resourceId);
            return;
        }

        UserFavoriteDO favorite = new UserFavoriteDO();
        favorite.setUserId(userId);
        favorite.setResourceType(resourceType);
        favorite.setResourceId(resourceId);
        
        userFavoriteRepository.save(favorite);
        log.info("添加收藏成功，favoriteId: {}", favorite.getId());
    }

    @Override
    @Transactional
    public void removeFavorite(Long userId, String resourceType, Long resourceId) {
        log.info("取消收藏，userId: {}, resourceType: {}, resourceId: {}", userId, resourceType, resourceId);
        userFavoriteRepository.deleteByUserIdAndResourceTypeAndResourceId(userId, resourceType, resourceId);
        log.info("取消收藏成功");
    }

    @Override
    public PageResult<UserFavoriteVO> listFavorites(Long userId, String resourceType, Integer pageNum, Integer pageSize) {
        log.info("查询收藏列表，userId: {}, resourceType: {}", userId, resourceType);
        
        List<UserFavoriteDO> allFavorites;
        if (resourceType == null || resourceType.isEmpty()) {
            allFavorites = userFavoriteRepository.findByUserId(userId);
        } else {
            allFavorites = userFavoriteRepository.findByUserIdAndResourceType(userId, resourceType);
        }

        // 前端分页（数据量不大时）
        int total = allFavorites.size();
        int fromIndex = (pageNum - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, total);
        
        List<UserFavoriteDO> pageData = fromIndex < total ? allFavorites.subList(fromIndex, toIndex) : new ArrayList<>();
        
        // 转换为 VO，并关联资源信息
        List<UserFavoriteVO> voList = pageData.stream().map(favorite -> {
            UserFavoriteVO vo = new UserFavoriteVO();
            vo.setId(favorite.getId());
            vo.setResourceType(favorite.getResourceType());
            vo.setResourceId(favorite.getResourceId());
            vo.setCreateTime(favorite.getCreateTime().format(FORMATTER));
            
            // 根据资源类型查询资源信息
            enrichResourceInfo(vo);
            
            return vo;
        }).collect(Collectors.toList());

        return new PageResult<>(voList, (long) total, pageNum, pageSize);
    }

    @Override
    public boolean isFavorite(Long userId, String resourceType, Long resourceId) {
        return userFavoriteRepository.existsByUserIdAndResourceTypeAndResourceId(userId, resourceType, resourceId);
    }

    @Override
    public List<Long> getFavoriteResourceIds(Long userId, String resourceType) {
        return userFavoriteRepository.findResourceIdsByUserIdAndResourceType(userId, resourceType);
    }

    /**
     * 填充资源信息
     */
    private void enrichResourceInfo(UserFavoriteVO vo) {
        try {
            switch (vo.getResourceType()) {
                case "1": // 场地
                    labRoomRepository.findById(vo.getResourceId()).ifPresent(room -> {
                        vo.setResourceName(room.getRoomName());
                        vo.setResourceImage(room.getImageUrl());
                        vo.setResourceStatus(room.getStatus());
                    });
                    break;
                case "2": // 设备
                    equipmentRepository.findById(vo.getResourceId()).ifPresent(equipment -> {
                        vo.setResourceName(equipment.getEquipmentName());
                        vo.setResourceImage(equipment.getImageUrl());
                        vo.setResourceStatus(equipment.getStatus());
                    });
                    break;
                case "3": // 耗材
                    consumableRepository.findById(vo.getResourceId()).ifPresent(consumable -> {
                        vo.setResourceName(consumable.getConsumableName());
                        vo.setResourceImage(consumable.getImageUrl());
                        vo.setResourceStatus(consumable.getStatus());
                    });
                    break;
            }
        } catch (Exception e) {
            log.error("获取资源信息失败，resourceId: {}", vo.getResourceId(), e);
        }
    }

}
