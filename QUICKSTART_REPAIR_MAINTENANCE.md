# 快速开始指南

## 概述
本文档帮助您快速部署和使用设备报修与维护管理模块。

## 前提条件

### 环境要求
- JDK 21+
- Maven 3.6+
- MySQL 8.0+
- Node.js 16+ (前端开发)

### 权限要求
- 数据库管理员权限（用于执行升级脚本）
- 应用服务器部署权限

## 快速部署步骤

### 第一步：数据库升级（5 分钟）

1. **备份数据库**
```bash
mysqldump -u root -p gongxiangyuyuyue > backup_$(date +%Y%m%d_%H%M%S).sql
```

2. **执行升级脚本**
```bash
mysql -u root -p gongxiangyuyuyue < database_upgrade_repair_maintenance.sql
```

3. **验证升级结果**
```sql
USE gongxiangyuyuyue;
SHOW TABLES LIKE 't_equipment_repair';
SHOW TABLES LIKE 't_equipment_maintenance';
SHOW TABLES LIKE 't_consumable_warning';
```

如果三个表都存在，说明升级成功。

### 第二步：后端部署（10 分钟）

1. **编译项目**
```bash
cd E:\aaaruanjian\Gongxiangyuyuyue
mvn clean package -DskipTests
```

2. **配置应用**
编辑 `src/main/resources/application.yml`，确保以下配置正确：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/gongxiangyuyuyue?useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: your_password
  
scheduling:
  enabled: true  # 启用定时任务
```

3. **启动应用**
```bash
java -jar target/gongxiangyuyuyue-1.0.0.jar
```

4. **验证启动**
查看日志，确认以下信息：
- 数据库连接成功
- 定时任务已注册
- 应用启动完成

### 第三步：前端部署（可选，如需要重新编译）

1. **安装依赖**
```bash
cd frontend
npm install
```

2. **配置 API 地址**
编辑 `frontend/src/config/index.js`：
```javascript
export const API_BASE_URL = 'http://localhost:8080/api';
```

3. **开发模式运行**
```bash
npm run dev
```

4. **生产环境编译**
```bash
npm run build
```

### 第四步：功能测试（15 分钟）

#### 测试设备报修流程

1. **提交报修申请**
   - 访问：http://localhost:8080/#/equipment-repair
   - 点击"新增报修"
   - 填写表单并提交
   - 预期结果：创建成功，状态为"待处理"

2. **审核报修申请**（管理员）
   - 在列表中找到刚才创建的工单
   - 点击"审核"
   - 选择"通过"
   - 预期结果：状态变为"处理中"

3. **录入维修记录**
   - 点击"维修记录"
   - 填写维修内容、维修人员等信息
   - 预期结果：保存成功

4. **完成维修工单**
   - 点击"完成"
   - 确认操作
   - 预期结果：状态变为"已完成"，设备状态恢复为"可用"

#### 测试维护管理功能

1. **创建维护计划**
   - 访问：http://localhost:8080/#/maintenance-manage/plan
   - 点击"新增计划"
   - 填写计划信息
   - 预期结果：创建成功，状态为"待维护"

2. **查看维护提醒**
   - 访问：http://localhost:8080/#/maintenance-manage/reminder
   - 预期结果：显示即将到期的维护计划

3. **测试库存预警**
   - 访问耗材管理页面
   - 修改某个耗材的库存数量，使其低于预警阈值
   - 等待定时任务执行（或手动触发）
   - 访问：http://localhost:8080/#/maintenance-manage/stock-warning
   - 预期结果：显示预警记录

## 常见问题排查

### 问题 1：数据库升级失败
**现象**：执行 SQL 脚本报错

**解决方案**：
1. 检查 MySQL 版本是否 >= 8.0
2. 检查数据库用户权限
3. 查看详细错误日志
4. 手动执行出错的 SQL 语句

### 问题 2：后端启动失败
**现象**：应用无法启动

**解决方案**：
1. 检查 JDK 版本是否为 21
2. 检查数据库连接配置
3. 检查端口是否被占用
4. 查看启动日志中的错误信息

### 问题 3：定时任务未执行
**现象**：库存预警和维护提醒未自动生成

**解决方案**：
1. 检查配置文件中 `scheduling.enabled=true`
2. 查看日志中是否有定时任务注册的日志
3. 检查服务器时间是否正确
4. 手动触发定时任务进行测试

### 问题 4：前端无法访问后端接口
**现象**：浏览器控制台显示 CORS 错误或 404

**解决方案**：
1. 检查后端是否启动成功
2. 检查 API 地址配置是否正确
3. 检查跨域配置
4. 查看网络请求详情

### 问题 5：文件上传失败
**现象**：上传维护现场照片失败

**解决方案**：
1. 检查上传目录是否存在
2. 检查目录写权限
3. 检查文件大小限制配置
4. 查看后端日志中的错误信息

## 角色权限说明

### 学生/教师角色
- ✅ 提交设备报修申请
- ✅ 查看自己的报修记录
- ❌ 审核报修申请
- ❌ 录入维修记录

### 维修人员角色
- ✅ 查看所有报修工单
- ✅ 录入维修记录
- ✅ 完成维修工单
- ❌ 审核报修申请

### 管理员角色
- ✅ 审核报修申请
- ✅ 查看所有报修和維護记录
- ✅ 创建设备维护计划
- ✅ 处理库存预警
- ✅ 系统配置管理

## 性能优化建议

### 数据库优化
1. 为常用查询字段添加索引
2. 定期清理历史数据
3. 使用连接池优化数据库连接

### 应用优化
1. 启用 Redis 缓存
2. 配置合理的线程池大小
3. 优化定时任务执行时间

### 前端优化
1. 启用 Gzip 压缩
2. 使用 CDN 加速静态资源
3. 实现懒加载和分页

## 监控与告警

### 应用监控
建议使用 Spring Boot Actuator 监控应用健康状态：
```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
```

### 业务监控
- 每日报修申请数量
- 平均维修时长
- 维护计划完成率
- 库存预警处理率

### 日志监控
关键日志路径：
- 应用日志：`logs/application.log`
- 错误日志：`logs/error.log`
- 定时任务日志：`logs/scheduler.log`

## 下一步

1. **数据初始化**：导入基础数据（设备、耗材等）
2. **用户培训**：组织相关人员进行系统使用培训
3. **试运行**：小范围试运行，收集反馈
4. **正式上线**：全面推广使用
5. **持续优化**：根据使用情况持续改进

## 技术支持

如遇到问题，请提供以下信息：
1. 问题描述
2. 错误截图或日志
3. 操作步骤
4. 环境信息（操作系统、数据库版本等）

---

**祝您使用愉快！**
