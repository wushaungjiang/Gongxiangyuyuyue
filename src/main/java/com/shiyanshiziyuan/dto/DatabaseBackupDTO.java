package com.shiyanshiziyuan.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 数据库备份信息DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "数据库备份信息")
public class DatabaseBackupDTO {

    @Schema(description = "备份ID")
    private Long id;

    @Schema(description = "备份文件名")
    private String fileName;

    @Schema(description = "备份文件路径")
    private String filePath;

    @Schema(description = "备份文件大小（字节）")
    private Long fileSize;

    @Schema(description = "备份类型：FULL-全量备份，INCREMENTAL-增量备份")
    private String backupType;

    @Schema(description = "备份状态：SUCCESS-成功，FAILED-失败，IN_PROGRESS-进行中")
    private String status;

    @Schema(description = "备份描述")
    private String description;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "创建人ID")
    private Long createBy;

    @Schema(description = "创建人姓名")
    private String createByName;
}
