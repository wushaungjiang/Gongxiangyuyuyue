package com.shiyanshiziyuan.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 备份请求DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "备份请求")
public class BackupRequestDTO {

    @Schema(description = "备份类型：FULL-全量备份，INCREMENTAL-增量备份", allowableValues = {"FULL", "INCREMENTAL"})
    @NotBlank(message = "备份类型不能为空")
    private String backupType;

    @Schema(description = "备份描述")
    private String description;
}