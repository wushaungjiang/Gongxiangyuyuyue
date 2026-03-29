package com.shiyanshiziyuan.interceptor.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 导入记录实体类
 * 用于记录批量导入操作的历史记录
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "t_import_record")
public class ImportRecordDO extends BaseEntity {

    /**
     * 导入类型（1用户 2设备 3耗材）
     */
    @Column(name = "import_type", length = 1, nullable = false)
    private String importType;

    /**
     * 文件名
     */
    @Column(name = "file_name", length = 200)
    private String fileName;

    /**
     * 总条数
     */
    @Column(name = "total_count")
    private Integer totalCount;

    /**
     * 成功条数
     */
    @Column(name = "success_count")
    private Integer successCount;

    /**
     * 失败条数
     */
    @Column(name = "fail_count")
    private Integer failCount;

    /**
     * 错误信息
     */
    @Column(name = "error_info", columnDefinition = "TEXT")
    private String errorInfo;

    /**
     * 操作人ID
     */
    @Column(name = "operator_id")
    private Long operatorId;

    /**
     * 操作人姓名
     */
    @Column(name = "operator_name", length = 50)
    private String operatorName;
}