package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.interceptor.entity.RoleDO;
import com.shiyanshiziyuan.interceptor.entity.UserRoleDO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
 import java.util.Optional;

/**
 * 角色数据访问层
 *
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@Repository
public class RoleRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 根据用户ID查询角色列表
     *
     * @param userId 用户ID
     * @return 角色列表
     */
    public List<RoleDO> findRolesByUserId(Long userId) {
        log.info("查询用户角色，用户ID: {}", userId);
        String sql = "SELECT r.id, r.role_name, r.role_key, r.sort_order, r.status, r.create_time, r.update_time, r.remark, '0' as del_flag, '' as create_by, '' as update_by " +
                "FROM t_role r " +
                "INNER JOIN t_user_role ur ON r.id = ur.role_id " +
                "WHERE ur.user_id = ?";
        log.info("执行SQL: {}", sql);
        List<RoleDO> roles = jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(RoleDO.class), userId);
        log.info("查询结果数量: {}", roles != null ? roles.size() : 0);
        if (roles != null) {
            roles.forEach(role -> log.info("查询到角色: id={}, name={}, key={}", role.getId(), role.getRoleName(), role.getRoleKey()));
        }
        return roles;
    }

    /**
     * 根据角色名称查询角色
     *
     * @param roleName 角色名称
     * @return 角色对象
     */
    public Optional<RoleDO> findByRoleName(String roleName) {
        log.info("根据角色名称查询角色: {}", roleName);
        String sql = "SELECT id, role_name, role_key, sort_order, status, create_time, update_time, remark, '0' as del_flag, '' as create_by, '' as update_by FROM t_role WHERE role_name = ?";
        List<RoleDO> roles = jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(RoleDO.class), roleName);
        if (roles != null && !roles.isEmpty()) {
            return Optional.of(roles.get(0));
        }
        return Optional.empty();
    }

    /**
     * 根据角色权限字符查询角色
     *
     * @param roleKey 角色权限字符
     * @return 角色对象
     */
    public Optional<RoleDO> findByRoleKey(String roleKey) {
        log.info("根据角色权限字符查询角色: {}", roleKey);
        String sql = "SELECT id, role_name, role_key, sort_order, status, create_time, update_time, remark, '0' as del_flag, '' as create_by, '' as update_by FROM t_role WHERE role_key = ?";
        List<RoleDO> roles = jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(RoleDO.class), roleKey);
        if (roles != null && !roles.isEmpty()) {
            return Optional.of(roles.get(0));
        }
        return Optional.empty();
    }

    /**
     * 根据ID查询角色
     *
     * @param id 角色ID
     * @return 角色对象
     */
    public Optional<RoleDO> findById(Long id) {
        log.info("根据ID查询角色: {}", id);
        String sql = "SELECT id, role_name, role_key, sort_order, status, create_time, update_time, remark, '0' as del_flag, '' as create_by, '' as update_by FROM t_role WHERE id = ?";
        List<RoleDO> roles = jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(RoleDO.class), id);
        if (roles != null && !roles.isEmpty()) {
            return Optional.of(roles.get(0));
        }
        return Optional.empty();
    }

    /**
     * 根据角色名称查询角色（别名方法）
     *
     * @param name 角色名称
     * @return 角色对象
     */
    public Optional<RoleDO> findByName(String name) {
        return findByRoleName(name);
    }

    /**
     * 检查角色是否存在
     *
     * @param id 角色ID
     * @return 是否存在
     */
    public boolean existsById(Long id) {
        String sql = "SELECT COUNT(*) FROM t_role WHERE id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, id);
        return count != null && count > 0;
    }
}