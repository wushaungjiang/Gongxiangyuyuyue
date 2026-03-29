package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.interceptor.entity.ConsumablePickupDO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 耗材领用登记Repository
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface ConsumablePickupRepository extends JpaRepository<ConsumablePickupDO, Long>, JpaSpecificationExecutor<ConsumablePickupDO> {

    /**
     * 根据耗材ID查询领用记录
     */
    List<ConsumablePickupDO> findByConsumableIdOrderByCreateTimeDesc(Long consumableId);

    /**
     * 根据用户ID查询领用记录
     */
    List<ConsumablePickupDO> findByUserIdOrderByCreateTimeDesc(Long userId);

    /**
     * 根据状态查询领用记录
     */
    List<ConsumablePickupDO> findByStatusOrderByCreateTimeDesc(String status);
}