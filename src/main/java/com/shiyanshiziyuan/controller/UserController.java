package com.shiyanshiziyuan.controller;

import com.shiyanshiziyuan.annotation.RequireRole;
import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.common.Result;
import com.shiyanshiziyuan.common.exception.BusinessException;
import com.shiyanshiziyuan.common.util.JwtUtils;
import com.shiyanshiziyuan.common.util.UserContextUtil;
import com.shiyanshiziyuan.constant.SystemConstants;
import com.shiyanshiziyuan.dto.*;
import com.shiyanshiziyuan.interceptor.entity.RoleDO;
import com.shiyanshiziyuan.repository.RoleRepository;
import com.shiyanshiziyuan.service.UserService;
import io.jsonwebtoken.Claims;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 用户管理控制器
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "用户管理", description = "用户注册、登录、信息修改等接口")
public class UserController {

    private final UserService userService;
    private final JwtUtils jwtUtils;
    private final RoleRepository roleRepository;

    /**
     * 修改密码
     */
    @PostMapping("/password/change")
    public Result<Void> changePassword(@RequestBody PasswordChangeDTO dto) {
        userService.changePassword(dto);
        return Result.success();
    }

    @GetMapping("/test/roles")
    @Operation(summary = "测试接口-获取用户角色")
    public Result<List<Map<String, Object>>> testGetRoles() {
        Long userId = jwtUtils.getCurrentUserId();
        List<RoleDO> roles = roleRepository.findRolesByUserId(userId);
        List<Map<String, Object>> result = roles.stream().map(role -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", role.getId());
            map.put("roleName", role.getRoleName());
            map.put("roleKey", role.getRoleKey());
            return map;
        }).collect(Collectors.toList());
        return Result.success(result);
    }

    /**
     * 实名认证
     */
    @PostMapping("/real-name-auth")
    public Result<Void> realNameAuth(@RequestBody RealNameAuthDTO dto) {
        userService.realNameAuth(dto);
        return Result.success();
    }

    /**
     * 获取当前登录用户信息
     * 
     * @return 用户信息
     */
    @GetMapping("/info")
    @Operation(summary = "获取当前用户信息", description = "获取当前登录用户的详细信息")
    public Result<UserVO> getCurrentUserInfo() {
        Long userId = UserContextUtil.getCurrentUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }
        UserVO user = userService.getUserById(userId);
        return Result.success(user);
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/info")
    public Result<Void> updateUserInfo(@RequestBody UserUpdateDTO dto) {
        userService.updateUserInfo(dto);
        return Result.success();
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<String> login(@RequestBody UserLoginDTO dto) {
        return Result.success(userService.login(dto));
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<Void> register(@RequestBody UserRegisterDTO dto) {
        userService.register(dto);
        return Result.success();
    }

    /**
     * 重置密码
     */
    @PostMapping("/password/reset")
    public Result<Void> resetPassword(@RequestBody PasswordResetDTO dto) {
        userService.resetPassword(dto);
        return Result.success();
    }

    /**
     * 根据ID查询用户信息
     * 
     * @param id 用户ID
     * @return 用户信息
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询用户", description = "根据用户ID查询用户详细信息")
    @RequireRole(SystemConstants.ROLE_ADMIN)
    public Result<UserVO> getUserById(@PathVariable Long id) {
        UserVO user = userService.getUserById(id);
        return Result.success(user);
    }

    /**
     * 分页查询用户列表
     * 
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    @GetMapping("/list")
    @Operation(summary = "分页查询用户列表", description = "根据条件分页查询用户列表")
    @RequireRole(SystemConstants.ROLE_ADMIN)
    public Result<PageResult<UserVO>> listUsers(UserQueryDTO queryDTO) {
        PageResult<UserVO> result = userService.listUsers(queryDTO);
        return Result.success(result);
    }

    /**
     * 管理员更新用户信息
     * 
     * @param id 用户ID
     * @param updateDTO 更新信息
     * @return 操作结果
     */
    @PutMapping("/{id}")
    @Operation(summary = "管理员更新用户信息", description = "管理员更新指定用户的信息")
    @RequireRole(SystemConstants.ROLE_ADMIN)
    public Result<Boolean> updateUser(@PathVariable Long id, @Valid @RequestBody UserUpdateDTO updateDTO) {
        updateDTO.setId(id);
        boolean success = userService.updateUser(updateDTO);
        return Result.success("更新成功", success);
    }

    /**
     * 删除用户
     * 
     * @param id 用户ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除用户", description = "逻辑删除指定用户")
    @RequireRole(SystemConstants.ROLE_ADMIN)
    public Result<Boolean> deleteUser(@PathVariable Long id) {
        boolean success = userService.deleteUser(id);
        return Result.success("删除成功", success);
    }

    /**
     * 批量删除用户
     * 
     * @param ids 用户ID数组
     * @return 操作结果
     */
    @DeleteMapping("/batch")
    @Operation(summary = "批量删除用户", description = "批量逻辑删除用户")
    @RequireRole(SystemConstants.ROLE_ADMIN)
    public Result<Boolean> batchDeleteUsers(@RequestBody Long[] ids) {
        boolean success = userService.batchDeleteUsers(ids);
        return Result.success("批量删除成功", success);
    }

    /**
     * 更新用户状态
     * 
     * @param id 用户ID
     * @param status 状态
     * @return 操作结果
     */
    @PutMapping("/{id}/status")
    @Operation(summary = "更新用户状态", description = "启用或停用用户账号")
    @RequireRole(SystemConstants.ROLE_ADMIN)
    public Result<Boolean> updateStatus(@PathVariable Long id, @Parameter(description = "状态：0正常 1停用") @RequestParam String status) {
        boolean success = userService.updateStatus(id, status);
        return Result.success("状态更新成功", success);
    }

    /**
     * 分配角色
     * 
     * @param id 用户ID
     * @param roleIds 角色ID数组
     * @return 操作结果
     */
    @PostMapping("/{id}/roles")
    @Operation(summary = "分配角色", description = "为用户分配角色")
    @RequireRole(SystemConstants.ROLE_ADMIN)
    public Result<Boolean> assignRoles(@PathVariable Long id, @RequestBody Long[] roleIds) {
        boolean success = userService.assignRoles(id, roleIds);
        return Result.success("角色分配成功", success);
    }

}