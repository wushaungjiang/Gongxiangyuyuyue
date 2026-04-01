# 数据库初始化指南

## 概述

本文档提供了共享预约管理系统的数据库初始化步骤。

## 前置条件

- MySQL 5.7+ 或 MySQL 8.0+
- 已创建数据库：`gongxiangyuyuyue`

## 初始化步骤

### 1. 创建数据库

```sql
CREATE DATABASE IF NOT EXISTS `gongxiangyuyuyue` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
```

### 2. 执行表结构脚本

按顺序执行以下 SQL 文件：

```bash
# 1. 创建基础表结构
mysql -u root -p gongxiangyuyuyue < sql/init_tables.sql

# 2. 执行表结构扩展（Flyway 迁移脚本）
mysql -u root -p gongxiangyuyuyue < src/main/resources/db/migration/V2__extend_tables.sql
```

### 3. 导入初始数据

```bash
# 导入初始数据（包含管理员账号、角色、权限等）
mysql -u root -p gongxiangyuyuyue < sql/init_data.sql
```

## 默认账号信息

系统初始化后，会创建以下默认账号：

| 账号 | 密码 | 角色 | 说明 |
|------|------|------|------|
| admin | 123456 | 超级管理员 | 拥有所有权限 |
| teacher001 | 123456 | 教师 | 教师角色 |
| student001 | 123456 | 学生 | 学生角色 |

## 密码说明

- 所有默认账号的密码均为：`123456`
- 密码使用 BCrypt 算法加密存储
- BCrypt 哈希值：`$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.rsQ5pPjZ5yVlWK5WAe`

## 验证初始化

执行以下 SQL 验证数据是否导入成功：

```sql
-- 查看用户数量
SELECT COUNT(*) FROM t_user;

-- 查看角色数量
SELECT COUNT(*) FROM t_role;

-- 查看管理员账号
SELECT * FROM t_user WHERE user_name = 'admin';
```

## 常见问题

### 1. 登录失败：账号或密码错误

**原因**：数据库中用户数据未正确导入，或密码哈希值不正确。

**解决方案**：
1. 检查数据库中是否存在用户数据
2. 确认密码哈希值是否为完整的 60 个字符
3. 重新执行 `init_data.sql` 脚本

### 2. 登录失败：账号已被停用

**原因**：用户的 `status` 字段值为 `'1'`（停用状态）。

**解决方案**：
```sql
-- 将用户状态改为正常
UPDATE t_user SET status = '0' WHERE user_name = 'admin';
```

### 3. 401 Unauthorized 错误

**原因**：
1. 登录接口未被正确放行
2. JWT 过滤器配置错误
3. 密码验证失败

**解决方案**：
1. 检查 `SecurityConfig.java` 和 `JwtAuthenticationFilter.java` 中的白名单配置
2. 确认登录接口路径为 `/api/users/login`
3. 检查数据库中用户密码哈希值是否正确

## 注意事项

1. **生产环境安全**：在生产环境中，请务必修改默认密码
2. **数据备份**：在执行初始化脚本前，请备份现有数据
3. **字符集**：确保数据库和表的字符集为 `utf8mb4`，以支持中文和特殊字符

## 相关文件

- `sql/init_tables.sql` - 表结构定义
- `sql/init_data.sql` - 初始数据
- `src/main/resources/db/migration/V2__extend_tables.sql` - 表结构扩展
- `sql/init_admin.sql` - 管理员账号初始化
