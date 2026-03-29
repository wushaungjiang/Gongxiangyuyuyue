package com.shiyanshiziyuan.interceptor.repository;

import com.shiyanshiziyuan.interceptor.entity.UserFavoriteDO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 用户资源收藏 Repository
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface UserFavoriteRepository extends JpaRepository<UserFavoriteDO, Long> {

    /**
     * 根据用户 ID 查询收藏列表
     */
    List<UserFavoriteDO> findByUserId(Long userId);

    /**
     * 根据用户 ID 和资源类型查询收藏列表
     */
    List<UserFavoriteDO> findByUserIdAndResourceType(Long userId, String resourceType);

    /**
     * 检查用户是否已收藏某资源
     */
    boolean existsByUserIdAndResourceTypeAndResourceId(Long userId, String resourceType, Long resourceId);

    /**
     * 删除用户的收藏
     */
    void deleteByUserIdAndResourceTypeAndResourceId(Long userId, String resourceType, Long resourceId);

    /**
     * 统计用户收藏数量
     */
    long countByUserId(Long userId);

    /**
     * 查询用户收藏的资源 ID 列表（用于推荐算法）
     */
    @Query("SELECT uf.resourceId FROM UserFavoriteDO uf WHERE uf.userId = :userId AND uf.resourceType = :resourceType")
    List<Long> findResourceIdsByUserIdAndResourceType(@Param("userId") Long userId, @Param("resourceType") String resourceType);

}
