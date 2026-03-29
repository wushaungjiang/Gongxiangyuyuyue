package com.shiyanshiziyuan.controller;

import com.shiyanshiziyuan.annotation.RequireRole;
import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.common.Result;
import com.shiyanshiziyuan.common.util.UserContextUtil;
import com.shiyanshiziyuan.constant.SystemConstants;
import com.shiyanshiziyuan.dto.*;
import com.shiyanshiziyuan.service.ViolationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 违规记录控制器
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@RestController
@RequestMapping("/api/violations")
@Tag(name = "违规管理", description = "违规记录相关接口")
@CrossOrigin(origins = "*")
public class ViolationController {
    
    @Autowired
    private ViolationService violationService;
    
    /**
     * 分页查询违规记录（管理员/教师）
     */
    @GetMapping("/page")
    @RequireRole({SystemConstants.ROLE_ADMIN, SystemConstants.ROLE_TEACHER})
    public Result<PageResult<ViolationRecordDTO>> queryPage(
            ViolationRecordDTO queryDTO,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(violationService.queryPage(queryDTO, pageNum, pageSize));
    }
    
    /**
     * 查询我的违规记录
     */
    @GetMapping("/my")
    public Result<PageResult<ViolationRecordDTO>> queryMyViolations(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        // 从当前登录用户获取userId
        Long userId = UserContextUtil.getCurrentUserId();
        if (userId == null) {
            return Result.error("用户未登录");
        }
        return Result.success(violationService.queryByUserId(userId, pageNum, pageSize));
    }
    
    /**
     * 创建违规记录（教师/管理员）
     */
    @PostMapping
    @RequireRole({SystemConstants.ROLE_ADMIN, SystemConstants.ROLE_TEACHER})
    public Result<Void> createViolation(@RequestBody ViolationCreateDTO dto) {
        violationService.createViolation(dto);
        return Result.success();
    }
    
    /**
     * 处理违规记录（管理员）
     */
    @PutMapping("/{id}/handle")
    @RequireRole(SystemConstants.ROLE_ADMIN)
    public Result<Void> handleViolation(@PathVariable Long id, @RequestParam String handleResult, @RequestParam(required = false) String handleComment) {
        violationService.handleViolation(id, handleResult, handleComment);
        return Result.success();
    }
    
    /**
     * 删除违规记录（管理员）
     */
    @DeleteMapping("/{id}")
    @RequireRole(SystemConstants.ROLE_ADMIN)
    public Result<Void> deleteViolation(@PathVariable Long id) {
        violationService.deleteViolation(id);
        return Result.success();
    }
    
    /**
     * 获取违规记录详情
     */
    @GetMapping("/{id}")
    public Result<ViolationRecordDTO> getDetail(@PathVariable Long id) {
        return Result.success(violationService.getDetail(id));
    }
}