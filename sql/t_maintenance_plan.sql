
CREATE TABLE t_maintenance_plan (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '计划ID',
    resource_type CHAR(1) NOT NULL COMMENT '资源类型（1场地 2设备）',
    resource_id BIGINT NOT NULL COMMENT '资源ID',
    resource_name VARCHAR(100) DEFAULT NULL COMMENT '资源名称',
    plan_name VARCHAR(100) NOT NULL COMMENT '计划名称',
    plan_time DATETIME NOT NULL COMMENT '计划维护时间',
    scope VARCHAR(500) DEFAULT NULL COMMENT '维护范围',
    content VARCHAR(1000) DEFAULT NULL COMMENT '维护内容',
    executor_id BIGINT DEFAULT NULL COMMENT '执行人ID',
    executor_name VARCHAR(50) DEFAULT NULL COMMENT '执行人姓名',
    status CHAR(1) DEFAULT '0' COMMENT '状态（0待执行 1执行中 2已完成 3已取消）',
    create_by VARCHAR(64) DEFAULT '' COMMENT '创建者',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by VARCHAR(64) DEFAULT '' COMMENT '更新者',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备维护计划表';