package com.shiyanshiziyuan.repository;

import com.shiyanshiziyuan.interceptor.entity.LabRoomScheduleDO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 场地开放时间Repository
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Repository
public interface LabRoomScheduleRepository extends JpaRepository<LabRoomScheduleDO, Long> {

    /**
     * 根据场地ID查询开放时间
     */
    List<LabRoomScheduleDO> findByRoomId(Long roomId);
    
    /**
     * 根据场地ID查询开放时间，按星期和开始时间排序
     */
    List<LabRoomScheduleDO> findByRoomIdOrderByWeekDayAscOpenStartTimeAsc(Long roomId);

    /**
     * 根据场地ID和星期查询
     */
    List<LabRoomScheduleDO> findByRoomIdAndWeekDay(Long roomId, Integer weekDay);

    /**
     * 根据场地ID删除
     */
    void deleteByRoomId(Long roomId);
}