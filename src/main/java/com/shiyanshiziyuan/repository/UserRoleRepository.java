package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.interceptor.entity.UserRoleDO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 用户角色关联数据访问层接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface UserRoleRepository extends JpaRepository<UserRoleDO, Long> {

    /**
     * 根据用户ID查询用户角色关联列表
     * 
     * @param userId 用户ID
     * @return 用户角色关联列表
     */
    List<UserRoleDO> findByUserId(Long userId);

    /**
     * 根据角色ID查询用户角色关联列表
     * 
     * @param roleId 角色ID
     * @return 用户角色关联列表
     */
    List<UserRoleDO> findByRoleId(Long roleId);

    /**
     * 根据用户ID和角色ID查询关联
     * 
     * @param userId 用户ID
     * @param roleId 角色ID
     * @return 用户角色关联
     */
    Optional<UserRoleDO> findByUserIdAndRoleId(Long userId, Long roleId);

    /**
     * 根据用户ID删除所有角色关联
     * 
     * @param userId 用户ID
     * @return 删除数量
     */
    @Modifying
    @Query("DELETE FROM UserRoleDO ur WHERE ur.userId = :userId")
    int deleteByUserId(@Param("userId") Long userId);

    /**
     * 根据角色ID删除所有用户关联
     * 
     * @param roleId 角色ID
     * @return 删除数量
     */
    @Modifying
    @Query("DELETE FROM UserRoleDO ur WHERE ur.roleId = :roleId")
    int deleteByRoleId(@Param("roleId") Long roleId);

    /**
     * 根据用户ID列表查询角色ID列表
     * 
     * @param userId 用户ID
     * @return 角色ID列表
     */
    @Query("SELECT ur.roleId FROM UserRoleDO ur WHERE ur.userId = :userId")
    List<Long> findRoleIdsByUserId(@Param("userId") Long userId);

    /**
     * 根据角色ID查询用户ID列表
     * 
     * @param roleId 角色ID
     * @return 用户ID列表
     */
    @Query("SELECT ur.userId FROM UserRoleDO ur WHERE ur.roleId = :roleId")
    List<Long> findUserIdsByRoleId(@Param("roleId") Long roleId);

    /**
     * 检查用户是否拥有指定角色
     * 
     * @param userId 用户ID
     * @param roleId 角色ID
     * @return 是否存在
     */
    boolean existsByUserIdAndRoleId(Long userId, Long roleId);

    /**
     * 统计角色下的用户数量
     * 
     * @param roleId 角色ID
     * @return 用户数量
     */
    long countByRoleId(Long roleId);

    /**
     * 根据角色代码统计用户数量
     * 
     * @param roleKey 角色代码
     * @return 用户数量
     */
    @Query("SELECT COUNT(ur) FROM UserRoleDO ur JOIN RoleDO r ON ur.roleId = r.id WHERE r.roleKey = :roleKey")
    long countByRoleKey(@Param("roleKey") String roleKey);

}