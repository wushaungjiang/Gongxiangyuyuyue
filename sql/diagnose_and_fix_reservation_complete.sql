-- ==========================================
-- 预约管理问题完整诊断和修复脚本
-- ==========================================
-- 问题：预约管理页面显示"暂无数据"
-- 执行步骤：
-- 1. 先执行诊断部分，查看问题
-- 2. 再执行修复部分，插入测试数据
-- ==========================================

USE lab_resource_db;

-- ==========================================
-- 第一部分：诊断
-- ==========================================

-- 1. 检查预约表是否存在
SELECT '========== 1. 检查预约表是否存在 ==========' as info;
SHOW TABLES LIKE 't_reservation';

-- 2. 检查预约表结构
SELECT '========== 2. 检查预约表结构 ==========' as info;
DESCRIBE t_reservation;

-- 3. 检查预约表数据
SELECT '========== 3. 检查预约表数据 ==========' as info;
SELECT COUNT(*) as total_count FROM t_reservation;

-- 4. 查看所有预约数据
SELECT '========== 4. 所有预约数据 ==========' as info;
SELECT 
    id, 
    user_id, 
    user_name, 
    resource_type, 
    resource_id, 
    resource_name,
    reservation_date,
    start_time, 
    end_time, 
    purpose, 
    status,
    create_time 
FROM t_reservation 
ORDER BY create_time DESC;

-- 5. 检查用户表数据
SELECT '========== 5. 检查用户表数据 ==========' as info;
SELECT id, user_name, real_name, status FROM t_user ORDER BY id;

-- 6. 检查用户角色关系
SELECT '========== 6. 检查用户角色关系 ==========' as info;
SELECT 
    u.id as user_id, 
    u.user_name, 
    u.real_name, 
    r.role_name,
    r.role_key
FROM t_user u
LEFT JOIN t_user_role ur ON u.id = ur.user_id
LEFT JOIN t_role r ON ur.role_id = r.id
ORDER BY u.id;

-- 7. 检查场地数据
SELECT '========== 7. 检查场地数据 ==========' as info;
SELECT id, room_name, status FROM t_lab_room LIMIT 5;

-- 8. 检查设备数据
SELECT '========== 8. 检查设备数据 ==========' as info;
SELECT id, equip_name, status FROM t_equipment LIMIT 5;

-- ==========================================
-- 第二部分：修复（如果需要）
-- ==========================================

-- 9. 如果预约表为空，插入测试数据
SELECT '========== 9. 插入测试数据 ==========' as info;

-- 先查看是否有用户数据
SET @student_id = (SELECT id FROM t_user WHERE user_name = 'student' OR user_name = '王小明' LIMIT 1);
SET @teacher_id = (SELECT id FROM t_user WHERE user_name = 'teacher' OR user_name = '张老师' LIMIT 1);
SET @admin_id = (SELECT id FROM t_user WHERE user_name = 'admin' LIMIT 1);

SELECT CONCAT('学生ID: ', IFNULL(@student_id, 'NULL')) as student_info;
SELECT CONCAT('教师ID: ', IFNULL(@teacher_id, 'NULL')) as teacher_info;
SELECT CONCAT('管理员ID: ', IFNULL(@admin_id, 'NULL')) as admin_info;

-- 如果没有找到用户，使用默认ID
SET @student_id = IFNULL(@student_id, 5);
SET @teacher_id = IFNULL(@teacher_id, 4);
SET @admin_id = IFNULL(@admin_id, 1);

-- 查看场地和设备ID
SET @lab_id = (SELECT id FROM t_lab_room LIMIT 1);
SET @equipment_id = (SELECT id FROM t_equipment LIMIT 1);

SELECT CONCAT('场地ID: ', IFNULL(@lab_id, 'NULL')) as lab_info;
SELECT CONCAT('设备ID: ', IFNULL(@equipment_id, 'NULL')) as equipment_info;

-- 如果没有场地和设备，设置默认ID
SET @lab_id = IFNULL(@lab_id, 1);
SET @equipment_id = IFNULL(@equipment_id, 1);

-- 删除旧的测试数据（如果存在）
DELETE FROM t_reservation WHERE id BETWEEN 100 AND 110;

-- 插入新的测试数据
INSERT INTO t_reservation (
    id, user_id, user_name, resource_type, resource_id, resource_name, 
    dept_id, reservation_date, start_time, end_time, purpose, status, 
    create_by, create_time, update_time
) VALUES
-- 学生的预约
(100, @student_id, '测试学生', '1', @lab_id, '测试实验室', 1, 
 CURDATE(), 
 DATE_ADD(NOW(), INTERVAL 1 DAY), 
 DATE_ADD(NOW(), INTERVAL 1 DAY + INTERVAL 2 HOUR), 
 '课程实验', '0', '测试学生', NOW(), NOW()),

(101, @student_id, '测试学生', '1', @lab_id, '测试实验室', 1, 
 DATE_ADD(CURDATE(), INTERVAL 2 DAY), 
 DATE_ADD(NOW(), INTERVAL 2 DAY), 
 DATE_ADD(NOW(), INTERVAL 2 DAY + INTERVAL 3 HOUR), 
 '网络实验', '1', '测试学生', NOW(), NOW()),

(102, @student_id, '测试学生', '2', @equipment_id, '测试设备', 1, 
 CURDATE(), 
 DATE_ADD(NOW(), INTERVAL 1 DAY), 
 DATE_ADD(NOW(), INTERVAL 1 DAY + INTERVAL 4 HOUR), 
 '编程练习', '0', '测试学生', NOW(), NOW()),

-- 教师的预约
(103, @teacher_id, '测试教师', '1', @lab_id, '测试实验室', 1, 
 DATE_ADD(CURDATE(), INTERVAL 3 DAY), 
 DATE_ADD(NOW(), INTERVAL 3 DAY), 
 DATE_ADD(NOW(), INTERVAL 3 DAY + INTERVAL 2 HOUR), 
 '教学使用', '1', '测试教师', NOW(), NOW()),

(104, @teacher_id, '测试教师', '2', @equipment_id, '测试设备', 1, 
 DATE_ADD(CURDATE(), INTERVAL 4 DAY), 
 DATE_ADD(NOW(), INTERVAL 4 DAY), 
 DATE_ADD(NOW(), INTERVAL 4 DAY + INTERVAL 2 HOUR), 
 '教学演示', '0', '测试教师', NOW(), NOW()),

-- 管理员的预约
(105, @admin_id, '管理员', '1', @lab_id, '测试实验室', 1, 
 DATE_ADD(CURDATE(), INTERVAL 5 DAY), 
 DATE_ADD(NOW(), INTERVAL 5 DAY), 
 DATE_ADD(NOW(), INTERVAL 5 DAY + INTERVAL 2 HOUR), 
 '管理测试', '1', '管理员', NOW(), NOW());

-- 10. 验证插入结果
SELECT '========== 10. 验证插入后的预约数据 ==========' as info;
SELECT 
    id, 
    user_id, 
    user_name, 
    resource_type, 
    CASE resource_type 
        WHEN '1' THEN '场地' 
        WHEN '2' THEN '设备' 
        ELSE '未知' 
    END as resource_type_name,
    resource_id, 
    resource_name,
    reservation_date,
    start_time, 
    end_time, 
    purpose, 
    CASE status 
        WHEN '0' THEN '待审批' 
        WHEN '1' THEN '已通过' 
        WHEN '2' THEN '已驳回' 
        WHEN '3' THEN '已取消' 
        WHEN '4' THEN '已完成' 
        ELSE '未知' 
    END as status_name,
    create_time 
FROM t_reservation 
WHERE id >= 100
ORDER BY create_time DESC;

-- 11. 统计各用户的预约数量
SELECT '========== 11. 各用户预约统计 ==========' as info;
SELECT 
    user_id,
    user_name,
    COUNT(*) as total_count,
    SUM(CASE WHEN status = '0' THEN 1 ELSE 0 END) as pending_count,
    SUM(CASE WHEN status = '1' THEN 1 ELSE 0 END) as approved_count,
    SUM(CASE WHEN resource_type = '1' THEN 1 ELSE 0 END) as lab_count,
    SUM(CASE WHEN resource_type = '2' THEN 1 ELSE 0 END) as equipment_count
FROM t_reservation
GROUP BY user_id, user_name;

-- 12. 最终确认
SELECT '========== 诊断和修复完成 ==========' as info;
SELECT '请检查以下内容：' as note
UNION ALL
SELECT '1. 前端是否正确调用 /api/reservations/my 接口' as note
UNION ALL
SELECT '2. JWT Token 是否正确传递用户ID' as note
UNION ALL
SELECT '3. 浏览器控制台是否有错误信息' as note
UNION ALL
SELECT '4. 后端日志是否显示查询用户ID' as note
UNION ALL
SELECT '5. 确认登录用户ID是否与测试数据的user_id匹配' as note;