package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.dto.*;
import com.shiyanshiziyuan.common.PageResult;

/**
 * 用户服务接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
public interface UserService {

    /**
     * 用户注册
     * 
     * @param registerDTO 注册信息
     * @return 用户ID
     */
    Long register(UserRegisterDTO registerDTO);

    /**
     * 用户登录
     * 
     * @param loginDTO 登录信息
     * @return JWT令牌
     */
    String login(UserLoginDTO loginDTO);

    /**
     * 根据ID查询用户信息
     * 
     * @param userId 用户ID
     * @return 用户信息
     */
    UserVO getUserById(Long userId);

    /**
     * 根据用户名查询用户信息
     * 
     * @param userName 用户名
     * @return 用户信息
     */
    UserVO getUserByUserName(String userName);

    /**
     * 分页查询用户列表
     * 
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    PageResult<UserVO> listUsers(UserQueryDTO queryDTO);

    /**
     * 更新用户信息
     * 
     * @param updateDTO 更新信息
     * @return 是否成功
     */
    boolean updateUser(UserUpdateDTO updateDTO);

    /**
     * 重置密码
     * 
     * @param resetDTO 密码重置信息
     * @return 是否成功
     */
    boolean resetPassword(PasswordResetDTO resetDTO);

    /**
     * 删除用户（逻辑删除）
     * 
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean deleteUser(Long userId);

    /**
     * 批量删除用户
     * 
     * @param userIds 用户ID列表
     * @return 是否成功
     */
    boolean batchDeleteUsers(Long[] userIds);

    /**
     * 更新用户状态
     * 
     * @param userId 用户ID
     * @param status 状态
     * @return 是否成功
     */
    boolean updateStatus(Long userId, String status);

    /**
     * 分配角色
     * 
     * @param userId 用户ID
     * @param roleIds 角色ID列表
     * @return 是否成功
     */
    boolean assignRoles(Long userId, Long[] roleIds);

    /**
     * 修改密码
     * 
     * @param dto 密码修改信息
     */
    void changePassword(PasswordChangeDTO dto);

    /**
     * 实名认证
     * 
     * @param dto 实名认证信息
     */
    void realNameAuth(RealNameAuthDTO dto);

    /**
     * 获取当前用户信息
     * 
     * @return 用户信息
     */
    UserVO getCurrentUserInfo();

    /**
     * 更新当前用户信息
     * 
     * @param dto 更新信息
     */
    void updateUserInfo(UserUpdateDTO dto);

    /**
     * 申请密码重置
     * 发送重置链接到用户邮箱
     * 
     * @param dto 密码找回信息
     * @return 是否成功
     */
    boolean requestPasswordRecovery(PasswordRecoveryDTO dto);

    /**
     * 通过令牌重置密码
     * 
     * @param dto 重置密码信息
     * @return 是否成功
     */
    boolean resetPasswordByToken(PasswordResetByTokenDTO dto);

    /**
     * 验证重置令牌是否有效
     * 
     * @param token 重置令牌
     * @return 是否有效
     */
    boolean validateResetToken(String token);

}