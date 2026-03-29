-- ========================================
-- 完整测试数据初始化脚本
-- ========================================
-- 执行前请确保已创建相关表结构
-- 本脚本包含：院系、用户、场地、设备、预约数据

-- ========================================
-- 1. 插入院系数据
-- ========================================
INSERT INTO t_department (id, dept_name, leader, phone, create_by, create_time, update_by, update_time) VALUES
(1, '计算机学院', '张院长', '010-12345678', 'admin', NOW(), 'admin', NOW()),
(2, '物理学院', '李院长', '010-23456789', 'admin', NOW(), 'admin', NOW()),
(3, '化学学院', '王院长', '010-34567890', 'admin', NOW(), 'admin', NOW())
ON DUPLICATE KEY UPDATE dept_name = VALUES(dept_name);

-- ========================================
-- 2. 插入用户数据（密码为 123456 的加密值）
-- ========================================
INSERT INTO t_user (id, user_name, real_name, password, gender, phone, email, dept_id, status, create_by, create_time, update_by, update_time) VALUES
(1, 'admin', '系统管理员', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '13800000001', 'admin@example.com', 1, '0', 'admin', NOW(), 'admin', NOW()),
(2, 'teacher001', '张老师', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '13800000002', 'teacher001@example.com', 1, '0', 'admin', NOW(), 'admin', NOW()),
(3, 'student001', '李同学', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '1', '13800000003', 'student001@example.com', 1, '0', 'admin', NOW(), 'admin', NOW()),
(4, 'teacher002', '王老师', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '13800000004', 'teacher002@example.com', 2, '0', 'admin', NOW(), 'admin', NOW()),
(5, 'student002', '赵同学', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '13800000005', 'student002@example.com', 2, '0', 'admin', NOW(), 'admin', NOW())
ON DUPLICATE KEY UPDATE real_name = VALUES(real_name);

-- ========================================
-- 3. 插入场地数据
-- ========================================
INSERT INTO t_lab_room (id, room_name, room_code, category_id, dept_id, location, area, capacity, status, is_cross_dept, manager_id, create_by, create_time, update_by, update_time, remark) VALUES
(1, '计算机实验室A101', 'LAB-CS-A101', NULL, 1, '教学楼A栋1层', 120.00, 50, '0', '1', 2, 'admin', NOW(), 'admin', NOW(), '配备50台高性能计算机'),
(2, '计算机实验室A102', 'LAB-CS-A102', NULL, 1, '教学楼A栋1层', 100.00, 40, '0', '1', 2, 'admin', NOW(), 'admin', NOW(), '配备40台计算机'),
(3, '网络实验室B201', 'LAB-NET-B201', NULL, 1, '教学楼B栋2层', 80.00, 30, '0', '0', 2, 'admin', NOW(), 'admin', NOW(), '网络实验专用'),
(4, '物理实验室C101', 'LAB-PHY-C101', NULL, 2, '实验楼C栋1层', 150.00, 40, '0', '1', 4, 'admin', NOW(), 'admin', NOW(), '物理实验专用'),
(5, '化学实验室D101', 'LAB-CHEM-D101', NULL, 3, '实验楼D栋1层', 200.00, 35, '0', '1', 4, 'admin', NOW(), 'admin', NOW(), '化学实验专用')
ON DUPLICATE KEY UPDATE room_name = VALUES(room_name);

-- ========================================
-- 4. 插入设备数据
-- ========================================
INSERT INTO t_equipment (id, equip_name, equip_code, category_id, dept_id, model, brand, purchase_date, price, status, is_cross_dept, manager_id, create_by, create_time, update_by, update_time, remark) VALUES
(1, '高性能服务器', 'EQ-SVR-001', NULL, 1, 'PowerEdge R750', 'Dell', '2024-01-15', 50000.00, '0', '1', 2, 'admin', NOW(), 'admin', NOW(), '用于大数据处理'),
(2, '网络交换机', 'EQ-SW-001', NULL, 1, 'S5720-56C-PWR-SI', '华为', '2024-02-20', 15000.00, '0', '0', 2, 'admin', NOW(), 'admin', NOW(), '核心交换机'),
(3, '示波器', 'EQ-OSC-001', NULL, 2, 'TBS1102B', 'Tektronix', '2023-09-10', 8000.00, '0', '1', 4, 'admin', NOW(), 'admin', NOW(), '双通道示波器'),
(4, '光谱仪', 'EQ-SPEC-001', NULL, 2, 'Ocean Optics USB2000+', 'Ocean Optics', '2023-11-05', 25000.00, '0', '1', 4, 'admin', NOW(), 'admin', NOW(), '光谱分析设备'),
(5, '离心机', 'EQ-CEN-001', NULL, 3, 'Sorvall ST 16R', 'Thermo Fisher', '2024-03-01', 35000.00, '0', '1', 4, 'admin', NOW(), 'admin', NOW(), '高速离心机'),
(6, '显微镜', 'EQ-MIC-001', NULL, 3, 'CX23', 'Olympus', '2023-08-20', 12000.00, '0', '1', 4, 'admin', NOW(), 'admin', NOW(), '生物显微镜')
ON DUPLICATE KEY UPDATE equip_name = VALUES(equip_name);

-- ========================================
-- 5. 插入预约数据（场地预约和设备预约）
-- ========================================
-- 清空现有预约数据（可选，谨慎使用）
-- TRUNCATE TABLE t_reservation;

-- 场地预约数据
INSERT INTO t_reservation (reservation_no, user_id, user_name, resource_type, resource_id, resource_name, lab_room_id, lab_room_name, reservation_date, start_time, end_time, quantity, purpose, status, create_by, create_time, update_by, update_time, dept_id, del_flag) VALUES
('R202603260001', 2, '张老师', '1', 1, '计算机实验室A101', 1, '计算机实验室A101', DATE(NOW()), DATE_ADD(DATE_ADD(NOW(), INTERVAL 1 DAY), INTERVAL 9 HOUR), DATE_ADD(DATE_ADD(NOW(), INTERVAL 1 DAY), INTERVAL 11 HOUR), 1.00, '计算机程序设计课程实验', '0', 'admin', NOW(), 'admin', NOW(), 1, '0'),
('R202603260002', 3, '李同学', '1', 2, '计算机实验室A102', 2, '计算机实验室A102', DATE(NOW()), DATE_ADD(DATE_ADD(NOW(), INTERVAL 1 DAY), INTERVAL 14 HOUR), DATE_ADD(DATE_ADD(NOW(), INTERVAL 1 DAY), INTERVAL 16 HOUR), 1.00, '毕业设计项目开发', '1', 'admin', NOW(), 'admin', NOW(), 1, '0'),
('R202603260003', 4, '王老师', '1', 4, '物理实验室C101', 4, '物理实验室C101', DATE(NOW()), DATE_ADD(DATE_ADD(NOW(), INTERVAL 2 DAY), INTERVAL 9 HOUR), DATE_ADD(DATE_ADD(NOW(), INTERVAL 2 DAY), INTERVAL 12 HOUR), 1.00, '物理实验课程', '0', 'admin', NOW(), 'admin', NOW(), 2, '0'),
('R202603260004', 5, '赵同学', '1', 3, '网络实验室B201', 3, '网络实验室B201', DATE(NOW()), DATE_ADD(DATE_ADD(NOW(), INTERVAL 3 DAY), INTERVAL 14 HOUR), DATE_ADD(DATE_ADD(NOW(), INTERVAL 3 DAY), INTERVAL 17 HOUR), 1.00, '网络配置实验', '1', 'admin', NOW(), 'admin', NOW(), 2, '0'),
('R202603260005', 2, '张老师', '1', 1, '计算机实验室A101', 1, '计算机实验室A101', DATE(NOW()), DATE_ADD(DATE_ADD(NOW(), INTERVAL 4 DAY), INTERVAL 9 HOUR), DATE_ADD(DATE_ADD(NOW(), INTERVAL 4 DAY), INTERVAL 11 HOUR), 1.00, '数据库课程实验', '4', 'admin', NOW(), 'admin', NOW(), 1, '0');

-- 设备预约数据
INSERT INTO t_reservation (reservation_no, user_id, user_name, resource_type, resource_id, resource_name, lab_room_id, lab_room_name, reservation_date, start_time, end_time, quantity, purpose, status, create_by, create_time, update_by, update_time, dept_id, del_flag) VALUES
('R202603260006', 3, '李同学', '2', 1, '高性能服务器', NULL, NULL, DATE(NOW()), DATE_ADD(DATE_ADD(NOW(), INTERVAL 1 DAY), INTERVAL 10 HOUR), DATE_ADD(DATE_ADD(NOW(), INTERVAL 1 DAY), INTERVAL 18 HOUR), 1.00, '大数据分析项目', '0', 'admin', NOW(), 'admin', NOW(), 1, '0'),
('R202603260007', 4, '王老师', '2', 3, '示波器', NULL, NULL, DATE(NOW()), DATE_ADD(DATE_ADD(NOW(), INTERVAL 2 DAY), INTERVAL 9 HOUR), DATE_ADD(DATE_ADD(NOW(), INTERVAL 2 DAY), INTERVAL 12 HOUR), 1.00, '电子电路实验', '1', 'admin', NOW(), 'admin', NOW(), 2, '0'),
('R202603260008', 5, '赵同学', '2', 4, '光谱仪', NULL, NULL, DATE(NOW()), DATE_ADD(DATE_ADD(NOW(), INTERVAL 3 DAY), INTERVAL 14 HOUR), DATE_ADD(DATE_ADD(NOW(), INTERVAL 3 DAY), INTERVAL 17 HOUR), 1.00, '光谱分析实验', '0', 'admin', NOW(), 'admin', NOW(), 2, '0'),
('R202603260009', 2, '张老师', '2', 2, '网络交换机', NULL, NULL, DATE(NOW()), DATE_ADD(DATE_ADD(NOW(), INTERVAL 4 DAY), INTERVAL 9 HOUR), DATE_ADD(DATE_ADD(NOW(), INTERVAL 4 DAY), INTERVAL 11 HOUR), 1.00, '网络教学演示', '4', 'admin', NOW(), 'admin', NOW(), 1, '0'),
('R202603260010', 4, '王老师', '2', 5, '离心机', NULL, NULL, DATE(NOW()), DATE_ADD(DATE_ADD(NOW(), INTERVAL 5 DAY), INTERVAL 10 HOUR), DATE_ADD(DATE_ADD(NOW(), INTERVAL 5 DAY), INTERVAL 12 HOUR), 1.00, '生物样本处理', '1', 'admin', NOW(), 'admin', NOW(), 3, '0');

-- ========================================
-- 6. 验证插入结果
-- ========================================
SELECT '========== 院系数据 ==========' AS info;
SELECT * FROM t_department;

SELECT '========== 用户数据 ==========' AS info;
SELECT id, user_name, real_name, phone, dept_id, status FROM t_user;

SELECT '========== 场地数据 ==========' AS info;
SELECT id, room_name, room_code, location, capacity, status, dept_id FROM t_lab_room;

SELECT '========== 设备数据 ==========' AS info;
SELECT id, equip_name, equip_code, model, brand, status, dept_id FROM t_equipment;

SELECT '========== 预约数据统计 ==========' AS info;
SELECT 
    resource_type,
    CASE resource_type
        WHEN '1' THEN '场地预约'
        WHEN '2' THEN '设备预约'
        ELSE '其他'
    END AS type_name,
    COUNT(*) AS total_count,
    SUM(CASE WHEN status = '0' THEN 1 ELSE 0 END) AS pending_count,
    SUM(CASE WHEN status = '1' THEN 1 ELSE 0 END) AS approved_count,
    SUM(CASE WHEN status = '4' THEN 1 ELSE 0 END) AS completed_count
FROM t_reservation
WHERE del_flag = '0' OR del_flag IS NULL
GROUP BY resource_type;

SELECT '========== 预约数据详情 ==========' AS info;
SELECT 
    id,
    reservation_no,
    user_name,
    CASE resource_type
        WHEN '1' THEN '场地'
        WHEN '2' THEN '设备'
        ELSE '其他'
    END AS resource_type_name,
    resource_name,
    reservation_date,
    DATE_FORMAT(start_time, '%Y-%m-%d %H:%i') AS start_time,
    DATE_FORMAT(end_time, '%Y-%m-%d %H:%i') AS end_time,
    CASE status
        WHEN '0' THEN '待审批'
        WHEN '1' THEN '已通过'
        WHEN '2' THEN '已驳回'
        WHEN '3' THEN '已取消'
        WHEN '4' THEN '已完成'
        WHEN '5' THEN '已超时'
        ELSE '未知'
    END AS status_name,
    create_time
FROM t_reservation
WHERE del_flag = '0' OR del_flag IS NULL
ORDER BY create_time DESC;