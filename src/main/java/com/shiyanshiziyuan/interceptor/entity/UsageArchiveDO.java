package com.shiyanshiziyuan.interceptor.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 使用记录归档实体类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "t_usage_archive")
public class UsageArchiveDO extends BaseEntity {

    /**
     * 归档批次号
     */
    @Column(name = "archive_batch", length = 50, nullable = false)
    private String archiveBatch;

    /**
     * 归档名称
     */
    @Column(name = "archive_name", length = 100)
    private String archiveName;

    /**
     * 归档类型（lab-实验室使用 equipment-设备使用 consumable-耗材使用）
     */
    @Column(name = "archive_type", length = 20, nullable = false)
    private String archiveType;

    /**
     * 归档开始日期
     */
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    /**
     * 归档结束日期
     */
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    /**
     * 归档记录数
     */
    @Column(name = "record_count")
    private Integer recordCount;

    /**
     * 归档数据（JSON格式）
     */
    @Column(name = "archive_data", columnDefinition = "LONGTEXT")
    private String archiveData;

    /**
     * 归档人ID
     */
    @Column(name = "archiver_id")
    private Long archiverId;

    /**
     * 归档人姓名
     */
    @Column(name = "archiver_name", length = 50)
    private String archiverName;

    /**
     * 归档时间
     */
    @Column(name = "archive_time")
    private LocalDateTime archiveTime;

    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;

    /**
     * 删除标志（0未删除 1已删除）
     */
    @Column(name = "del_flag", length = 1)
    private String delFlag;

    /**
     * 归档状态（PENDING-待归档 COMPLETED-已完成）
     */
    @Column(name = "status", length = 20)
    private String status;
}