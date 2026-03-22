package com.shiyanshiziyuan.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 操作日志DTO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class OperationLogDTO {
    private Long id;
    private Long userId;
    private String userName;
    private String operation;
    private String module;
    private String description;
    private String requestMethod;
    private String requestUrl;
    private String requestParams;
    private String responseResult;
    private String ip;
    private String location;
    private String browser;
    private String os;
    private Long duration;
    private String status;
    private String errorMsg;
    private LocalDateTime createTime;
}