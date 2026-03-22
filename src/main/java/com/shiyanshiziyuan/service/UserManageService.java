package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.dto.BatchImportResultDTO;
import com.shiyanshiziyuan.common.Result;
import com.shiyanshiziyuan.dto.UserManageDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 用户管理服务接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
public interface UserManageService {
    
    /**
     * 分页查询用户列表
     */
    Page<UserManageDTO> getUserList(String username, String realName, Long deptId, Long roleId, Integer status, Pageable pageable);
    
    /**
     * 根据ID获取用户详情
     */
    UserManageDTO getUserById(Long id);
    
    /**
     * 创建用户
     */
    Result<UserManageDTO> createUser(UserManageDTO userDTO);
    
    /**
     * 更新用户信息
     */
    Result<UserManageDTO> updateUser(Long id, UserManageDTO userDTO);
    
    /**
     * 删除用户
     */
    Result<Void> deleteUser(Long id);
    
    /**
     * 批量删除用户
     */
    Result<Void> batchDeleteUsers(List<Long> ids);
    
    /**
     * 启用/禁用用户
     */
    Result<Void> updateUserStatus(Long id, Integer status);
    
    /**
     * 重置用户密码
     */
    Result<Void> resetPassword(Long id, String newPassword);
    
    /**
     * 分配角色
     */
    Result<Void> assignRole(Long userId, Long roleId);
    
    /**
     * 批量分配角色
     */
    Result<Void> batchAssignRole(List<Long> userIds, Long roleId);
    
    /**
     * 批量导入用户
     */
    BatchImportResultDTO importUsers(MultipartFile file);
    
    /**
     * 下载导入模板
     */
    org.springframework.http.ResponseEntity<byte[]> downloadImportTemplate();
    
    /**
     * 实名认证审核
     */
    Result<Void> verifyUser(Long userId, Boolean approved, String reason);
    
    /**
     * 获取待实名认证用户列表
     */
    Page<UserManageDTO> getPendingVerificationUsers(Pageable pageable);
    
    /**
     * 获取用户权限列表
     */
    List<String> getUserPermissions(Long userId);
}