package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.entity.SafetyConfirmDO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 安全须知确认Repository
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface SafetyConfirmRepository extends JpaRepository<SafetyConfirmDO, Long> {
    
    /**
     * 查找用户最新的有效确认记录
     */
    @Query("SELECT sc FROM SafetyConfirmDO sc WHERE sc.userId = :userId " +
           "AND sc.safetyType = :safetyType AND sc.isValid = true " +
           "AND (sc.expireTime IS NULL OR sc.expireTime > :now) " +
           "ORDER BY sc.confirmTime DESC")
    Optional<SafetyConfirmDO> findLatestValidConfirm(@Param("userId") Long userId, 
                                                      @Param("safetyType") String safetyType,
                                                      @Param("now") LocalDateTime now);
    
    /**
     * 查找用户所有确认记录
     */
    List<SafetyConfirmDO> findByUserIdOrderByConfirmTimeDesc(Long userId);
    
    /**
     * 查找用户指定类型的确认记录
     */
    List<SafetyConfirmDO> findByUserIdAndSafetyTypeOrderByConfirmTimeDesc(Long userId, String safetyType);
    
    /**
     * 检查用户是否有有效的确认
     */
    @Query("SELECT CASE WHEN COUNT(sc) > 0 THEN true ELSE false END FROM SafetyConfirmDO sc " +
           "WHERE sc.userId = :userId AND sc.safetyType = :safetyType AND sc.isValid = true " +
           "AND (sc.expireTime IS NULL OR sc.expireTime > :now)")
    boolean hasValidConfirm(@Param("userId") Long userId, 
                            @Param("safetyType") String safetyType,
                            @Param("now") LocalDateTime now);
    
    /**
     * 查找过期的确认记录
     */
    @Query("SELECT sc FROM SafetyConfirmDO sc WHERE sc.expireTime IS NOT NULL " +
           "AND sc.expireTime < :now AND sc.isValid = true")
    List<SafetyConfirmDO> findExpiredConfirms(@Param("now") LocalDateTime now);
}