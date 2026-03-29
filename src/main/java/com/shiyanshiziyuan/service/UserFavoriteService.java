package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.dto.UserFavoriteVO;
import com.shiyanshiziyuan.common.PageResult;

import java.util.List;

/**
 * 用户资源收藏 Service
 * 
 * @author deqi1
 * @since 2024-01-01
 */
public interface UserFavoriteService {

    /**
     * 添加收藏
     * 
     * @param userId 用户 ID
     * @param resourceType 资源类型
     * @param resourceId 资源 ID
     */
    void addFavorite(Long userId, String resourceType, Long resourceId);

    /**
     * 取消收藏
     * 
     * @param userId 用户 ID
     * @param resourceType 资源类型
     * @param resourceId 资源 ID
     */
    void removeFavorite(Long userId, String resourceType, Long resourceId);

    /**
     * 查询用户收藏列表
     * 
     * @param userId 用户 ID
     * @param resourceType 资源类型（可选）
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 分页结果
     */
    PageResult<UserFavoriteVO> listFavorites(Long userId, String resourceType, Integer pageNum, Integer pageSize);

    /**
     * 检查是否已收藏
     * 
     * @param userId 用户 ID
     * @param resourceType 资源类型
     * @param resourceId 资源 ID
     * @return 是否已收藏
     */
    boolean isFavorite(Long userId, String resourceType, Long resourceId);

    /**
     * 获取用户收藏的资源 ID 列表（用于推荐）
     * 
     * @param userId 用户 ID
     * @param resourceType 资源类型
     * @return 资源 ID 列表
     */
    List<Long> getFavoriteResourceIds(Long userId, String resourceType);

}
