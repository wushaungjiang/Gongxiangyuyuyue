
CREATE TABLE t_approval_record (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '审批ID',
    reservation_id BIGINT NOT NULL COMMENT '预约申请ID',
    approver_id BIGINT NOT NULL COMMENT '审批人ID',
    approver_name VARCHAR(50) DEFAULT NULL COMMENT '审批人姓名',
    approval_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '审批时间',
    status CHAR(1) NOT NULL COMMENT '审批结果（1通过 2驳回）',
    comment VARCHAR(500) DEFAULT NULL COMMENT '审批批注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_reservation_id (reservation_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约审批记录表';