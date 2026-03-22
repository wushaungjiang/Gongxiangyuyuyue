package com.shiyanshiziyuan.controller;

import com.shiyanshiziyuan.common.Result;
import com.shiyanshiziyuan.dto.CategoryDTO;
import com.shiyanshiziyuan.dto.CategoryVO;
import com.shiyanshiziyuan.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 资源分类控制器
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Tag(name = "资源分类管理", description = "资源分类相关接口")
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    /**
     * 获取分类列表
     * 
     * @param type 资源类型（LAB-场地, EQUIPMENT-设备, CONSUMABLE-耗材）
     * @return 分类列表
     */
    @Operation(summary = "获取分类列表")
    @GetMapping
    public Result<List<CategoryVO>> getCategoryList(
            @RequestParam(required = false) String type) {
        return Result.success(categoryService.getCategoryList(type));
    }

    /**
     * 创建分类
     * 
     * @param dto 分类数据
     * @return 创建结果
     */
    @Operation(summary = "创建分类")
    @PostMapping
    public Result<CategoryVO> createCategory(@Valid @RequestBody CategoryDTO dto) {
        return Result.success(categoryService.createCategory(dto));
    }

    /**
     * 更新分类
     * 
     * @param id 分类ID
     * @param dto 分类数据
     * @return 更新结果
     */
    @Operation(summary = "更新分类")
    @PutMapping("/{id}")
    public Result<CategoryVO> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryDTO dto) {
        return Result.success(categoryService.updateCategory(id, dto));
    }

    /**
     * 删除分类
     * 
     * @param id 分类ID
     * @return 删除结果
     */
    @Operation(summary = "删除分类")
    @DeleteMapping("/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return Result.success(null);
    }
}