package com.shiyanshiziyuan.controller;

import com.shiyanshiziyuan.dto.BatchImportResultDTO;
import com.shiyanshiziyuan.common.Result;
import com.shiyanshiziyuan.dto.UserManageDTO;
import com.shiyanshiziyuan.service.UserManageService;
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
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 用户管理Controller
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class UserManageController {
    
    private final UserManageService userManageService;
    private final JwtUtils jwtUtils;
    
    /**
     * 分页查询用户列表
     */
    @GetMapping
    public Result<Page<UserManageDTO>> getUserList(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String realName,
            @RequestParam(required = false) Long deptId,
            @RequestParam(required = false) Long roleId,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createTime") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<UserManageDTO> users = userManageService.getUserList(username, realName, deptId, roleId, status, pageable);
        return Result.success(users);
    }
    
    /**
     * 获取用户详情
     */
    @GetMapping("/{id}")
    public Result<UserManageDTO> getUserById(@PathVariable Long id) {
        UserManageDTO user = userManageService.getUserById(id);
        return user != null ? Result.success(user) : Result.error("用户不存在");
    }
    
    /**
     * 创建用户
     */
    @PostMapping
    public Result<UserManageDTO> createUser(@RequestBody UserManageDTO userDTO, HttpServletRequest request) {
        Long operatorId = getCurrentUserId(request);
        Result<UserManageDTO> result = userManageService.createUser(userDTO);
        
        if (result.isSuccess()) {
            log.info("用户 {} 创建了新用户: {}", operatorId, userDTO.getUsername());
        }
        
        return result;
    }
    
    /**
     * 更新用户信息
     */
    @PutMapping("/{id}")
    public Result<UserManageDTO> updateUser(@PathVariable Long id, @RequestBody UserManageDTO userDTO, HttpServletRequest request) {
        Long operatorId = getCurrentUserId(request);
        Result<UserManageDTO> result = userManageService.updateUser(id, userDTO);
        
        if (result.isSuccess()) {
            log.info("用户 {} 更新了用户信息: {}", operatorId, id);
        }
        
        return result;
    }
    
    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteUser(@PathVariable Long id, HttpServletRequest request) {
        Long operatorId = getCurrentUserId(request);
        Result<Void> result = userManageService.deleteUser(id);
        
        if (result.isSuccess()) {
            log.info("用户 {} 删除了用户: {}", operatorId, id);
        }
        
        return result;
    }
    
    /**
     * 批量删除用户
     */
    @DeleteMapping("/batch")
    public Result<Void> batchDeleteUsers(@RequestBody List<Long> ids, HttpServletRequest request) {
        Long operatorId = getCurrentUserId(request);
        Result<Void> result = userManageService.batchDeleteUsers(ids);
        
        if (result.isSuccess()) {
            log.info("用户 {} 批量删除了 {} 个用户", operatorId, ids.size());
        }
        
        return result;
    }
    
    /**
     * 启用/禁用用户
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateUserStatus(@PathVariable Long id, @RequestBody Map<String, Integer> params, HttpServletRequest request) {
        Long operatorId = getCurrentUserId(request);
        Integer status = params.get("status");
        Result<Void> result = userManageService.updateUserStatus(id, status);
        
        if (result.isSuccess()) {
            log.info("用户 {} 更新了用户 {} 的状态为: {}", operatorId, id, status);
        }
        
        return result;
    }
    
    /**
     * 重置用户密码
     */
    @PutMapping("/{id}/password/reset")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestBody(required = false) Map<String, String> params, HttpServletRequest request) {
        Long operatorId = getCurrentUserId(request);
        String newPassword = params != null ? params.get("newPassword") : "123456";
        Result<Void> result = userManageService.resetPassword(id, newPassword);
        
        if (result.isSuccess()) {
            log.info("用户 {} 重置了用户 {} 的密码", operatorId, id);
        }
        
        return result;
    }
    
    /**
     * 分配角色
     */
    @PutMapping("/{id}/role")
    public Result<Void> assignRole(@PathVariable Long id, @RequestBody Map<String, Long> params, HttpServletRequest request) {
        Long operatorId = getCurrentUserId(request);
        Long roleId = params.get("roleId");
        Result<Void> result = userManageService.assignRole(id, roleId);
        
        if (result.isSuccess()) {
            log.info("用户 {} 为用户 {} 分配了角色: {}", operatorId, id, roleId);
        }
        
        return result;
    }
    
    /**
     * 批量分配角色
     */
    @PutMapping("/batch/role")
    public Result<Void> batchAssignRole(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        Long operatorId = getCurrentUserId(request);
        @SuppressWarnings("unchecked")
        List<Long> userIds = (List<Long>) params.get("userIds");
        Long roleId = Long.valueOf(params.get("roleId").toString());
        
        Result<Void> result = userManageService.batchAssignRole(userIds, roleId);
        
        if (result.isSuccess()) {
            log.info("用户 {} 批量为 {} 个用户分配了角色: {}", operatorId, userIds.size(), roleId);
        }
        
        return result;
    }
    
    /**
     * 批量导入用户
     */
    @PostMapping("/import")
    public Result<BatchImportResultDTO> importUsers(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        Long operatorId = getCurrentUserId(request);
        BatchImportResultDTO result = userManageService.importUsers(file);
        
        log.info("用户 {} 批量导入用户: 总数 {}, 成功 {}, 失败 {}", 
                operatorId, result.getTotal(), result.getSuccess(), result.getFailed());
        
        return Result.success(result);
    }
    
    /**
     * 实名认证审核
     */
    @PutMapping("/{id}/verify")
    public Result<Void> verifyUser(@PathVariable Long id, @RequestBody Map<String, Object> params, HttpServletRequest request) {
        Long operatorId = getCurrentUserId(request);
        Boolean approved = (Boolean) params.get("approved");
        String reason = (String) params.get("reason");
        
        Result<Void> result = userManageService.verifyUser(id, approved, reason);
        
        if (result.isSuccess()) {
            log.info("用户 {} 审核了用户 {} 的实名认证: {}", operatorId, id, approved ? "通过" : "驳回");
        }
        
        return result;
    }
    
    /**
     * 获取待实名认证用户列表
     */
    @GetMapping("/pending-verification")
    public Result<Page<UserManageDTO>> getPendingVerificationUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createTime").descending());
        Page<UserManageDTO> users = userManageService.getPendingVerificationUsers(pageable);
        return Result.success(users);
    }
    
    /**
     * 获取用户权限列表
     */
    @GetMapping("/{id}/permissions")
    public Result<List<String>> getUserPermissions(@PathVariable Long id) {
        List<String> permissions = userManageService.getUserPermissions(id);
        return Result.success(permissions);
    }
    
    private Long getCurrentUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            Claims claims = jwtUtils.parseToken(token);
            return claims.get("userId", Long.class);
        }
        return null;
    }
}