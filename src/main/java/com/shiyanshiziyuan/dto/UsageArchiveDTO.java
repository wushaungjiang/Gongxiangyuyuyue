package com.shiyanshiziyuan.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 使用记录归档DTO
 * 用于对历史使用数据进行归档处理
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class UsageArchiveDTO {

    private Long id;

    /**
     * 归档批次号
     */
    private String archiveBatch;

    /**
     * 归档名称
     */
    private String archiveName;

    /**
     * 归档类型
     */
    private String archiveType;

    /**
     * 归档开始日期
     */
    private LocalDate startDate;

    /**
     * 归档结束日期
     */
    private LocalDate endDate;

    /**
     * 归档记录数
     */
    private Integer recordCount;

    /**
     * 归档状态：PENDING-待归档，COMPLETED-已完成
     */
    private String status;

    /**
     * 归档数据（JSON格式）
     */
    private String archiveData;

    /**
     * 归档人ID
     */
    private Long archiverId;

    /**
     * 归档人姓名
     */
    private String archiverName;

    /**
     * 归档时间
     */
    private LocalDateTime archiveTime;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}