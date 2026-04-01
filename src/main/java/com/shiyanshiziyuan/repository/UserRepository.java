package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.interceptor.entity.UserDO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 用户数据访问层接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface UserRepository extends JpaRepository<UserDO, Long>, JpaSpecificationExecutor<UserDO> {

    /**
     * 根据用户名查询用户（兼容旧方法）
     * 
     * @param username 用户名（学号/工号）
     * @return 用户实体
     */
    default Optional<UserDO> findByUsername(String username) {
        return findByUserName(username);
    }

    /**
     * 根据用户名查询用户
     * 
     * @param userName 用户名（学号/工号）
     * @return 用户实体
     */
    Optional<UserDO> findByUserName(String userName);

    /**
     * 根据用户名和删除标志查询用户
     * 
     * @param userName 用户名
     * @param delFlag 删除标志
     * @return 用户实体
     */
    Optional<UserDO> findByUserNameAndDelFlag(String userName, String delFlag);

    /**
     * 根据院系ID查询用户列表
     * 
     * @param deptId 院系ID
     * @return 用户列表
     */
    List<UserDO> findByDeptId(Long deptId);

    /**
     * 根据状态查询用户列表
     * 
     * @param status 状态
     * @return 用户列表
     */
    List<UserDO> findByStatus(String status);

    /**
     * 根据角色名称统计用户数量
     * 
     * @param roleName 角色名称
     * @return 用户数量
     */
    @Query("SELECT COUNT(DISTINCT u.id) FROM UserDO u " +
           "JOIN UserRoleDO ur ON u.id = ur.userId " +
           "JOIN RoleDO r ON ur.roleId = r.id " +
           "WHERE r.roleName = :roleName AND u.delFlag = '0'")
    long countByRoleName(@Param("roleName") String roleName);

    /**
     * 根据院系ID和状态查询用户列表
     * 
     * @param deptId 院系ID
     * @param status 状态
     * @return 用户列表
     */
    List<UserDO> findByDeptIdAndStatus(Long deptId, String status);

    /**
     * 根据手机号码查询用户
     * 
     * @param phone 手机号码
     * @return 用户实体
     */
    Optional<UserDO> findByPhone(String phone);

    /**
     * 根据邮箱查询用户
     * 
     * @param email 邮箱
     * @return 用户实体
     */
    Optional<UserDO> findByEmail(String email);

    /**
     * 根据认证状态查询用户（待审核）
     * 
     * @param authStatus 认证状态
     * @return 用户列表
     */
    List<UserDO> findByAuthStatus(String authStatus);

    /**
     * 根据删除标志分页查询用户
     * 
     * @param delFlag 删除标志
     * @param pageable 分页参数
     * @return 用户分页列表
     */
    Page<UserDO> findByDelFlag(String delFlag, Pageable pageable);

    /**
     * 根据真实姓名模糊查询用户
     * 
     * @param realName 真实姓名
     * @param delFlag 删除标志
     * @return 用户列表
     */
    List<UserDO> findByRealNameContainingAndDelFlag(String realName, String delFlag);

    /**
     * 检查用户名是否存在
     * 
     * @param userName 用户名
     * @return 是否存在
     */
    boolean existsByUserName(String userName);

    /**
     * 检查手机号码是否存在
     * 
     * @param phone 手机号码
     * @return 是否存在
     */
    boolean existsByPhone(String phone);

    /**
     * 检查邮箱是否存在
     * 
     * @param email 邮箱
     * @return 是否存在
     */
    boolean existsByEmail(String email);

    /**
     * 根据用户ID列表批量查询用户
     * 
     * @param userIds 用户ID列表
     * @return 用户列表
     */
    List<UserDO> findByIdIn(List<Long> userIds);

    /**
     * 查询用户总数（按状态）
     * 
     * @param status 状态
     * @param delFlag 删除标志
     * @return 用户总数
     */
    long countByStatusAndDelFlag(String status, String delFlag);

    /**
     * 根据院系ID统计用户数量
     * 
     * @param deptId 院系ID
     * @param delFlag 删除标志
     * @return 用户数量
     */
    long countByDeptIdAndDelFlag(Long deptId, String delFlag);

    /**
     * 多条件查询用户
     * 
     * @param userName 用户名
     * @param realName 真实姓名
     * @param deptId 院系ID
     * @param status 状态
     * @param delFlag 删除标志
     * @param pageable 分页参数
     * @return 用户分页列表
     */
    @Query("SELECT u FROM UserDO u WHERE " +
           "(:userName IS NULL OR u.userName LIKE %:userName%) AND " +
           "(:realName IS NULL OR u.realName LIKE %:realName%) AND " +
           "(:deptId IS NULL OR u.deptId = :deptId) AND " +
           "(:status IS NULL OR u.status = :status) AND " +
           "u.delFlag = :delFlag")
    Page<UserDO> findByConditions(@Param("userName") String userName,
                                   @Param("realName") String realName,
                                   @Param("deptId") Long deptId,
                                   @Param("status") String status,
                                   @Param("delFlag") String delFlag,
                                   Pageable pageable);

    /**
     * 根据角色查询用户列表
     *
     * @param roleName 角色名称
     * @return 用户列表
     */
    @Query("SELECT DISTINCT u FROM UserDO u " +
           "JOIN UserRoleDO ur ON u.id = ur.userId " +
           "JOIN RoleDO r ON ur.roleId = r.id " +
           "WHERE r.roleName = :roleName AND u.delFlag = '0' AND u.status = '1'")
    List<UserDO> findByRole(@Param("roleName") String roleName);

    /**
     * 根据多个角色查询用户列表
     *
     * @param roleNames 角色名称列表
     * @return 用户列表
     */
    @Query("SELECT DISTINCT u FROM UserDO u " +
           "JOIN UserRoleDO ur ON u.id = ur.userId " +
           "JOIN RoleDO r ON ur.roleId = r.id " +
           "WHERE r.roleName IN :roleNames AND u.delFlag = '0' AND u.status = '1'")
    List<UserDO> findByRoleIn(@Param("roleNames") List<String> roleNames);

    /**
     * 根据状态统计用户数量
     * 
     * @param status 状态
     * @return 用户数量
     */
    long countByStatus(String status);

}