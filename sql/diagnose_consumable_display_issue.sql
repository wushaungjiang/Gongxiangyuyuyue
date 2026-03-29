-- =====================================================
-- 耗材预约显示问题诊断脚本
-- 问题：前端显示"暂无数据"，但数据库中有数据
-- =====================================================

-- 1. 检查数据库中的耗材预约数据
SELECT '========== 1. 检查耗材预约数据 ==========' AS step;
SELECT 
    id, 
    user_id, 
    consumable_id,
    consumable_name, 
    quantity, 
    status,
    del_flag,
    create_time,
    update_time
FROM t_consumable_reservation 
ORDER BY create_time DESC;

-- 2. 检查用户ID=4的数据（测试数据）
SELECT '========== 2. 检查用户ID=4的耗材预约 ==========' AS step;
SELECT 
    cr.id, 
    cr.user_id, 
    u.user_name,
    u.real_name,
    cr.consumable_id,
    cr.consumable_name, 
    cr.quantity, 
    cr.status,
    CASE cr.status
        WHEN '0' THEN '待审批'
        WHEN '1' THEN '已通过'
        WHEN '2' THEN '已驳回'
        ELSE '未知'
    END AS status_text,
    cr.del_flag,
    cr.create_time
FROM t_consumable_reservation cr
LEFT JOIN t_user u ON cr.user_id = u.id
WHERE cr.user_id = 4
ORDER BY cr.create_time DESC;

-- 3. 检查用户表数据
SELECT '========== 3. 检查用户表数据 ==========' AS step;
SELECT 
    id, 
    user_name, 
    real_name, 
    status,
    del_flag
FROM t_user 
WHERE id = 4;

-- 4. 检查用户角色关联
SELECT '========== 4. 检查用户角色关联 ==========' AS step;
SELECT 
    u.id AS user_id,
    u.user_name,
    u.real_name,
    ur.role_id,
    r.role_key,
    r.role_name
FROM t_user u
LEFT JOIN t_user_role ur ON u.id = ur.user_id
LEFT JOIN t_role r ON ur.role_id = r.id
WHERE u.id = 4;

-- 5. 检查耗材表数据
SELECT '========== 5. 检查耗材表数据 ==========' AS step;
SELECT 
    id, 
    consumable_name, 
    specification,
    unit,
    stock,
    status,
    del_flag
FROM t_consumable
WHERE id IN (1, 2, 3);

-- 6. 模拟后端查询（不带过滤条件）
SELECT '========== 6. 模拟后端查询（user_id=4） ==========' AS step;
SELECT 
    cr.id,
    cr.user_id,
    cr.consumable_id,
    cr.consumable_name,
    cr.quantity,
    cr.status,
    cr.del_flag,
    cr.create_time,
    cr.update_time
FROM t_consumable_reservation cr
WHERE cr.user_id = 4
ORDER BY cr.create_time DESC
LIMIT 10;

-- 7. 检查是否有del_flag过滤问题
SELECT '========== 7. 检查del_flag过滤 ==========' AS step;
SELECT 
    '总记录数' AS type,
    COUNT(*) AS count
FROM t_consumable_reservation
UNION ALL
SELECT 
    '未删除记录数' AS type,
    COUNT(*) AS count
FROM t_consumable_reservation
WHERE del_flag = '0' OR del_flag IS NULL
UNION ALL
SELECT 
    '用户ID=4的记录数' AS type,
    COUNT(*) AS count
FROM t_consumable_reservation
WHERE user_id = 4
UNION ALL
SELECT 
    '用户ID=4且未删除的记录数' AS type,
    COUNT(*) AS count
FROM t_consumable_reservation
WHERE user_id = 4 AND (del_flag = '0' OR del_flag IS NULL);

-- 8. 检查表结构
SELECT '========== 8. 检查表结构 ==========' AS step;
DESC t_consumable_reservation;

-- 9. 检查前端API调用参数
SELECT '========== 9. 前端API调用说明 ==========' AS step;
SELECT '前端调用: GET /api/consumable-reservation/my' AS api_endpoint;
SELECT '参数: pageNum=1, pageSize=10, status可选' AS params;
SELECT '后端会从JWT Token中获取当前用户ID' AS auth_note;

-- 10. 检查JWT Token中的用户ID
SELECT '========== 10. 检查当前登录用户 ==========' AS step;
SELECT '请在前端浏览器控制台执行以下代码获取用户ID:' AS instruction;
SELECT 'localStorage.getItem("user") 或查看Vuex/Pinia中的用户信息' AS code;
SELECT '确保JWT Token中的用户ID与数据库中的user_id匹配' AS note;

-- 11. 检查数据插入时间
SELECT '========== 11. 检查数据插入时间 ==========' AS step;
SELECT 
    id,
    consumable_name,
    create_time,
    TIMESTAMPDIFF(MINUTE, create_time, NOW()) AS minutes_ago,
    CASE 
        WHEN TIMESTAMPDIFF(MINUTE, create_time, NOW()) < 60 THEN '刚刚'
        WHEN TIMESTAMPDIFF(HOUR, create_time, NOW()) < 24 THEN CONCAT(TIMESTAMPDIFF(HOUR, create_time, NOW()), '小时前')
        ELSE CONCAT(TIMESTAMPDIFF(DAY, create_time, NOW()), '天前')
    END AS time_text
FROM t_consumable_reservation
ORDER BY create_time DESC;

-- 12. 诊断建议
SELECT '========== 诊断建议 ==========' AS step;
SELECT '1. 检查前端浏览器控制台是否有API调用错误' AS suggestion1;
SELECT '2. 检查Network面板，查看API返回的数据结构' AS suggestion2;
SELECT '3. 确认当前登录用户ID是否为4（测试数据所属用户）' AS suggestion3;
SELECT '4. 检查后端日志，查看SQL查询语句是否正确执行' AS suggestion4;
SELECT '5. 检查JWT Token是否有效，用户认证是否通过' AS suggestion5;
SELECT '6. 确认前端是否正确处理了API响应数据' AS suggestion6;

-- 13. 快速修复：如果数据有问题，重新插入测试数据
-- 注意：只有在确认数据有问题时才执行以下语句
-- DELETE FROM t_consumable_reservation WHERE user_id = 4;
-- 然后重新执行之前的插入脚本

SELECT '========== 诊断完成 ==========' AS step;
SELECT '如果以上检查都正常，请检查：' AS note;
SELECT '1. 前端是否正确调用了API' AS check1;
SELECT '2. 后端是否正确返回了数据' AS check2;
SELECT '3. 前端是否正确解析了返回数据' AS check3;