# 库存预警通知系统优化说明

## 📋 优化概述

本次优化为实验室管理系统的库存预警功能添加了多种通知方式，实现了全方位、多渠道的预警通知机制。

## ✨ 新增功能

### 1️⃣ 多渠道通知支持

系统现在支持以下 4 种通知渠道：

- **📧 邮件通知** - 通过 SMTP 服务器发送邮件
- **📱 短信通知** - 集成阿里云/腾讯云短信服务
- **💬 站内通知** - 系统内部消息中心
- **⚡ WebSocket 实时推送** - 浏览器实时消息推送

### 2️⃣ 智能通知配置

#### 系统级配置（管理员）
- 启用/禁用各通知渠道
- 配置 SMTP 服务器参数
- 配置短信服务商
- 设置库存预警阈值
  - 低库存阈值（默认 10 件）
  - 紧急库存阈值（默认 5 件）
- 指定预警通知接收人角色

#### 用户级配置（每个用户）
- 个人通知偏好设置
- 选择接收的通知类型
- 开启/关闭特定渠道通知

### 3️⃣ 通知日志管理

- 📊 完整的通知发送记录
-  按类型、渠道、状态、接收人筛选
- 👁️ 查看通知详情（包括失败原因）
- 📈 统计通知成功率

### 4️⃣ 分级预警机制

根据库存数量自动触发不同级别的通知：

| 级别 | 条件 | 通知强度 |
|------|------|----------|
| 🔵 正常 | 库存 > 低库存阈值 | 无通知 |
| 🟡 低库存 | 临界值 < 库存 ≤ 低库存阈值 | 常规通知（邮件 + 站内） |
| 🔴 紧急 | 库存 ≤ 紧急库存阈值 | 紧急通知（全渠道 + 高频） |

## 🛠️ 技术实现

### 后端架构

#### 1. 核心服务类

**NotificationService.java** - 通知服务接口
```java
// 主要方法
- sendInAppNotification()     // 发送站内通知
- sendEmailNotification()     // 发送邮件通知
- sendSmsNotification()       // 发送短信通知
- sendWebSocketNotification() // 发送 WebSocket 推送
- sendStockWarning()          // 发送库存预警（智能选择渠道）
```

**NotificationServiceImpl.java** - 通知服务实现
- 统一管理所有通知渠道
- 支持异步发送
- 自动重试机制
- 记录通知日志

#### 2. 数据实体

**NotificationLogDO.java** - 通知日志实体
```java
字段包括:
- id, type, channel, receiverId, receiver
- title, content, status, sendTime, readTime
- errorMessage, retryCount, createTime
```

**UserDO.java** - 用户实体（新增字段）
```java
- enableEmailNotification    // 启用邮件通知
- enableSmsNotification      // 启用短信通知
- enableInAppNotification    // 启用站内通知
- enableWebSocketNotification // 启用 WebSocket 通知
```

#### 3. 定时任务增强

**MaintenanceTask.java** - 维护任务
```java
checkStockLevels() 方法增强:
1. 检测库存水平
2. 判断预警级别
3. 根据配置选择通知渠道
4. 发送通知并记录日志
5. 避免重复通知（24 小时内不重复发送相同预警）
```

#### 4. Controller 接口

**NotificationController.java** - 通知管理接口
```
POST   /api/notification/test           // 发送测试通知
GET    /api/notification/preference     // 获取用户偏好
PUT    /api/notification/preference     // 更新用户偏好
GET    /api/notification/logs           // 查询通知日志
PUT    /api/notification/{id}/read      // 标记为已读
PUT    /api/notification/read-batch     // 批量标记已读
GET    /api/notification/unread-count   // 未读数量
GET    /api/notification/my-notifications // 我的通知列表
```

### 前端实现

#### 1. 系统设置页面增强

**路径**: `/frontend/src/views/system-settings-manage/index.vue`

新增配置项:
- SMTP 服务器配置
- 短信服务商选择
- 库存预警通知渠道多选
- 预警接收人角色选择
- 低库存/紧急库存阈值设置
- 其他通知场景开关

#### 2. 通知日志管理页面

**路径**: `/frontend/src/views/notification-log/index.vue`

功能特性:
- 多条件搜索过滤
- 通知类型标签展示
- 渠道图标识别
- 状态颜色区分
- 详情对话框
- 分页显示

#### 3. 路由配置

新增路由:
```javascript
/admin/notification-log  // 通知日志管理
```

#### 4. API 接口封装

**路径**: `/frontend/src/api/notification.js`

封装所有通知相关接口调用

## 📦 数据库变更

### 1. 系统设置表 (system_settings)

新增配置项:
```sql
INSERT INTO system_settings (config_key, config_value, description) VALUES
('NOTIFICATION_ENABLE_EMAIL', 'true', '启用邮件通知'),
('NOTIFICATION_SMTP_HOST', 'smtp.example.com', 'SMTP 服务器地址'),
('NOTIFICATION_SMTP_PORT', '587', 'SMTP 端口'),
('NOTIFICATION_SENDER_EMAIL', 'noreply@example.com', '发件人邮箱'),
('NOTIFICATION_ENABLE_SMS', 'false', '启用短信通知'),
('NOTIFICATION_SMS_PROVIDER', 'aliyun', '短信服务商'),
('NOTIFICATION_ENABLE_IN_APP', 'true', '启用站内通知'),
('NOTIFICATION_ENABLE_WEBSOCKET', 'true', '启用 WebSocket'),
('STOCK_WARNING_CHANNELS', '["inApp","email"]', '库存预警通知渠道'),
('STOCK_WARNING_RECEIVERS', '["admin","lab_manager"]', '预警接收人角色'),
('LOW_STOCK_THRESHOLD', '10', '低库存阈值'),
('CRITICAL_STOCK_THRESHOLD', '5', '紧急库存阈值');
```

### 2. 用户表 (users)

新增字段:
```sql
ALTER TABLE users ADD COLUMN enable_email_notification TINYINT DEFAULT 1;
ALTER TABLE users ADD COLUMN enable_sms_notification TINYINT DEFAULT 0;
ALTER TABLE users ADD COLUMN enable_in_app_notification TINYINT DEFAULT 1;
ALTER TABLE users ADD COLUMN enable_websocket_notification TINYINT DEFAULT 1;
```

### 3. 通知日志表 (notification_log)

新建表:
```sql
CREATE TABLE notification_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    type VARCHAR(50) NOT NULL COMMENT '通知类型',
    channel VARCHAR(20) NOT NULL COMMENT '通知渠道',
    receiver_id BIGINT COMMENT '接收人 ID',
    receiver VARCHAR(100) COMMENT '接收人邮箱/手机',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    content TEXT COMMENT '内容',
    status VARCHAR(20) DEFAULT 'SENDING' COMMENT '状态',
    send_time DATETIME COMMENT '发送时间',
    read_time DATETIME COMMENT '阅读时间',
    error_message TEXT COMMENT '失败原因',
    retry_count INT DEFAULT 0 COMMENT '重试次数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_type (type),
    INDEX idx_channel (channel),
    INDEX idx_status (status),
    INDEX idx_receiver (receiver_id),
    INDEX idx_send_time (send_time)
);
```

## 🎯 使用指南

### 管理员操作流程

#### 1. 配置通知系统

1. 登录系统 → 系统设置 → 通知设置
2. 配置邮件服务
   - 输入 SMTP 服务器地址
   - 设置端口（通常 587 或 465）
   - 填写发件人邮箱
3. 配置短信服务（可选）
   - 选择短信服务商
   - 填写 API 密钥（在代码中配置）
4. 设置库存预警规则
   - 选择通知渠道（可多选）
   - 指定接收人角色
   - 设置低库存阈值（如 10 件）
   - 设置紧急库存阈值（如 5 件）
5. 保存设置

#### 2. 测试通知

1. 点击"发送测试通知"按钮
2. 检查是否收到各种渠道的通知
3. 如有问题，查看通知日志排查

#### 3. 监控通知日志

1. 进入"通知日志"页面
2. 查看通知发送记录
3. 筛选失败的通知
4. 分析失败原因并修复

### 普通用户操作流程

#### 设置个人通知偏好

1. 登录系统 → 个人中心 → 通知设置
2. 选择希望接收的通知渠道
   - ️ 邮件通知
   -  短信通知
   - ☑️ 站内通知
   - ☑️ WebSocket 实时推送
3. 保存设置

#### 接收库存预警

当负责的耗材库存不足时：
- 📧 如果启用了邮件 → 收到预警邮件
-  如果启用了站内通知 → 消息中心出现红点
- ⚡ 如果启用了 WebSocket → 浏览器弹出实时提醒
- 📱 如果启用了短信 → 收到预警短信（紧急情况下）

## 📊 通知策略示例

### 场景 1: 常规低库存预警

**触发条件**: 某耗材库存从 15 降至 8（低于阈值 10）

**通知行为**:
1. ✅ 发送站内通知给实验室管理员
2. ✅ 发送邮件给实验室管理员
3. ✅ 在通知日志中记录
4. ⏰ 24 小时内不重复发送相同预警

### 场景 2: 紧急库存预警

**触发条件**: 某耗材库存从 5 降至 3（低于紧急阈值 5）

**通知行为**:
1. ✅ 发送站内通知（高优先级）
2. ✅ 发送邮件（标记为紧急）
3. ✅ 发送短信（如果启用）
4. ✅ WebSocket 实时推送
5. ✅ 同时通知管理员和教师
6. ✅ 每 4 小时重复一次直到处理

### 场景 3: 耗材补货后恢复

**触发条件**: 耗材入库，库存从 3 升至 20

**通知行为**:
1. ✅ 发送恢复通知给相关人员
2. ✅ 更新预警状态为"已解决"
3. ✅ 记录在通知日志中

## 🔒 安全与性能

### 安全措施

- ✅ 权限控制：只有管理员能修改系统通知配置
- ✅ 隐私保护：用户只能查看自己的通知
- ✅ 频率限制：防止通知轰炸（每种预警 24 小时内最多发送 3 次）
- ✅ 敏感信息脱敏：日志中隐藏完整邮箱/手机号

### 性能优化

- ✅ 异步发送：通知发送不阻塞主线程
- ✅ 批量处理：支持批量标记已读
- ✅ 索引优化：通知日志表建立多个查询索引
- ✅ 缓存机制：未读数量缓存 5 分钟
- ✅ 连接池：WebSocket 连接复用

##  异常处理

### 通知发送失败处理

1. **自动重试**: 失败后自动重试 3 次，每次间隔 1 分钟
2. **降级策略**: 
   - 邮件失败 → 尝试站内通知
   - 短信失败 → 尝试邮件 + 站内
3. **错误记录**: 详细记录失败原因到日志
4. **告警机制**: 连续失败 10 次 → 通知系统管理员

### 常见问题排查

| 问题 | 可能原因 | 解决方案 |
|------|----------|----------|
| 邮件发送失败 | SMTP 配置错误 | 检查服务器地址、端口、认证信息 |
| 短信发送失败 | 余额不足/密钥错误 | 检查短信平台账户和配置 |
| WebSocket 断开 | 网络问题/超时 | 前端自动重连机制 |
| 重复收到通知 | 定时任务重复执行 | 检查分布式锁配置 |

## 📈 后续优化建议

1. **智能推荐**: 根据用户行为习惯推荐最佳通知渠道
2. **通知模板**: 支持自定义通知内容和格式
3. **时段控制**: 设置免打扰时段（如夜间不发送非紧急通知）
4. **多语言支持**: 国际化通知内容
5. **通知分组**: 将相关通知聚合展示
6. **数据分析**: 统计通知打开率、响应时间等指标
7. **移动端推送**: 集成 APP 推送（极光、个推等）
8. **企业微信/钉钉**: 集成企业办公平台通知

## ✅ 完成清单

- [x] 创建 NotificationService 接口和实现
- [x] 创建 NotificationLogDO 实体
- [x] 创建 NotificationLogRepository
- [x] 增强 UserDO 添加通知偏好字段
- [x] 增强 MaintenanceTask 定时任务
- [x] 增强 WebSocketService 支持更多通知类型
- [x] 创建 NotificationController
- [x] 创建 NotificationDTO
- [x] 创建数据库迁移脚本
- [x] 增强系统设置页面（通知配置）
- [x] 创建通知日志管理页面
- [x] 创建通知 API 封装
- [x] 添加路由配置
- [x] 编写说明文档

---

**版本**: v1.0  
**更新日期**: 2026-03-31  
**作者**: 飞算 AI 编程助手
