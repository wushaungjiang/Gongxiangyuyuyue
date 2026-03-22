
CREATE TABLE t_equipment_damage (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '损耗ID',
    equipment_id BIGINT NOT NULL COMMENT '设备ID',
    equipment_name VARCHAR(100) DEFAULT NULL COMMENT '设备名称',
    reporter_id BIGINT NOT NULL COMMENT '上报人ID',
    reporter_name VARCHAR(50) DEFAULT NULL COMMENT '上报人姓名',
    damage_degree CHAR(1) DEFAULT '1' COMMENT '损坏程度（1轻微 2中度 3严重 4报废）',
    damage_desc VARCHAR(1000) DEFAULT NULL COMMENT '损耗描述',
    image_url VARCHAR(500) DEFAULT NULL COMMENT '损耗图片路径',
    status CHAR(1) DEFAULT '0' COMMENT '处理状态（0待处理 1已处理）',
    create_by VARCHAR(64) DEFAULT '' COMMENT '创建者',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by VARCHAR(64) DEFAULT '' COMMENT '更新者',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备损耗上报表';