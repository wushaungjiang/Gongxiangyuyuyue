package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.common.constant.SystemConstants;
import com.shiyanshiziyuan.common.exception.BusinessException;
import com.shiyanshiziyuan.common.util.JwtUtils;
import com.shiyanshiziyuan.dto.*;
import com.shiyanshiziyuan.entity.PasswordResetTokenDO;
import com.shiyanshiziyuan.interceptor.entity.RoleDO;
import com.shiyanshiziyuan.interceptor.entity.UserDO;
import com.shiyanshiziyuan.interceptor.entity.UserRoleDO;
import com.shiyanshiziyuan.repository.PasswordResetTokenRepository;
import com.shiyanshiziyuan.repository.RoleRepository;
import com.shiyanshiziyuan.repository.UserRepository;
import com.shiyanshiziyuan.repository.UserRoleRepository;
import com.shiyanshiziyuan.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import jakarta.persistence.criteria.Predicate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 用户服务实现类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final PasswordResetTokenRepository passwordResetTokenRepository;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long register(UserRegisterDTO registerDTO) {
        log.info("用户注册开始，账号：{}", registerDTO.getUserName());

        // 校验密码和确认密码是否一致
        if (!registerDTO.getPassword().equals(registerDTO.getConfirmPassword())) {
            throw new BusinessException("两次输入的密码不一致");
        }

        // 校验账号是否已存在
        if (userRepository.existsByUserName(registerDTO.getUserName())) {
            throw new BusinessException("账号已存在");
        }

        // 如果角色ID为空，默认分配普通用户角色（假设角色ID为2是普通用户）
        Long roleId = registerDTO.getRoleId();
        if (roleId == null) {
            roleId = 2L; // 默认普通用户角色
        }

        // 校验角色是否存在
        RoleDO role = roleRepository.findById(roleId)
                .orElseThrow(() -> new BusinessException("角色不存在"));
        // 创建用户实体
        UserDO user = new UserDO();
        user.setUserName(registerDTO.getUserName());
        user.setRealName(registerDTO.getRealName());
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setGender(StringUtils.hasText(registerDTO.getGender()) ? registerDTO.getGender() : "2");
        user.setPhone(registerDTO.getPhone());
        user.setEmail(registerDTO.getEmail());
        user.setDeptId(registerDTO.getDeptId());
        user.setStatus(SystemConstants.STATUS_NORMAL);
        user.setDelFlag(SystemConstants.DEL_FLAG_NORMAL);

        // 保存用户
        UserDO savedUser = userRepository.save(user);

        // 分配角色
        UserRoleDO userRole = new UserRoleDO();
        userRole.setUserId(savedUser.getId());
        userRole.setRoleId(role.getId());
        userRoleRepository.save(userRole);

        log.info("用户注册成功，用户ID：{}", savedUser.getId());
        return savedUser.getId();
    }

    @Override
    public String login(UserLoginDTO loginDTO) {
        log.info("用户登录开始，账号：{}", loginDTO.getUserName());

        // 查询用户
        UserDO user = userRepository.findByUserName(loginDTO.getUserName())
                .orElseThrow(() -> new BusinessException("账号或密码错误"));

        // 检查用户状态
        if (SystemConstants.STATUS_DISABLE.equals(user.getStatus())) {
            log.warn("用户账号已被停用: {}", loginDTO.getUserName());
            throw new BusinessException("账号已被停用，请联系管理员");
        }

        // 校验密码
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException("账号或密码错误");
        }

        // 查询用户角色
        List<RoleDO> roles = roleRepository.findRolesByUserId(user.getId());

        // 生成JWT令牌（支持多角色）
        List<String> roleKeys = roles.stream()
                .map(RoleDO::getRoleKey)
                .collect(Collectors.toList());
        String token = jwtUtils.generateToken(user.getId(), user.getUserName(), roleKeys);

        log.info("用户登录成功，用户ID：{}", user.getId());
        return token;
    }

    @Override
    public UserVO getUserById(Long userId) {
        log.info("获取用户信息，用户ID: {}", userId);
        UserDO user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.warn("用户不存在，用户ID: {}", userId);
                    return new BusinessException("用户不存在");
                });

        // 查询用户角色
        List<RoleDO> roles = roleRepository.findRolesByUserId(userId);
        log.info("用户角色列表: {}", roles);
        log.info("角色数量: {}", roles != null ? roles.size() : 0);
        if (roles != null) {
            roles.forEach(role -> log.info("角色: id={}, name={}, key={}", role.getId(), role.getRoleName(), role.getRoleKey()));
        }

        return convertToVO(user, roles);
    }

    @Override
    public UserVO getUserByUserName(String userName) {
        UserDO user = userRepository.findByUserName(userName)
                .orElseThrow(() -> new BusinessException("用户不存在"));

        // 查询用户角色
        List<RoleDO> roles = roleRepository.findRolesByUserId(user.getId());

        return convertToVO(user, roles);
    }

    @Override
    public PageResult<UserVO> listUsers(UserQueryDTO queryDTO) {
        // 构建查询条件
        Specification<UserDO> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            // 未删除
            predicates.add(cb.equal(root.get("delFlag"), SystemConstants.DEL_FLAG_NORMAL));
            
            // 用户名模糊查询
            if (StringUtils.hasText(queryDTO.getUserName())) {
                predicates.add(cb.like(root.get("userName"), "%" + queryDTO.getUserName() + "%"));
            }
            
            // 真实姓名模糊查询
            if (StringUtils.hasText(queryDTO.getRealName())) {
                predicates.add(cb.like(root.get("realName"), "%" + queryDTO.getRealName() + "%"));
            }
            
            // 院系ID精确查询
            if (queryDTO.getDeptId() != null) {
                predicates.add(cb.equal(root.get("deptId"), queryDTO.getDeptId()));
            }
            
            // 状态精确查询
            if (StringUtils.hasText(queryDTO.getStatus())) {
                predicates.add(cb.equal(root.get("status"), queryDTO.getStatus()));
            }
            
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        // 分页查询
        Pageable pageable = PageRequest.of(queryDTO.getPageNum() - 1, queryDTO.getPageSize(), 
                Sort.by(Sort.Direction.DESC, "createTime"));
        Page<UserDO> page = userRepository.findAll(spec, pageable);

        // 转换为VO
        List<UserVO> voList = page.getContent().stream()
                .map(user -> {
                    List<RoleDO> roles = roleRepository.findRolesByUserId(user.getId());
                    return convertToVO(user, roles);
                })
                .collect(Collectors.toList());

        return new PageResult<>(voList, page.getTotalElements(), queryDTO.getPageNum(), queryDTO.getPageSize());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateUser(UserUpdateDTO updateDTO) {
        log.info("更新用户信息，用户ID：{}", updateDTO.getId());

        UserDO user = userRepository.findById(updateDTO.getId())
                .orElseThrow(() -> new BusinessException("用户不存在"));

        // 更新字段
        if (StringUtils.hasText(updateDTO.getRealName())) {
            user.setRealName(updateDTO.getRealName());
        }
        if (StringUtils.hasText(updateDTO.getGender())) {
            user.setGender(updateDTO.getGender());
        }
        if (StringUtils.hasText(updateDTO.getPhone())) {
            user.setPhone(updateDTO.getPhone());
        }
        if (StringUtils.hasText(updateDTO.getEmail())) {
            user.setEmail(updateDTO.getEmail());
        }
        if (updateDTO.getDeptId() != null) {
            user.setDeptId(updateDTO.getDeptId());
        }
        if (StringUtils.hasText(updateDTO.getAvatar())) {
            user.setAvatar(updateDTO.getAvatar());
        }
        if (StringUtils.hasText(updateDTO.getRemark())) {
            user.setRemark(updateDTO.getRemark());
        }

        userRepository.save(user);
        log.info("用户信息更新成功");
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean resetPassword(PasswordResetDTO resetDTO) {
        log.info("重置密码，用户ID：{}", resetDTO.getUserId());

        UserDO user = userRepository.findById(resetDTO.getUserId())
                .orElseThrow(() -> new BusinessException("用户不存在"));

        // 校验原密码
        if (!passwordEncoder.matches(resetDTO.getOldPassword(), user.getPassword())) {
            throw new BusinessException("原密码错误");
        }

        // 校验新密码和确认密码是否一致
        if (!resetDTO.getNewPassword().equals(resetDTO.getConfirmPassword())) {
            throw new BusinessException("两次输入的密码不一致");
        }

        // 更新密码
        user.setPassword(passwordEncoder.encode(resetDTO.getNewPassword()));
        userRepository.save(user);

        log.info("密码重置成功");
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteUser(Long userId) {
        log.info("删除用户，用户ID：{}", userId);

        UserDO user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));

        user.setDelFlag(SystemConstants.DEL_FLAG_DELETED);
        userRepository.save(user);

        // 删除用户角色关联
        userRoleRepository.deleteByUserId(userId);

        log.info("用户删除成功");
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchDeleteUsers(Long[] userIds) {
        log.info("批量删除用户，用户ID列表：{}", userIds);

        for (Long userId : userIds) {
            deleteUser(userId);
        }

        log.info("批量删除用户成功");
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateStatus(Long userId, String status) {
        log.info("更新用户状态，用户ID：{}，状态：{}", userId, status);

        UserDO user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));

        user.setStatus(status);
        userRepository.save(user);

        log.info("用户状态更新成功");
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean assignRoles(Long userId, Long[] roleIds) {
        log.info("分配角色，用户ID：{}，角色ID列表：{}", userId, roleIds);

        // 校验用户是否存在
        if (!userRepository.existsById(userId)) {
            throw new BusinessException("用户不存在");
        }

        // 删除原有角色
        userRoleRepository.deleteByUserId(userId);

        // 分配新角色
        for (Long roleId : roleIds) {
            if (!roleRepository.existsById(roleId)) {
                throw new BusinessException("角色ID：" + roleId + " 不存在");
            }
            UserRoleDO userRole = new UserRoleDO();
            userRole.setUserId(userId);
            userRole.setRoleId(roleId);
            userRoleRepository.save(userRole);
        }

        log.info("角色分配成功");
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(PasswordChangeDTO dto) {
        log.info("修改密码");

        // 获取当前用户
        Long userId = jwtUtils.getCurrentUserId();
        UserDO user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));

        // 校验原密码
        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BusinessException("原密码错误");
        }

        // 校验新密码和确认密码是否一致
        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            throw new BusinessException("两次输入的密码不一致");
        }

        // 更新密码
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userRepository.save(user);

        log.info("密码修改成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void realNameAuth(RealNameAuthDTO dto) {
        log.info("实名认证");

        // 获取当前用户
        Long userId = jwtUtils.getCurrentUserId();
        UserDO user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));

        // 更新实名信息
        user.setRealName(dto.getRealName());
        user.setIdCard(dto.getIdCard());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setAuthStatus("1"); // 已认证

        userRepository.save(user);

        log.info("实名认证成功");
    }

    @Override
    public UserVO getCurrentUserInfo() {
        Long userId = jwtUtils.getCurrentUserId();
        return getUserById(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserInfo(UserUpdateDTO dto) {
        Long userId = jwtUtils.getCurrentUserId();
        dto.setId(userId);
        updateUser(dto);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean requestPasswordRecovery(PasswordRecoveryDTO dto) {
        log.info("申请密码重置，用户名：{}", dto.getUserName());

        // 验证用户信息
        UserDO user = userRepository.findByUserName(dto.getUserName())
                .orElseThrow(() -> new BusinessException("用户不存在"));

        // 验证邮箱和手机号是否匹配
        if (!user.getEmail().equals(dto.getEmail())) {
            throw new BusinessException("邮箱不匹配");
        }
        if (!user.getPhone().equals(dto.getPhone())) {
            throw new BusinessException("手机号不匹配");
        }

        // 删除该用户之前未使用的令牌
        passwordResetTokenRepository.deleteByUserId(user.getId());

        // 生成重置令牌
        String token = UUID.randomUUID().toString().replace("-", "");
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expireTime = now.plusHours(24); // 24小时后过期

        PasswordResetTokenDO resetToken = PasswordResetTokenDO.builder()
                .userId(user.getId())
                .token(token)
                .createTime(now)
                .expireTime(expireTime)
                .used(false)
                .build();

        passwordResetTokenRepository.save(resetToken);

        // TODO: 发送邮件通知用户（这里可以集成邮件服务）
        // String resetLink = "http://localhost:8080/reset-password?token=" + token;
        // emailService.sendPasswordResetEmail(user.getEmail(), resetLink);

        log.info("密码重置令牌已生成，用户ID：{}，令牌：{}", user.getId(), token);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean resetPasswordByToken(PasswordResetByTokenDTO dto) {
        log.info("通过令牌重置密码");

        // 验证密码和确认密码是否一致
        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            throw new BusinessException("两次输入的密码不一致");
        }

        // 查询令牌
        PasswordResetTokenDO resetToken = passwordResetTokenRepository.findByToken(dto.getToken())
                .orElseThrow(() -> new BusinessException("重置令牌无效"));

        // 验证令牌是否已使用
        if (resetToken.getUsed()) {
            throw new BusinessException("重置令牌已使用");
        }

        // 验证令牌是否过期
        if (resetToken.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("重置令牌已过期");
        }

        // 更新用户密码
        UserDO user = userRepository.findById(resetToken.getUserId())
                .orElseThrow(() -> new BusinessException("用户不存在"));

        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userRepository.save(user);

        // 标记令牌为已使用
        resetToken.setUsed(true);
        passwordResetTokenRepository.save(resetToken);

        log.info("密码重置成功，用户ID：{}", user.getId());
        return true;
    }

    @Override
    public boolean validateResetToken(String token) {
        PasswordResetTokenDO resetToken = passwordResetTokenRepository.findByToken(token)
                .orElse(null);

        if (resetToken == null) {
            return false;
        }

        if (resetToken.getUsed()) {
            return false;
        }

        if (resetToken.getExpireTime().isBefore(LocalDateTime.now())) {
            return false;
        }

        return true;
    }

    /**
     * 将实体转换为VO
     * 
     * @param user 用户实体
     * @param roles 角色列表
     * @return 用户VO
     */
    private UserVO convertToVO(UserDO user, List<RoleDO> roles) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUserName(user.getUserName());
        vo.setRealName(user.getRealName());
        vo.setGender(user.getGender());
        vo.setPhone(user.getPhone());
        vo.setEmail(user.getEmail());
        vo.setDeptId(user.getDeptId());
        vo.setStatus(user.getStatus());
        vo.setAvatar(user.getAvatar());
        vo.setCreateTime(user.getCreateTime());
        vo.setUpdateTime(user.getUpdateTime());
        vo.setRemark(user.getRemark());
        vo.setIdCard(user.getIdCard());
        vo.setAuthStatus(user.getAuthStatus());
        vo.setAuthTime(user.getAuthTime());
        vo.setLastLoginTime(user.getLastLoginTime());

        // 转换角色列表
        List<UserVO.RoleVO> roleVOList = roles.stream()
                .map(role -> new UserVO.RoleVO(role.getId(), role.getRoleName(), role.getRoleKey()))
                .collect(Collectors.toList());
        vo.setRoles(roleVOList);

        return vo;
    }

}