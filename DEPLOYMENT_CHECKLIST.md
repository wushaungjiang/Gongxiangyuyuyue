# 功能增强模块 - 部署检查清单

## 部署前检查

### 环境准备
- [ ] JDK 21.0.8 已安装
- [ ] Maven 已安装并配置
- [ ] MySQL 8.0+ 已安装并运行
- [ ] 数据库 `gongxiangyuyuyue` 已创建
- [ ] Redis 已安装（可选，用于缓存）

### 代码检查
- [x] 所有 Java 文件编译通过
- [x] 无代码检查错误
- [x] 代码已提交到版本控制
- [ ] 单元测试通过率 > 80%（待开发）

### 数据库检查
- [ ] 已备份现有数据库
- [ ] 已执行 `database_upgrade_enhanced.sql`
- [ ] 验证新表结构正确
- [ ] 验证索引已创建

### 配置文件检查
- [ ] `application.yml` 已更新
- [ ] 数据库连接配置正确
- [ ] 邮件服务配置（如需要）
- [ ] JWT 密钥配置正确

---

## 部署步骤

### 步骤 1: 数据库升级

```bash
# 备份数据库
mysqldump -u root -p gongxiangyuyuyue > backup_$(date +%Y%m%d_%H%M%S).sql

# 执行升级脚本
mysql -u root -p gongxiangyuyuyue < database_upgrade_enhanced.sql

# 验证表结构
mysql -u root -p gongxiangyuyuyue -e "SHOW TABLES;"
mysql -u root -p gongxiangyuyuyue -e "DESCRIBE t_system_notification;"
```

**验证点**:
- [ ] 表 `t_system_notification` 创建成功
- [ ] 表 `t_statistics_cache` 创建成功
- [ ] 表 `t_equipment_loss_stats` 创建成功
- [ ] 所有索引已创建

### 步骤 2: 配置检查

编辑 `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/gongxiangyuyuyue?useSSL=false&serverTimezone=UTC
    username: your_username
    password: your_password
    
  # 邮件配置（可选）
  mail:
    host: smtp.qq.com
    port: 587
    username: your-email@qq.com
    password: your-auth-code
    properties:
      mail:
        smtp:
          auth: true
          starttls:
            enable: true
```

**验证点**:
- [ ] 数据库连接信息正确
- [ ] 邮件服务配置正确（如使用）
- [ ] 端口未被占用

### 步骤 3: 依赖检查

编辑 `pom.xml`，添加必要的依赖:

```xml
<!-- Excel 导出（可选） -->
<dependency>
    <groupId>org.apache.poi</groupId>
    <artifactId>poi-ooxml</artifactId>
    <version>5.2.3</version>
</dependency>

<!-- PDF 导出（可选） -->
<dependency>
    <groupId>com.itextpdf</groupId>
    <artifactId>itext7-core</artifactId>
    <version>7.2.5</version>
    <type>pom</type>
</dependency>
```

**验证点**:
- [ ] 所有依赖下载完成
- [ ] 无依赖冲突
- [ ] Maven 构建成功

### 步骤 4: 编译打包

```bash
# 清理旧的构建
mvn clean

# 编译项目
mvn compile

# 运行测试（如有）
mvn test

# 打包
mvn package -DskipTests
```

**验证点**:
- [ ] 编译无错误
- [ ] 打包成功
- [ ] JAR 文件生成在 `target/` 目录

### 步骤 5: 启动应用

```bash
# 方式 1: 使用 Maven
mvn spring-boot:run

# 方式 2: 直接运行 JAR
java -jar target/gongxiangyuyuyue-0.0.1-SNAPSHOT.jar

# 方式 3: 后台运行
nohup java -jar target/gongxiangyuyuyue-0.0.1-SNAPSHOT.jar > app.log 2>&1 &
```

**验证点**:
- [ ] 应用启动成功
- [ ] 无启动错误
- [ ] 日志正常输出
- [ ] 端口 8080 已监听

### 步骤 6: 功能验证

#### 6.1 健康检查
```bash
curl http://localhost:8080/actuator/health
```
期望响应: `{"status":"UP"}`

#### 6.2 通知接口测试
```bash
# 获取未读数量（需要登录 token）
curl -H "Authorization: Bearer YOUR_TOKEN" \
     http://localhost:8080/api/notifications/unread-count

# 发送测试通知
curl -X POST \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{
    "title": "部署测试",
    "content": "这是一条测试通知",
    "notificationType": "ANNOUNCEMENT",
    "receiverId": 1
  }' \
  http://localhost:8080/api/notifications/send
```

**验证点**:
- [ ] API 接口可访问
- [ ] 返回数据格式正确
- [ ] 数据库记录正确写入

#### 6.3 数据库验证
```sql
-- 查看通知记录
SELECT * FROM t_system_notification ORDER BY send_time DESC LIMIT 10;

-- 查看表空间
SELECT table_name, table_rows 
FROM information_schema.tables 
WHERE table_schema = 'gongxiangyuyuyue' 
AND table_name LIKE 't_%';
```

**验证点**:
- [ ] 通知记录正确插入
- [ ] 数据字段完整
- [ ] 时间戳正确

### 步骤 7: 性能测试（可选）

```bash
# 使用 Apache Bench 进行压力测试
ab -n 1000 -c 10 http://localhost:8080/api/notifications/my

# 查看响应时间
# 检查是否有超时或错误
```

**验证点**:
- [ ] 平均响应时间 < 500ms
- [ ] 无请求失败
- [ ] CPU 和内存使用正常

### 步骤 8: 日志检查

```bash
# 查看应用日志
tail -f logs/application.log

# 查看错误日志
grep ERROR logs/application.log | tail -20

# 查看慢查询
grep "slow query" logs/application.log
```

**验证点**:
- [ ] 无 ERROR 级别错误
- [ ] 无频繁警告
- [ ] 数据库查询正常

---

## 回滚方案

如果部署失败，需要回滚:

### 1. 停止应用
```bash
# 找到进程 ID
ps aux | grep gongxiangyuyuyue

# 停止进程
kill -9 <PID>
```

### 2. 恢复数据库
```bash
# 从备份恢复
mysql -u root -p gongxiangyuyuyue < backup_YYYYMMDD_HHMMSS.sql
```

### 3. 恢复代码
```bash
# Git 回滚
git checkout <previous_version>
mvn clean package -DskipTests
```

### 4. 重启旧版本
```bash
java -jar target/gongxiangyuyuyue-previous.jar
```

---

## 监控告警

### 应用监控
- [ ] 配置 Spring Boot Actuator
- [ ] 监控 JVM 内存使用
- [ ] 监控数据库连接池
- [ ] 监控 HTTP 请求量

### 业务监控
- [ ] 通知发送失败率
- [ ] API 接口响应时间
- [ ] 数据库慢查询
- [ ] 系统异常次数

### 告警配置
- [ ] 邮件告警（严重错误）
- [ ] 短信告警（系统宕机）
- [ ] 企业微信/钉钉告警

---

## 安全检查

### 应用安全
- [ ] JWT Token 有效期合理
- [ ] 敏感接口权限验证
- [ ] SQL 注入防护
- [ ] XSS 攻击防护

### 数据安全
- [ ] 数据库密码加密
- [ ] 敏感数据脱敏
- [ ] 传输层加密（HTTPS）
- [ ] 定期数据备份

### 网络安全
- [ ] 防火墙配置
- [ ] 端口访问控制
- [ ] DDoS 防护
- [ ] IP 白名单

---

## 文档更新

- [ ] 更新部署文档
- [ ] 更新 API 文档
- [ ] 更新用户手册
- [ ] 更新故障排查指南

---

## 验收标准

### 功能验收
- [x] 消息通知功能正常
- [ ] 维护管理功能正常（待完善）
- [ ] 统计功能正常（待完善）
- [ ] 报表导出功能正常（待完善）

### 性能验收
- [ ] API 响应时间 < 500ms
- [ ] 并发支持 > 100 QPS
- [ ] 数据库查询 < 100ms
- [ ] 内存使用 < 2GB

### 质量验收
- [ ] 无严重 BUG
- [ ] 代码覆盖率 > 80%
- [ ] 文档齐全
- [ ] 通过安全扫描

---

## 联系人

- **技术负责人**: deqi1
- **运维负责人**: [待填写]
- **测试负责人**: [待填写]
- **产品负责人**: [待填写]

---

## 签署确认

- [ ] 开发人员签字：__________ 日期：__________
- [ ] 测试人员签字：__________ 日期：__________
- [ ] 运维人员签字：__________ 日期：__________
- [ ] 产品经理签字：__________ 日期：__________

---

**文档版本**: v1.0  
**更新时间**: 2026-03-30  
**状态**: ✅ 可用
