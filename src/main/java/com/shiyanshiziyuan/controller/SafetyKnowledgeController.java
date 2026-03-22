package com.shiyanshiziyuan.controller;

import com.shiyanshiziyuan.common.Result;
import com.shiyanshiziyuan.dto.SafetyKnowledgeDTO;
import com.shiyanshiziyuan.interceptor.entity.SafetyKnowledgeDO;
import com.shiyanshiziyuan.service.SafetyKnowledgeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 安全须知Controller
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@RestController
@RequestMapping("/api/safety-knowledge")
public class SafetyKnowledgeController {

    @Autowired
    private SafetyKnowledgeService safetyKnowledgeService;

    /**
     * 创建安全须知
     */
    @PostMapping("/create")
    public Result<SafetyKnowledgeDO> createKnowledge(@RequestBody SafetyKnowledgeDTO dto) {
        return Result.success(safetyKnowledgeService.createKnowledge(dto));
    }

    /**
     * 更新安全须知
     */
    @PutMapping("/update/{id}")
    public Result<SafetyKnowledgeDO> updateKnowledge(@PathVariable Long id, @RequestBody SafetyKnowledgeDTO dto) {
        return Result.success(safetyKnowledgeService.updateKnowledge(id, dto));
    }

    /**
     * 删除安全须知
     */
    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteKnowledge(@PathVariable Long id) {
        safetyKnowledgeService.deleteKnowledge(id);
        return Result.success();
    }

    /**
     * 获取安全须知详情
     */
    @GetMapping("/detail/{id}")
    public Result<SafetyKnowledgeDO> getKnowledgeById(@PathVariable Long id) {
        return Result.success(safetyKnowledgeService.getKnowledgeById(id));
    }

    /**
     * 根据资源类型获取安全须知
     */
    @GetMapping("/by-resource-type/{resourceType}")
    public Result<List<SafetyKnowledgeDO>> getKnowledgeByResourceType(@PathVariable String resourceType) {
        return Result.success(safetyKnowledgeService.getKnowledgeByResourceType(resourceType));
    }

    /**
     * 获取必读安全须知
     */
    @GetMapping("/required")
    public Result<List<SafetyKnowledgeDO>> getRequiredKnowledges() {
        return Result.success(safetyKnowledgeService.getRequiredKnowledges());
    }

    /**
     * 获取所有安全须知
     */
    @GetMapping("/all")
    public Result<List<SafetyKnowledgeDO>> getAllKnowledges() {
        return Result.success(safetyKnowledgeService.getAllKnowledges());
    }

    /**
     * 切换状态
     */
    @PutMapping("/toggle-status/{id}")
    public Result<Void> toggleKnowledgeStatus(@PathVariable Long id, @RequestParam String status) {
        safetyKnowledgeService.toggleKnowledgeStatus(id, status);
        return Result.success();
    }

    /**
     * 更新排序
     */
    @PutMapping("/update-sort/{id}")
    public Result<Void> updateSortOrder(@PathVariable Long id, @RequestParam Integer sortOrder) {
        safetyKnowledgeService.updateSortOrder(id, sortOrder);
        return Result.success();
    }

    /**
     * 检查用户是否已确认所有必要的安全须知
     */
    @GetMapping("/check-confirmed")
    public Result<Boolean> checkUserConfirmedAll(
            @RequestParam Long userId,
            @RequestParam String resourceType,
            @RequestParam Long resourceId) {
        return Result.success(safetyKnowledgeService.checkUserConfirmedAll(userId, resourceType, resourceId));
    }
}