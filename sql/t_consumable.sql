
CREATE TABLE t_consumable (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '耗材ID',
    consumable_name VARCHAR(100) NOT NULL COMMENT '耗材名称',
    consumable_code VARCHAR(50) DEFAULT NULL COMMENT '耗材编号',
    category_id BIGINT DEFAULT NULL COMMENT '分类ID',
    dept_id BIGINT DEFAULT NULL COMMENT '所属院系ID',
    specification VARCHAR(200) DEFAULT NULL COMMENT '规格型号',
    unit VARCHAR(20) DEFAULT NULL COMMENT '计量单位',
    stock_quantity INT DEFAULT 0 COMMENT '库存数量',
    warning_threshold INT DEFAULT 0 COMMENT '库存预警阈值',
    status CHAR(1) DEFAULT '0' COMMENT '状态（0正常 1缺货）',
    image_url VARCHAR(500) DEFAULT NULL COMMENT '耗材图片路径',
    manager_id BIGINT DEFAULT NULL COMMENT '负责人ID',
    create_by VARCHAR(64) DEFAULT '' COMMENT '创建者',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by VARCHAR(64) DEFAULT '' COMMENT '更新者',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实验耗材表';