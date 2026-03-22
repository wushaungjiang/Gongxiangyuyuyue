package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.dto.CategoryDTO;
import com.shiyanshiziyuan.dto.CategoryVO;
import com.shiyanshiziyuan.interceptor.entity.ResourceCategoryDO;
import com.shiyanshiziyuan.repository.ResourceCategoryRepository;
import com.shiyanshiziyuan.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 资源分类服务实现类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final ResourceCategoryRepository resourceCategoryRepository;

    @Override
    public List<CategoryVO> getCategoryList(String type) {
        List<ResourceCategoryDO> categories;
        
        if (type != null && !type.isEmpty()) {
            // 将前端类型转换为数据库类型
            String resourceType = convertType(type);
            categories = resourceCategoryRepository.findByResourceTypeOrderBySortOrderAsc(resourceType);
        } else {
            categories = resourceCategoryRepository.findAllByOrderBySortOrderAsc();
        }
        
        return categories.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CategoryVO createCategory(CategoryDTO dto) {
        ResourceCategoryDO category = new ResourceCategoryDO();
        category.setCategoryName(dto.getCategoryName());
        category.setResourceType(convertType(dto.getType()));
        category.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0);
        
        ResourceCategoryDO saved = resourceCategoryRepository.save(category);
        return convertToVO(saved);
    }

    @Override
    @Transactional
    public CategoryVO updateCategory(Long id, CategoryDTO dto) {
        ResourceCategoryDO category = resourceCategoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("分类不存在"));
        
        if (dto.getCategoryName() != null) {
            category.setCategoryName(dto.getCategoryName());
        }
        if (dto.getType() != null) {
            category.setResourceType(convertType(dto.getType()));
        }
        if (dto.getSortOrder() != null) {
            category.setSortOrder(dto.getSortOrder());
        }
        
        ResourceCategoryDO saved = resourceCategoryRepository.save(category);
        return convertToVO(saved);
    }

    @Override
    @Transactional
    public void deleteCategory(Long id) {
        resourceCategoryRepository.deleteById(id);
    }

    /**
     * 将前端类型转换为数据库类型
     */
    private String convertType(String type) {
        if (type == null) {
            return null;
        }
        return switch (type.toUpperCase()) {
            case "LAB" -> "1";
            case "EQUIPMENT" -> "2";
            case "CONSUMABLE" -> "3";
            default -> type;
        };
    }

    /**
     * 将数据库类型转换为前端类型
     */
    private String convertTypeToFrontend(String resourceType) {
        if (resourceType == null) {
            return null;
        }
        return switch (resourceType) {
            case "1" -> "LAB";
            case "2" -> "EQUIPMENT";
            case "3" -> "CONSUMABLE";
            default -> resourceType;
        };
    }

    /**
     * 将实体转换为VO
     */
    private CategoryVO convertToVO(ResourceCategoryDO entity) {
        CategoryVO vo = new CategoryVO();
        vo.setId(entity.getId());
        vo.setCategoryName(entity.getCategoryName());
        vo.setType(convertTypeToFrontend(entity.getResourceType()));
        vo.setSortOrder(entity.getSortOrder());
        vo.setCreateTime(entity.getCreateTime());
        vo.setUpdateTime(entity.getUpdateTime());
        return vo;
    }
}