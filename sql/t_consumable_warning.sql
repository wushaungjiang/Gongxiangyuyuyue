
CREATE TABLE t_consumable_warning (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '预警ID',
    consumable_id BIGINT NOT NULL COMMENT '耗材ID',
    consumable_name VARCHAR(100) DEFAULT NULL COMMENT '耗材名称',
    current_stock INT DEFAULT 0 COMMENT '当前库存',
    threshold INT DEFAULT 0 COMMENT '预警阈值',
    warning_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '预警时间',
    status CHAR(1) DEFAULT '0' COMMENT '处理状态（0未处理 1已处理）',
    create_by VARCHAR(64) DEFAULT '' COMMENT '创建者',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='耗材库存预警记录表';