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

    /**
     * 预约成功率统计
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SuccessRateStats {
        /**
         * 总预约数
         */
        private Long totalReservations;

        /**
         * 成功预约数（已批准+已完成）
         */
        private Long successReservations;

        /**
         * 失败预约数（已拒绝+已取消）
         */
        private Long failedReservations;

        /**
         * 待处理预约数
         */
        private Long pendingReservations;

        /**
         * 总体成功率（百分比）
         */
        private Double successRate;

        /**
         * 失败率（百分比）
         */
        private Double failureRate;

        /**
         * 按资源类型统计的成功率
         */
        private List<ResourceTypeSuccessRate> resourceTypeRates;

        /**
         * 按时间段统计的成功率
         */
        private List<TimePeriodSuccessRate> timePeriodRates;

        /**
         * 按院系统计的成功率
         */
        private List<DepartmentSuccessRate> departmentRates;
    }

    /**
     * 资源类型成功率
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ResourceTypeSuccessRate {
        private String resourceType;
        private Long total;
        private Long success;
        private Double successRate;
    }

    /**
     * 时间段成功率
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TimePeriodSuccessRate {
        private String period;
        private Long total;
        private Long success;
        private Double successRate;
    }

    /**
     * 院系成功率
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DepartmentSuccessRate {
        private String department;
        private Long total;
        private Long success;
        private Double successRate;
    }

    /**
     * 资源使用率深度分析
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UsageAnalysis {
        /**
         * 资源类型
         */
        private String resourceType;

        /**
         * 总资源数
         */
        private Long totalResources;

        /**
         * 平均使用率
         */
        private Double averageUsageRate;

        /**
         * 峰值使用率
         */
        private Double peakUsageRate;

        /**
         * 最低使用率
         */
        private Double minUsageRate;

        /**
         * 使用率趋势（按天/周/月）
         */
        private List<UsageTrend> usageTrends;

        /**
         * 同比数据
         */
        private YearOverYearComparison yearOverYear;

        /**
         * 环比数据
         */
        private MonthOverMonthComparison monthOverMonth;

        /**
         * 资源使用率排名
         */
        private List<ResourceUsageRanking> resourceRankings;
    }

    /**
     * 使用率趋势
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UsageTrend {
        private String date;
        private Double usageRate;
        private Long usageCount;
        private Long totalCount;
    }

    /**
     * 同比数据
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class YearOverYearComparison {
        private Double currentPeriodRate;
        private Double lastYearRate;
        private Double growthRate;
        private String trend; // UP, DOWN, STABLE
    }

    /**
     * 环比数据
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MonthOverMonthComparison {
        private Double currentMonthRate;
        private Double lastMonthRate;
        private Double growthRate;
        private String trend; // UP, DOWN, STABLE
    }

    /**
     * 资源使用率排名
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ResourceUsageRanking {
        private Long resourceId;
        private String resourceName;
        private Double usageRate;
        private Long usageCount;
        private Integer rank;
    }

    /**
     * 设备损耗数据统计
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EquipmentDamageStats {
        /**
         * 总设备数
         */
        private Long totalEquipment;

        /**
         * 损坏设备数
         */
        private Long damagedEquipment;

        /**
         * 损坏率
         */
        private Double damageRate;

        /**
         * 维修中设备数
         */
        private Long repairingEquipment;

        /**
         * 已报废设备数
         */
        private Long scrappedEquipment;

        /**
         * 按设备类型统计损耗
         */
        private List<EquipmentTypeDamage> typeDamages;

        /**
         * 损耗趋势
         */
        private List<DamageTrend> damageTrends;

        /**
         * 高损耗设备列表
         */
        private List<HighDamageEquipment> highDamageEquipments;
    }

    /**
     * 设备类型损耗
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EquipmentTypeDamage {
        private String equipmentType;
        private Long totalCount;
        private Long damagedCount;
        private Double damageRate;
    }

    /**
     * 损耗趋势
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DamageTrend {
        private String date;
        private Long damageCount;
        private Long repairCount;
        private Long scrapCount;
    }

    /**
     * 高损耗设备
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HighDamageEquipment {
        private Long equipmentId;
        private String equipmentName;
        private String equipmentCode;
        private Integer damageCount;
        private String status;
        private Double damageRate;
    }
}