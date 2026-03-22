
CREATE TABLE t_consumable_usage (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '领用ID',
    consumable_id BIGINT NOT NULL COMMENT '耗材ID',
    consumable_name VARCHAR(100) DEFAULT NULL COMMENT '耗材名称',
    user_id BIGINT NOT NULL COMMENT '领用人ID',
    user_name VARCHAR(50) DEFAULT NULL COMMENT '领用人姓名',
    quantity INT NOT NULL COMMENT '领用数量',
    usage_purpose VARCHAR(500) DEFAULT NULL COMMENT '领用用途',
    usage_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '领用时间',
    create_by VARCHAR(64) DEFAULT '' COMMENT '创建者',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='耗材领用登记表';