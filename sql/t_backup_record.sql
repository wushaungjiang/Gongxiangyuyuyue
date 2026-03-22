
CREATE TABLE t_backup_record (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '备份ID',
    backup_name VARCHAR(100) NOT NULL COMMENT '备份名称',
    backup_path VARCHAR(500) NOT NULL COMMENT '备份路径',
    backup_size BIGINT DEFAULT 0 COMMENT '备份大小(字节)',
    backup_type CHAR(1) DEFAULT '0' COMMENT '备份类型（0手动 1自动）',
    status CHAR(1) DEFAULT '0' COMMENT '状态（0成功 1失败）',
    create_by VARCHAR(64) DEFAULT '' COMMENT '创建者',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据备份记录表';