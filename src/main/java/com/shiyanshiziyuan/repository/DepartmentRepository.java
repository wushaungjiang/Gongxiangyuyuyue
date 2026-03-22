package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.interceptor.entity.DepartmentDO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 院系数据访问层接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface DepartmentRepository extends JpaRepository<DepartmentDO, Long> {

    /**
     * 根据院系名称查询院系（兼容旧方法）
     * 
     * @param name 院系名称
     * @return 院系实体
     */
    default Optional<DepartmentDO> findByName(String name) {
        return findByDeptName(name);
    }

    /**
     * 根据院系名称查询院系
     * 
     * @param deptName 院系名称
     * @return 院系实体
     */
    Optional<DepartmentDO> findByDeptName(String deptName);

    /**
     * 根据院系名称和删除标志查询院系
     * 
     * @param deptName 院系名称
     * @param delFlag 删除标志
     * @return 院系实体
     */
    Optional<DepartmentDO> findByDeptNameAndDelFlag(String deptName, String delFlag);

    /**
     * 根据删除标志查询所有院系
     * 
     * @param delFlag 删除标志
     * @return 院系列表
     */
    List<DepartmentDO> findByDelFlag(String delFlag);

    /**
     * 根据负责人查询院系
     * 
     * @param leader 负责人
     * @return 院系实体
     */
    Optional<DepartmentDO> findByLeader(String leader);

    /**
     * 检查院系名称是否存在
     * 
     * @param deptName 院系名称
     * @return 是否存在
     */
    boolean existsByDeptName(String deptName);

    /**
     * 根据院系ID列表批量查询院系
     * 
     * @param deptIds 院系ID列表
     * @return 院系列表
     */
    List<DepartmentDO> findByIdIn(List<Long> deptIds);

    /**
     * 统计院系总数（按删除标志）
     * 
     * @param delFlag 删除标志
     * @return 院系总数
     */
    long countByDelFlag(String delFlag);

    /**
     * 根据院系名称模糊查询
     * 
     * @param deptName 院系名称
     * @param delFlag 删除标志
     * @return 院系列表
     */
    List<DepartmentDO> findByDeptNameContainingAndDelFlag(String deptName, String delFlag);

}