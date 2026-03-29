package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.entity.PasswordResetTokenDO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * 密码重置令牌数据访问层
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetTokenDO, Long> {

    /**
     * 根据令牌查询
     */
    Optional<PasswordResetTokenDO> findByToken(String token);

    /**
     * 根据用户ID查询有效令牌
     */
    Optional<PasswordResetTokenDO> findByUserIdAndUsedFalseAndExpireTimeAfter(Long userId, LocalDateTime now);

    /**
     * 删除用户的所有令牌
     */
    void deleteByUserId(Long userId);

    /**
     * 删除过期的令牌
     */
    void deleteByExpireTimeBefore(LocalDateTime now);
}