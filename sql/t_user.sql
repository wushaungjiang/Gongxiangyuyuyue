CREATE TABLE t_user (
                        id BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
                        user_name VARCHAR(50) NOT NULL COMMENT '账号（学号/工号）',
                        real_name VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
                        password VARCHAR(200) NOT NULL COMMENT '密码（加密存储）',
                        gender CHAR(1) DEFAULT '0' COMMENT '性别（0男 1女 2未知）',
                        phone VARCHAR(20) DEFAULT NULL COMMENT '手机号码',
                        email VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
                        dept_id BIGINT DEFAULT NULL COMMENT '院系ID',
                        status CHAR(1) DEFAULT '0' COMMENT '帐号状态（0正常 1停用）',
                        avatar VARCHAR(255) DEFAULT NULL COMMENT '头像路径',
                        create_by VARCHAR(64) DEFAULT '' COMMENT '创建者',
                        create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                        update_by VARCHAR(64) DEFAULT '' COMMENT '更新者',
                        update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                        remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
                        PRIMARY KEY (id),
                        UNIQUE KEY uk_user_name (user_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';t_user