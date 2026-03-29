# 完整修复方案

## 问题诊断

根据错误信息和代码分析，系统存在以下问题：

### 1. 数据库表结构问题

#### 耗材表 (t_consumable)
**错误信息：**
- `[42S22][1054] Unknown column 'resource_type' in 'where clause'`
- `[42S22][1054] Unknown column 'total_stock' in 't_consumable'`
- `[42S22][1054] Unknown column 'name' in 'field list'`

**问题原因：**
- 代码中查询使用了 `consumable_name` 字段，但数据库中使用的是 `name`
- 代码中使用 `stock_quantity`，但数据库中可能是 `total_stock`
- 字段不匹配导致查询失败

#### 预约表 (t_reservation)
**错误信息：**
- `[42S22][1054] Unknown column 'resource_type' in 'field list'`

**问题原因：**
- 预约表缺少 `resource_type` 字段，用于区分预约类型（场地/设备/耗材）

#### 设备表 (t_equipment)
**问题：**
- 可能缺少 `available_quantity`, `description`, `lab_room_id` 等字段
- 导致设备列表无法正确显示

### 2. 公告模块状态值不一致

**错误信息：**
- `POST http://localhost:5173/api/announcements 500 (Internal Server Error)`

**问题原因：**
- 实体类定义：status = "0"草稿、"1"已发布、"2"已下线
- 服务层代码使用：status = "DRAFT", "PUBLISHED", "ARCHIVED"
- 前后端状态值不匹配导致查询失败

### 3. 设备报修模块显示 undefined

**问题现象：**
- 提交报修时，设备下拉框显示 undefined

**问题原因：**
- 设备表结构不完整，缺少必要字段
- 或者数据库中没有设备数据

## 修复步骤

### 第一步：执行数据库修复脚本

**重要：** 执行前请备份数据库！

```bash
# 方式一：命令行执行
mysql -u your_username -p your_database < E:\aaaruanjian\Gongxiangyuyuyue\sql\fix_all_table_structures.sql

# 方式二：在 MySQL Workbench 中打开并执行
# 文件路径：E:\aaaruanjian\Gongxiangyuyuyue\sql\fix_all_table_structures.sql
```

**脚本将修复：**

#### 1. 耗材表 (t_consumable)
```sql
-- 重命名字段（如果存在）
ALTER TABLE t_consumable CHANGE COLUMN name consumable_name VARCHAR(100) NOT NULL;
ALTER TABLE t_consumable CHANGE COLUMN total_stock stock_quantity INT DEFAULT 0;

-- 添加缺失字段
ALTER TABLE t_consumable ADD COLUMN consumable_code VARCHAR(50);
ALTER TABLE t_consumable ADD COLUMN warning_threshold INT DEFAULT 0;
ALTER TABLE t_consumable ADD COLUMN max_reservation INT;
ALTER TABLE t_consumable ADD COLUMN daily_limit INT;
```

#### 2. 预约表 (t_reservation)
```sql
-- 添加资源类型字段
ALTER TABLE t_reservation ADD COLUMN resource_type CHAR(1) DEFAULT '1' COMMENT '资源类型：1 场地 2 设备 3 耗材';
```

#### 3. 设备表 (t_equipment)
```sql
-- 添加缺失字段
ALTER TABLE t_equipment ADD COLUMN available_quantity INT DEFAULT 0;
ALTER TABLE t_equipment ADD COLUMN description TEXT;
ALTER TABLE t_equipment ADD COLUMN lab_room_id BIGINT;
ALTER TABLE t_equipment ADD COLUMN lab_room_name VARCHAR(100);
ALTER TABLE t_equipment ADD COLUMN specification VARCHAR(200);
ALTER TABLE t_equipment ADD COLUMN supplier VARCHAR(100);
ALTER TABLE t_equipment ADD COLUMN purchase_price DECIMAL(10,2);
ALTER TABLE t_equipment ADD COLUMN category VARCHAR(50);
```

### 第二步：重启后端服务

```bash
# 停止当前运行的服务
# 然后重新启动
cd E:\aaaruanjian\Gongxiangyuyuyue
mvn clean spring-boot:run
```

### 第三步：验证修复结果

#### 1. 检查耗材模块
- [ ] 访问耗材管理页面
- [ ] 查看耗材列表是否有数据显示
- [ ] 尝试添加新耗材

#### 2. 检查审批管理模块
- [ ] 访问审批管理页面
- [ ] 查看是否有耗材相关审批记录
- [ ] 创建耗材预约并提交

#### 3. 检查设备报修模块
- [ ] 访问设备报修页面
- [ ] 点击"提交报修"
- [ ] 检查设备下拉框是否正常显示设备名称
- [ ] 不再显示 undefined

#### 4. 检查公告管理模块
- [ ] 访问公告管理页面
- [ ] 点击"发布公告"
- [ ] 填写信息并保存
- [ ] 不再报 500 错误

### 第四步：导入测试数据（可选）

如果数据库中没有任何数据，可以执行初始化脚本：

```bash
mysql -u your_username -p your_database < E:\aaaruanjian\Gongxiangyuyuyue\sql\init_data.sql
```

## 已修复的代码文件

### 1. AnnouncementServiceImpl.java
**位置：** `src/main/java/com/shiyanshiziyuan/service/impl/AnnouncementServiceImpl.java`

**修改内容：**
- 统一状态值为数字字符串："0"、"1"、"2"
- 修复 `getPublishedAnnouncements()` 方法
- 修复 `getStatusText()` 方法

### 2. AnnouncementRepository.java
**位置：** `src/main/java/com/shiyanshiziyuan/repository/AnnouncementRepository.java`

**修改内容：**
- 修复 JPQL 查询中的状态值
- 将 `'PUBLISHED'` 改为 `'1'`
- 修复 `findActiveAnnouncements()` 查询
- 修复 `findTopAnnouncements()` 查询

## 技术细节说明

### 状态值规范

所有状态字段统一使用数字字符串：

| 模块 | 字段名 | 值 | 含义 |
|------|--------|----|------|
| 公告 | status | "0" | 草稿 |
|      |        | "1" | 已发布 |
|      |        | "2" | 已下线 |
| 删除标志 | del_flag | "0" | 正常 |
|          |          | "1" | 已删除 |
| 设备 | status | "0" | 空闲 |
|      |        | "1" | 占用 |
|      |        | "2" | 维护中 |
|      |        | "3" | 已报废 |

### 资源类型规范

预约表 resource_type 字段：

| 值 | 资源类型 | 对应表 |
|----|---------|--------|
| "1" | 场地 | t_lab_room |
| "2" | 设备 | t_equipment |
| "3" | 耗材 | t_consumable |

## 常见问题排查

### Q1: SQL 脚本报错 "Table doesn't exist"
**解决：** 确认数据库中存在对应的表，先执行建表脚本

### Q2: 修复后仍然看不到数据
**解决：** 
1. 检查数据库中是否有数据
2. 执行 `init_data.sql` 导入测试数据
3. 查看后端日志 `logs/lab-resource.log`

### Q3: 公告仍然报 500 错误
**解决：**
1. 确认后端服务已重启
2. 检查浏览器控制台网络请求
3. 查看后端日志具体错误信息

### Q4: 设备下拉框仍然显示 undefined
**解决：**
1. 打开浏览器开发者工具
2. 查看 Network 标签中的 API 请求
3. 检查返回的 JSON 数据格式
4. 确认设备表中有数据且字段完整

## 日志查看

后端日志文件位置：
```
E:\aaaruanjian\Gongxiangyuyuyue\logs\lab-resource.log
```

查看最新错误：
```bash
tail -f logs/lab-resource.log
```

## 联系支持

如果以上步骤无法解决问题，请提供：
1. 后端日志文件内容
2. 浏览器控制台错误截图
3. Network 标签中的请求和响应
4. 执行的 SQL 语句和错误信息

---
**最后更新：** 2026-03-29  
**版本：** v1.0  
**作者：** deqi1
