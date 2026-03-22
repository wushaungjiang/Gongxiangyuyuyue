
CREATE TABLE t_operation_log (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    title VARCHAR(50) DEFAULT '' COMMENT '模块标题',
    business_type INT DEFAULT 0 COMMENT '业务类型（0其它 1新增 2修改 3删除）',
    method VARCHAR(200) DEFAULT '' COMMENT '方法名称',
    request_method VARCHAR(10) DEFAULT '' COMMENT '请求方式',
    operator_name VARCHAR(50) DEFAULT '' COMMENT '操作人员',
    operator_id BIGINT DEFAULT NULL COMMENT '操作人ID',
    url VARCHAR(255) DEFAULT '' COMMENT '请求URL',
    ip VARCHAR(128) DEFAULT '' COMMENT '主机地址',
    request_param TEXT COMMENT '请求参数',
    response_result TEXT COMMENT '返回结果',
    status INT DEFAULT 0 COMMENT '操作状态（0正常 1异常）',
    error_msg VARCHAR(2000) DEFAULT '' COMMENT '错误消息',
    cost_time BIGINT DEFAULT 0 COMMENT '消耗时间(毫秒)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志记录表';