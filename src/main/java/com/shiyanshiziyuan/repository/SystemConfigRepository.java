package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.interceptor.entity.SystemConfigDO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 系统配置Repository
 * 提供系统配置数据的数据库访问操作
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface SystemConfigRepository extends JpaRepository<SystemConfigDO, Long> {

    /**
     * 根据配置键查询配置
     */
    Optional<SystemConfigDO> findByConfigKey(String configKey);

    /**
     * 根据配置键查询配置值
     */
    Optional<SystemConfigDO> findByConfigKeyAndDelFlag(String configKey, String delFlag);
}