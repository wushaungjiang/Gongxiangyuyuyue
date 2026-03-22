package com.shiyanshiziyuan.dto;

import lombok.Data;

import java.util.List;

/**
 * 批量导入结果DTO
 */
@Data
public class BatchImportResultDTO {
    /**
     * 总数
     */
    private int total;

    /**
     * 成功数
     */
    private int success;

    /**
     * 失败数
     */
    private int failed;

    /**
     * 失败详情
     */
    private List<ImportError> errors;

    @Data
    public static class ImportError {
        /**
         * 行号
         */
        private int row;

        /**
         * 错误信息
         */
        private String message;
    }
}