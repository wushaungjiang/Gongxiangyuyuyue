package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.interceptor.entity.ResourceCategoryDO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 资源分类Repository接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface ResourceCategoryRepository extends JpaRepository<ResourceCategoryDO, Long> {

    /**
     * 根据分类名称查询
     * 
     * @param categoryName 分类名称
     * @return 分类实体
     */
    Optional<ResourceCategoryDO> findByCategoryName(String categoryName);

    /**
     * 根据资源类型查询分类列表
     * 
     * @param resourceType 资源类型（1场地 2设备 3耗材）
     * @return 分类列表
     */
    List<ResourceCategoryDO> findByResourceType(String resourceType);

    /**
     * 根据资源类型分页查询分类
     * 
     * @param resourceType 资源类型
     * @param pageable 分页参数
     * @return 分类分页列表
     */
    Page<ResourceCategoryDO> findByResourceType(String resourceType, Pageable pageable);

    /**
     * 多条件查询分类
     * 
     * @param categoryName 分类名称
     * @param resourceType 资源类型
     * @param pageable 分页参数
     * @return 分类分页列表
     */
    @Query("SELECT rc FROM ResourceCategoryDO rc WHERE " +
           "(:categoryName IS NULL OR rc.categoryName LIKE %:categoryName%) AND " +
           "(:resourceType IS NULL OR rc.resourceType = :resourceType)")
    Page<ResourceCategoryDO> findByConditions(
            @Param("categoryName") String categoryName,
            @Param("resourceType") String resourceType,
            Pageable pageable);

    /**
     * 查询所有分类并按排序字段排序
     * 
     * @param resourceType 资源类型
     * @return 分类列表
     */
    List<ResourceCategoryDO> findByResourceTypeOrderBySortOrderAsc(String resourceType);

    /**
     * 检查分类名称是否存在
     * 
     * @param categoryName 分类名称
     * @return 是否存在
     */
    boolean existsByCategoryName(String categoryName);

    /**
     * 查询所有分类并按排序字段排序
     * 
     * @return 分类列表
     */
    List<ResourceCategoryDO> findAllByOrderBySortOrderAsc();

}