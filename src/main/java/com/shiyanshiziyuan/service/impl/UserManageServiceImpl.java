package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.dto.BatchImportResultDTO;
import com.shiyanshiziyuan.common.Result;
import com.shiyanshiziyuan.dto.UserManageDTO;
import com.shiyanshiziyuan.interceptor.entity.DepartmentDO;
import com.shiyanshiziyuan.interceptor.entity.UserRoleDO;
import com.shiyanshiziyuan.interceptor.entity.RoleDO;
import com.shiyanshiziyuan.interceptor.entity.UserDO;
import com.shiyanshiziyuan.repository.*;
import com.shiyanshiziyuan.service.UserManageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户管理服务实现
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserManageServiceImpl implements UserManageService {
    
    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final RoleRepository roleRepository;
    private final DepartmentRepository departmentRepository;
    private final ViolationRecordRepository violationRecordRepository;
    private final OperationLogRepository operationLogRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Override
    public Page<UserManageDTO> getUserList(String username, String realName, Long deptId, Long roleId, Integer status, Pageable pageable) {
        // 构建查询条件
        List<UserDO> allUsers = userRepository.findAll();
        
        // 过滤
        // 前端: 1正常 0禁用 -> 数据库: 0正常 1停用
        String dbStatus = status == null ? null : (status == 1 ? "0" : "1");
        List<UserDO> filteredUsers = allUsers.stream()
                .filter(u -> username == null || (u.getUserName() != null && u.getUserName().contains(username)))
                .filter(u -> realName == null || (u.getRealName() != null && u.getRealName().contains(realName)))
                .filter(u -> deptId == null || deptId.equals(u.getDeptId()))
                .filter(u -> dbStatus == null || dbStatus.equals(u.getStatus()))
                .collect(Collectors.toList());
        
        // 按角色过滤
        if (roleId != null) {
            List<Long> userIds = userRoleRepository.findUserIdsByRoleId(roleId);
            filteredUsers = filteredUsers.stream()
                    .filter(u -> userIds.contains(u.getId()))
                    .collect(Collectors.toList());
        }
        
        // 转换为DTO
        List<UserManageDTO> dtoList = filteredUsers.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        // 分页
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), dtoList.size());
        
        // 边界检查：如果起始位置超出列表大小，返回空列表
        List<UserManageDTO> pageContent;
        if (start >= dtoList.size()) {
            pageContent = new ArrayList<>();
        } else {
            pageContent = dtoList.subList(start, end);
        }
        
        return new PageImpl<>(pageContent, pageable, dtoList.size());
    }
    
    @Override
    public UserManageDTO getUserById(Long id) {
        UserDO user = userRepository.findById(id).orElse(null);
        return user != null ? convertToDTO(user) : null;
    }
    
    @Override
    @Transactional
    public Result<UserManageDTO> createUser(UserManageDTO userDTO) {
        // 检查用户名是否已存在
        String username = userDTO.getUsername();
        if (username == null || username.isEmpty()) {
            username = userDTO.getUserNo(); // 支持前端字段别名：userNo作为userName
        }
        if (userRepository.findByUsername(username).isPresent()) {
            return Result.error("用户名已存在");
        }
        
        // 创建用户
        UserDO user = new UserDO();
        user.setUserName(username);
        // 使用前端传来的密码，如果没有则使用默认密码
        String password = (userDTO.getPassword() != null && !userDTO.getPassword().isEmpty()) 
            ? userDTO.getPassword() : "123456";
        user.setPassword(passwordEncoder.encode(password));
        user.setRealName(userDTO.getRealName());
        user.setEmail(userDTO.getEmail());
        user.setPhone(userDTO.getPhone());
        user.setDeptId(userDTO.getDeptId());
        // 前端: 1正常 0禁用 -> 数据库: 0正常 1停用
        user.setStatus(userDTO.getStatus() != null ? (userDTO.getStatus() == 1 ? "0" : "1") : "0"); // 默认正常状态
        user.setAuthStatus("0"); // 默认未认证
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        
        user = userRepository.save(user);
        
        // 分配角色
        if (userDTO.getRoleId() != null) {
            assignRoleInternal(user.getId(), userDTO.getRoleId());
        } else if (userDTO.getRoleKey() != null) {
            // 支持通过角色key分配角色
            RoleDO role = roleRepository.findByRoleKey(userDTO.getRoleKey()).orElse(null);
            if (role != null) {
                assignRoleInternal(user.getId(), role.getId());
            }
        }
        
        log.info("创建用户成功: {}", user.getUserName());
        return Result.success(convertToDTO(user));
    }
    
    @Override
    @Transactional
    public Result<UserManageDTO> updateUser(Long id, UserManageDTO userDTO) {
        UserDO user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        // 更新用户信息
        if (userDTO.getRealName() != null) {
            user.setRealName(userDTO.getRealName());
        }
        // studentNo字段不存在，已移除
        if (userDTO.getEmail() != null) {
            user.setEmail(userDTO.getEmail());
        }
        if (userDTO.getPhone() != null) {
            user.setPhone(userDTO.getPhone());
        }
        if (userDTO.getDeptId() != null) {
            user.setDeptId(userDTO.getDeptId());
        }
        if (userDTO.getStatus() != null) {
            // 前端: 1正常 0禁用 -> 数据库: 0正常 1停用
            user.setStatus(userDTO.getStatus() == 1 ? "0" : "1");
        }
        user.setUpdateTime(LocalDateTime.now());
        
        user = userRepository.save(user);
        
        // 更新角色
        if (userDTO.getRoleId() != null || userDTO.getRoleKey() != null) {
            // 删除旧角色
            userRoleRepository.deleteByUserId(id);
            // 分配新角色
            if (userDTO.getRoleId() != null) {
                assignRoleInternal(id, userDTO.getRoleId());
            } else if (userDTO.getRoleKey() != null) {
                RoleDO role = roleRepository.findByRoleKey(userDTO.getRoleKey()).orElse(null);
                if (role != null) {
                    assignRoleInternal(id, role.getId());
                }
            }
        }
        
        log.info("更新用户成功: {}", user.getUserName());
        return Result.success(convertToDTO(user));
    }
    
    @Override
    @Transactional
    public Result<Void> deleteUser(Long id) {
        UserDO user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        // 删除用户角色关联
        userRoleRepository.deleteByUserId(id);
        
        // 删除用户
        userRepository.deleteById(id);
        
        log.info("删除用户成功: {}", user.getUserName());
        return Result.success(null);
    }
    
    @Override
    @Transactional
    public Result<Void> batchDeleteUsers(List<Long> ids) {
        for (Long id : ids) {
            deleteUser(id);
        }
        log.info("批量删除用户成功: {} 个", ids.size());
        return Result.success(null);
    }
    
    @Override
    @Transactional
    public Result<Void> updateUserStatus(Long id, Integer status) {
        UserDO user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        user.setStatus(String.valueOf(status));
        user.setUpdateTime(LocalDateTime.now());
        userRepository.save(user);
        
        log.info("更新用户状态成功: {} -> {}", user.getUserName(), status);
        return Result.success(null);
    }
    
    @Override
    @Transactional
    public Result<Void> resetPassword(Long id, String newPassword) {
        UserDO user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdateTime(LocalDateTime.now());
        userRepository.save(user);
        
        log.info("重置用户密码成功: {}", user.getUserName());
        return Result.success(null);
    }
    
    @Override
    @Transactional
    public Result<Void> assignRole(Long userId, Long roleId) {
        UserDO user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        RoleDO role = roleRepository.findById(roleId).orElse(null);
        if (role == null) {
            return Result.error("角色不存在");
        }
        
        // 删除旧角色
        userRoleRepository.deleteByUserId(userId);
        
        // 创建新的用户角色关联
        UserRoleDO userRole = new UserRoleDO();
        userRole.setUserId(userId);
        userRole.setRoleId(roleId);
        userRole.setCreateTime(LocalDateTime.now());
        userRoleRepository.save(userRole);
        
        log.info("分配角色成功: 用户 {} -> 角色 {}", user.getUserName(), role.getRoleName());
        return Result.success(null);
    }
    
    @Override
    @Transactional
    public Result<Void> batchAssignRole(List<Long> userIds, Long roleId) {
        for (Long userId : userIds) {
            assignRole(userId, roleId);
        }
        log.info("批量分配角色成功: {} 个用户", userIds.size());
        return Result.success(null);
    }
    
    @Override
    @Transactional
    public BatchImportResultDTO importUsers(MultipartFile file) {
        BatchImportResultDTO result = new BatchImportResultDTO();
        result.setTotal(0);
        result.setSuccess(0);
        result.setFailed(0);
        result.setErrors(new ArrayList<>());
        
        try (InputStream is = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(is)) {
            
            Sheet sheet = workbook.getSheetAt(0);
            int totalRows = sheet.getPhysicalNumberOfRows() - 1; // 减去标题行
            result.setTotal(totalRows);
            
            for (int i = 1; i <= sheet.getPhysicalNumberOfRows(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                
                try {
                    // 读取Excel数据
                    String username = getCellValue(row.getCell(0));
                    String realName = getCellValue(row.getCell(1));
                    String studentNo = getCellValue(row.getCell(2));
                    String email = getCellValue(row.getCell(3));
                    String phone = getCellValue(row.getCell(4));
                    String deptName = getCellValue(row.getCell(5));
                    String roleName = getCellValue(row.getCell(6));
                    
                    // 检查必填字段
                    if (username.isEmpty() || realName.isEmpty()) {
                        BatchImportResultDTO.ImportError error = new BatchImportResultDTO.ImportError();
                        error.setRow(i + 1);
                        error.setMessage("用户名和姓名不能为空");
                        result.getErrors().add(error);
                        result.setFailed(result.getFailed() + 1);
                        continue;
                    }
                    
                    // 检查用户名是否已存在
                    if (userRepository.findByUsername(username).isPresent()) {
                        BatchImportResultDTO.ImportError error = new BatchImportResultDTO.ImportError();
                        error.setRow(i + 1);
                        error.setMessage("用户名 " + username + " 已存在");
                        result.getErrors().add(error);
                        result.setFailed(result.getFailed() + 1);
                        continue;
                    }
                    
                    // 查找院系
                    Long deptId = null;
                    if (!deptName.isEmpty()) {
                        DepartmentDO dept = departmentRepository.findByName(deptName).orElse(null);
                        if (dept != null) {
                            deptId = dept.getId();
                        }
                    }
                    
                    // 查找角色
                    Long roleId = null;
                    if (!roleName.isEmpty()) {
                        RoleDO role = roleRepository.findByName(roleName).orElse(null);
                        if (role != null) {
                            roleId = role.getId();
                        }
                    }
                    
                    // 创建用户
                    UserDO user = new UserDO();
                    user.setUserName(username);
                    user.setPassword(passwordEncoder.encode("123456"));
                    user.setRealName(realName);
                    user.setEmail(email);
                    user.setPhone(phone);
                    user.setDeptId(deptId);
                    user.setStatus("0");
                    user.setAuthStatus("0");
                    user.setCreateTime(LocalDateTime.now());
                    user.setUpdateTime(LocalDateTime.now());
                    
                    user = userRepository.save(user);
                    
                    // 分配角色
                    if (roleId != null) {
                        UserRoleDO userRole = new UserRoleDO();
                        userRole.setUserId(user.getId());
                        userRole.setRoleId(roleId);
                        userRole.setCreateTime(LocalDateTime.now());
                        userRoleRepository.save(userRole);
                    }
                    
                    result.setSuccess(result.getSuccess() + 1);
                    
                } catch (Exception e) {
                        BatchImportResultDTO.ImportError error = new BatchImportResultDTO.ImportError();
                        error.setRow(i + 1);
                        error.setMessage(e.getMessage());
                        result.getErrors().add(error);
                        result.setFailed(result.getFailed() + 1);
                    }
                }
                
        } catch (IOException e) {
            log.error("导入用户失败", e);
            BatchImportResultDTO.ImportError error = new BatchImportResultDTO.ImportError();
            error.setMessage("文件读取失败: " + e.getMessage());
            result.getErrors().add(error);
        }
        
        log.info("批量导入用户完成: 总数 {}, 成功 {}, 失败 {}", result.getTotal(), result.getSuccess(), result.getFailed());
        return result;
    }
    
    @Override
    @Transactional
    public Result<Void> verifyUser(Long userId, Boolean approved, String reason) {
        UserDO user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        user.setAuthStatus(approved ? "2" : "3"); // 2已认证 3认证失败
        user.setUpdateTime(LocalDateTime.now());
        userRepository.save(user);
        
        log.info("实名认证审核: 用户 {} -> {}", user.getUserName(), approved ? "通过" : "驳回");
        return Result.success(null);
    }
    
    @Override
    public Page<UserManageDTO> getPendingVerificationUsers(Pageable pageable) {
        List<UserDO> users = userRepository.findByAuthStatus("1"); // 待审核
        List<UserManageDTO> dtoList = users.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), dtoList.size());
        List<UserManageDTO> pageContent = dtoList.subList(start, end);
        
        return new PageImpl<>(pageContent, pageable, dtoList.size());
    }
    
    @Override
    public List<String> getUserPermissions(Long userId) {
        // 获取用户角色
        List<Long> roleIds = userRoleRepository.findRoleIdsByUserId(userId);
        
        // 获取角色权限
        List<String> permissions = new ArrayList<>();
        for (Long roleId : roleIds) {
            RoleDO role = roleRepository.findById(roleId).orElse(null);
            // RoleDO没有permissions字段，返回空列表
        }
        
        return permissions.stream().distinct().collect(Collectors.toList());
    }
    
    /**
     * 内部方法：为用户分配角色（不检查参数）
     */
    private void assignRoleInternal(Long userId, Long roleId) {
        UserRoleDO userRole = new UserRoleDO();
        userRole.setUserId(userId);
        userRole.setRoleId(roleId);
        userRole.setCreateTime(LocalDateTime.now());
        userRoleRepository.save(userRole);
    }
    
    private UserManageDTO convertToDTO(UserDO user) {
        UserManageDTO dto = new UserManageDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUserName());
        dto.setRealName(user.getRealName());
        dto.setUserNo(user.getUserName()); // 学号/工号使用userName字段
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setDeptId(user.getDeptId());
        dto.setStatus("1".equals(user.getStatus()) ? 0 : 1); // 数据库: 0正常 1停用 -> 前端: 1正常 0禁用
        dto.setVerified("2".equals(user.getAuthStatus()));
        dto.setCreateTime(user.getCreateTime());
        dto.setCreatedAt(user.getCreateTime()); // 设置前端字段别名
        dto.setLastLoginTime(user.getLastLoginTime());
        
        // 获取院系名称
        if (user.getDeptId() != null) {
            DepartmentDO dept = departmentRepository.findById(user.getDeptId()).orElse(null);
            if (dept != null) {
                dto.setDeptName(dept.getDeptName());
            }
        }
        
        // 获取角色信息
        List<Long> roleIds = userRoleRepository.findRoleIdsByUserId(user.getId());
        log.info("用户 {} 的角色ID列表: {}", user.getUserName(), roleIds);
        if (!roleIds.isEmpty()) {
            dto.setRoleId(roleIds.get(0));
            RoleDO role = roleRepository.findById(roleIds.get(0)).orElse(null);
            log.info("查询到的角色对象: {}", role);
            if (role != null) {
                log.info("角色详情 - ID: {}, roleName: {}, roleKey: {}", role.getId(), role.getRoleName(), role.getRoleKey());
                dto.setRoleName(role.getRoleName());
                dto.setRoleKey(role.getRoleKey());
            } else {
                log.warn("未找到角色ID {} 对应的角色", roleIds.get(0));
            }
        } else {
            log.warn("用户 {} 没有关联的角色", user.getUserName());
        }
        
        // 获取违规次数 - 暂时设为0
        dto.setViolationCount(0);
        
        return dto;
    }
    
    private String getCellValue(Cell cell) {
        if (cell == null) {
            return "";
        }
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                return String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            default:
                return "";
        }
    }
    
    @Override
    public org.springframework.http.ResponseEntity<byte[]> downloadImportTemplate() {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("用户导入模板");
            
            // 创建标题行
            Row headerRow = sheet.createRow(0);
            String[] headers = {"用户名", "姓名", "学号/工号", "邮箱", "电话", "院系", "角色"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }
            
            // 写入字节数组
            java.io.ByteArrayOutputStream outputStream = new java.io.ByteArrayOutputStream();
            workbook.write(outputStream);
            
            return org.springframework.http.ResponseEntity.ok()
                    .header("Content-Disposition", "attachment; filename=user_import_template.xlsx")
                    .header("Content-Type", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                    .body(outputStream.toByteArray());
        } catch (IOException e) {
            log.error("生成导入模板失败", e);
            return org.springframework.http.ResponseEntity.internalServerError().build();
        }
    }
}