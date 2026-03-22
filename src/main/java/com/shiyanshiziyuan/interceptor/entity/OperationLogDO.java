package com.shiyanshiziyuan.interceptor.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 操作日志实体类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "t_operation_log")
public class OperationLogDO extends BaseEntity {

    /**
     * 日志ID（继承自BaseEntity，无需重复定义）
     */

    /**
     * 操作用户ID
     */
    @Column(name = "user_id")
    private Long userId;

    /**
     * 操作用户名
     */
    @Column(name = "user_name", length = 50)
    private String userName;

    /**
     * 操作类型
     */
    @Column(name = "operation_type", length = 50)
    private String operationType;

    /**
     * 操作描述
     */
    @Column(name = "operation_desc", length = 200)
    private String operationDesc;

    /**
     * 请求方法
     */
    @Column(name = "request_method", length = 10)
    private String requestMethod;

    /**
     * 请求URL
     */
    @Column(name = "request_url", length = 200)
    private String requestUrl;

    /**
     * 请求参数
     */
    @Column(name = "request_params", columnDefinition = "TEXT")
    private String requestParams;

    /**
     * 响应结果
     */
    @Column(name = "response_result", columnDefinition = "TEXT")
    private String responseResult;

    /**
     * IP地址
     */
    @Column(name = "ip", length = 50)
    private String ip;

    /**
     * 操作状态（0成功 1失败）
     */
    @Column(name = "status", length = 1)
    private String status;

    /**
     * 错误信息
     */
    @Column(name = "error_msg", columnDefinition = "TEXT")
    private String errorMsg;

    /**
     * 执行时长（毫秒）
     */
    @Column(name = "execute_time")
    private Integer executeTime;
}