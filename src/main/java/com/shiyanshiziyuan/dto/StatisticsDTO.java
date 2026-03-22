package com.shiyanshiziyuan.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 统计数据DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatisticsDTO {
    
    /**
     * 总预约数
     */
    private Long totalReservations;
    
    /**
     * 待审核预约数
     */
    private Long pendingReservations;
    
    /**
     * 已通过预约数
     */
    private Long approvedReservations;
    
    /**
     * 已拒绝预约数
     */
    private Long rejectedReservations;
    
    /**
     * 已完成预约数
     */
    private Long completedReservations;
    
    /**
     * 已取消预约数
     */
    private Long cancelledReservations;
    
    /**
     * 场地预约数
     */
    private Long venueReservations;
    
    /**
     * 设备预约数
     */
    private Long equipmentReservations;
    
    /**
     * 耗材预约数
     */
    private Long consumableReservations;
    
    /**
     * 总用户数
     */
    private Long totalUsers;
    
    /**
     * 学生用户数
     */
    private Long studentUsers;
    
    /**
     * 教师用户数
     */
    private Long teacherUsers;
    
    /**
     * 场地总数
     */
    private Long totalVenues;
    
    /**
     * 可用场地数
     */
    private Long availableVenues;
    
    /**
     * 设备总数
     */
    private Long totalEquipment;
    
    /**
     * 可用设备数
     */
    private Long availableEquipment;
    
    /**
     * 耗材种类数
     */
    private Long totalConsumables;
    
    /**
     * 库存预警耗材数
     */
    private Long warningConsumables;
    
    /**
     * 违规记录数
     */
    private Long violationRecords;
    
    /**
     * 待处理报修数
     */
    private Long pendingRepairs;
    
    /**
     * 今日预约数
     */
    private Long todayReservations;
    
    /**
     * 本周预约数
     */
    private Long weekReservations;
    
    /**
     * 本月预约数
     */
    private Long monthReservations;
    
    /**
     * 预约趋势数据（按日期）
     */
    private List<Map<String, Object>> reservationTrend;
    
    /**
     * 资源使用排行
     */
    private List<Map<String, Object>> resourceUsageRanking;
    
    /**
     * 用户活跃度排行
     */
    private List<Map<String, Object>> userActivityRanking;
    
    /**
     * 院系使用统计
     */
    private List<Map<String, Object>> departmentUsage;
    
    /**
     * 时段分布统计
     */
    private List<Map<String, Object>> timeDistribution;

    /**
     * 概览数据
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Overview {
        private Long totalReservations;
        private Long pendingReservations;
        private Long approvedReservations;
        private Long rejectedReservations;
        private Long completedReservations;
        private Long cancelledReservations;
        private Long totalUsers;
        private Long studentUsers;
        private Long teacherUsers;
        private Long totalVenues;
        private Long availableVenues;
        private Long totalEquipment;
        private Long availableEquipment;
        private Long totalConsumables;
        private Long warningConsumables;
        private Long violationRecords;
        private Long pendingRepairs;
        private Long pendingApprovals;
        private Long todayReservations;
        private Long weekReservations;
        private Long monthReservations;
    }

    /**
     * 预约趋势数据
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Trend {
        private List<String> dates;
        private List<Long> venueReservations;
        private List<Long> equipmentReservations;
        private List<Long> consumableReservations;
        private List<Long> totalReservations;
        private List<Map<String, Object>> data;
    }

    /**
     * 资源使用率
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UsageRate {
        private Long resourceId;
        private String resourceName;
        private String resourceType;
        private Long totalReservations;
        private Long completedReservations;
        private Double usageRate;
    }
}