package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.interceptor.entity.SafetyConfirmationDO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 安全须知确认Repository
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface SafetyConfirmationRepository extends JpaRepository<SafetyConfirmationDO, Long> {

    /**
     * 根据用户ID查询确认记录
     */
    List<SafetyConfirmationDO> findByUserIdOrderByConfirmTimeDesc(Long userId);
    
    /**
     * 根据用户ID查询确认记录
     */
    List<SafetyConfirmationDO> findByUserId(Long userId);

    /**
     * 根据预约ID查询确认记录
     */
    Optional<SafetyConfirmationDO> findByReservationId(Long reservationId);

    /**
     * 根据用户ID和安全须知类型查询最新确认记录
     */
    Optional<SafetyConfirmationDO> findFirstByUserIdAndSafetyTypeOrderByConfirmTimeDesc(Long userId, String safetyType);

    /**
     * 检查用户是否已确认某类型的安全须知
     */
    boolean existsByUserIdAndSafetyType(Long userId, String safetyType);
    /**
     * 根据用户ID和预约ID查询确认记录
     */
    Optional<SafetyConfirmationDO> findByUserIdAndReservationId(Long userId, Long reservationId);
}