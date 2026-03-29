# 预约管理模块无数据问题排查指南

## 问题描述
预约管理模块显示"暂无数据"

## 排查步骤

### 第一步：检查数据库中是否有预约数据

执行诊断脚本：
```bash
mysql -u用户名 -p数据库名 < sql/diagnose_reservation_data.sql
```

或手动执行以下SQL：
```sql
-- 查看预约表数据
SELECT COUNT(*) FROM t_reservation;

-- 查看最近的预约记录
SELECT * FROM t_reservation ORDER BY create_time DESC LIMIT 10;
```

**如果数据为空**，执行第二步插入测试数据。

### 第二步：插入测试数据

1. 先查询实际的用户ID和资源ID：
```sql
SELECT id, user_name FROM t_user WHERE status = '1' LIMIT 5;
SELECT id, room_name FROM t_lab_room WHERE status = '1' LIMIT 5;
SELECT id, equip_name FROM t_equipment WHERE status = '1' LIMIT 5;
```

2. 修改 `sql/insert_test_reservation_data.sql` 中的ID值

3. 执行插入脚本：
```bash
mysql -u用户名 -p数据库名 < sql/insert_test_reservation_data.sql
```

### 第三步：检查用户ID获取是否正常

1. 启动后端服务

2. 调用调试接口（需要先登录获取Token）：
```bash
curl -X GET "http://localhost:8080/api/reservations/debug/user-info" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

3. 查看返回结果：
```json
{
  "code": 200,
  "data": {
    "userId": 1,
    "username": "admin",
    "isAuthenticated": true
  }
}
```

**如果 userId 为 null**，说明Token解析有问题，检查：
- 前端是否正确传递Token
- JWT配置是否正确
- 用户表中的ID字段是否正确

### 第四步：检查前端请求

1. 打开浏览器开发者工具（F12）

2. 切换到 Network 标签

3. 刷新预约管理页面

4. 查看请求：
   - 请求URL：`/api/reservations/my`
   - 请求方法：GET
   - 请求头：是否包含 `Authorization: Bearer TOKEN`

5. 查看响应：
   - 状态码：200
   - 响应体中的 `data.list` 是否有数据

### 第五步：查看后端日志

启动后端服务后，查看控制台日志，关注以下信息：

```
【预约查询】开始查询我的预约列表
【预约查询】用户ID：1，用户名：admin
【预约查询】请求参数 - 页码：1，每页大小：10，资源类型：null，状态：null
【Service层】查询条件：仅用户ID
【Service层】查询结果：总数 = 3，当前页数据量 = 3
【预约查询】查询完成，总数：3，当前页数据量：3
```

**关键日志点**：
- 用户ID是否为null
- 查询结果总数是否为0
- 是否有异常堆栈信息

### 第六步：检查前端代码

查看前端是否正确处理了响应数据：
- 文件：`frontend/src/views/my-reservations/index.vue`
- 检查 `tableData` 是否正确赋值
- 检查 `total` 是否正确设置

## 常见问题及解决方案

### 问题1：用户ID为null

**原因**：Token未正确传递或解析失败

**解决方案**：
1. 检查前端是否在请求头中携带Token
2. 检查JWT配置是否正确
3. 检查 `JwtAuthenticationFilter` 是否正确设置用户信息到SecurityContext

### 问题2：查询结果为空但数据库有数据

**原因**：用户ID不匹配

**解决方案**：
1. 查询数据库中预约数据的 `user_id`
2. 对比当前登录用户的ID
3. 如果不匹配，使用正确的用户ID插入测试数据

### 问题3：前端显示"暂无数据"但接口返回有数据

**原因**：前端数据处理问题

**解决方案**：
1. 检查前端代码中的数据赋值逻辑
2. 检查响应数据结构是否匹配
3. 检查是否有前端报错

## 已添加的调试功能

### 1. 增强日志
- Controller层：添加了详细的请求参数和结果日志
- Service层：添加了查询条件和结果日志

### 2. 调试接口
- 接口：`GET /api/reservations/debug/user-info`
- 功能：返回当前登录用户的ID、用户名和认证状态

### 3. 诊断脚本
- 文件：`sql/diagnose_reservation_data.sql`
- 功能：检查表结构、数据统计、用户和资源信息

### 4. 测试数据脚本
- 文件：`sql/insert_test_reservation_data.sql`
- 功能：插入测试预约数据

## 下一步操作建议

1. **立即执行**：运行诊断脚本查看数据库状态
2. **如果数据为空**：插入测试数据
3. **如果数据存在**：调用调试接口验证用户ID
4. **查看日志**：启动服务并查看控制台输出
5. **检查前端**：使用浏览器开发者工具查看网络请求

## 联系支持

如果以上步骤都无法解决问题，请提供：
1. 诊断脚本的执行结果
2. 调试接口的返回结果
3. 后端日志输出
4. 前端网络请求截图