package com.shiyanshiziyuan.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 导入记录DTO
 * 用于记录批量导入操作的历史记录
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class ImportRecordDTO {
    private Long id;
    private String importType; // user-用户 equipment-设备 consumable-耗材
    private Integer totalCount;
    private Integer successCount;
    private Integer failCount;
    private String filePath;
    private String errorFilePath;
    private Long operatorId;
    private String operatorName;
    private String status; // 0-处理中 1-成功 2-部分成功 3-失败
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}