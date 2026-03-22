package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.dto.CategoryDTO;
import com.shiyanshiziyuan.dto.CategoryVO;

import java.util.List;

/**
 * 资源分类服务接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
public interface CategoryService {

    /**
     * 获取分类列表
     * 
     * @param type 资源类型（LAB-场地, EQUIPMENT-设备, CONSUMABLE-耗材）
     * @return 分类列表
     */
    List<CategoryVO> getCategoryList(String type);

    /**
     * 创建分类
     * 
     * @param dto 分类数据
     * @return 创建的分类
     */
    CategoryVO createCategory(CategoryDTO dto);

    /**
     * 更新分类
     * 
     * @param id 分类ID
     * @param dto 分类数据
     * @return 更新后的分类
     */
    CategoryVO updateCategory(Long id, CategoryDTO dto);

    /**
     * 删除分类
     * 
     * @param id 分类ID
     */
    void deleteCategory(Long id);
}