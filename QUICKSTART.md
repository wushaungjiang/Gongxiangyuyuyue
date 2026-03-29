# 🚀 预约系统功能升级 - 快速启动指南

##  5 分钟快速部署

### 步骤 1: 执行数据库升级（2 分钟）

```bash
# 方式 1: 使用命令行
mysql -u your_username -p your_database < E:\aaaruanjian\Gongxiangyuyuyue\database_upgrade.sql

# 方式 2: 使用 Navicat 或其他 GUI 工具
# 打开 database_upgrade.sql 文件，点击"运行"按钮
```

**预期输出**:
```
✅ user_favorite 表创建成功
✅ 索引添加成功
✅ 测试数据插入成功
```

---

### 步骤 2: 重启后端服务（1 分钟）

```bash
# 进入项目目录
cd E:\aaaruanjian\Gongxiangyuyuyue

# 编译项目（可选，如果代码有修改）
mvn clean install -DskipTests

# 重启 Spring Boot 应用
# 方式 1: 如果使用 IDE，点击 Restart 按钮
# 方式 2: 如果使用命令行
java -jar target/gongxiangyuyuyue-0.0.1-SNAPSHOT.jar
```

**验证后端启动成功**:
```
✅ Started Application in X.XXX seconds
✅ Tomcat started on port(s): 8080
✅ Connected to database successfully
```

---

### 步骤 3: 刷新前端页面（1 分钟）

```bash
# 方式 1: 如果前端已启动，直接刷新浏览器
# 按 Ctrl+F5 强制刷新，清除缓存

# 方式 2: 如果前端未启动
cd E:\aaaruanjian\Gongxiangyuyuyue\frontend
npm install  # 首次需要安装依赖
npm run dev  # 启动开发服务器
```

**访问地址**: `http://localhost:5173` (或你的前端端口)

---

### 步骤 4: 测试新功能（1 分钟）

#### 4.1 测试图片展示
1. 打开预约页面
2. 查看资源卡片是否显示图片
3. 点击图片可以放大预览

**预期效果**: ✅ 每个资源卡片都有图片，没有图片的显示默认占位图

#### 4.2 测试筛选功能
1. 选择"所属院系"下拉框
2. 选择"资源类型"下拉框
3. 输入关键词搜索
4. 点击"筛选"按钮

**预期效果**: ✅ 资源列表根据筛选条件实时更新

#### 4.3 测试收藏功能
1. 找到任意资源卡片
2. 点击右上角的星星图标 ⭐
3. 观察图标变为红色实心 ⭐
4. 再次点击取消收藏

**预期效果**: ✅ 收藏状态实时切换，显示成功提示消息

#### 4.4 测试分页功能
1. 滚动到页面底部
2. 点击页码切换页面
3. 观察资源列表更新

**预期效果**: ✅ 每页显示 12 个资源，可以正常翻页

#### 4.5 测试预约流程
1. 点击任意资源的"立即预约"按钮
2. 填写预约信息
3. 提交表单

**预期效果**: ✅ 预约表单自动弹出，资源字段已预选

---

## 🔍 故障排查

### 问题 1: 图片不显示

**可能原因**:
- 数据库中 image_url 字段为空
- 图片 URL 无法访问
- 浏览器 CORS 限制

**解决方案**:
```sql
-- 执行测试数据脚本，为资源添加图片
mysql -u your_username -p your_database < E:\aaaruanjian\Gongxiangyuyuyue\test-data.sql
```

---

### 问题 2: 分页接口 404

**可能原因**:
- 后端代码未重新编译
- Controller 路径配置错误
- 应用未重启

**解决方案**:
```bash
# 重新编译后端
cd E:\aaaruanjian\Gongxiangyuyuyue
mvn clean install -DskipTests

# 检查 Controller 中是否有以下方法
# GET /api/lab-rooms/available/page
# GET /api/equipment/available/page
# GET /api/consumables/available/page

# 重启应用
```

---

### 问题 3: 收藏功能报错

**可能原因**:
- user_favorite 表未创建
- 用户未登录（缺少 userId）
- 唯一索引冲突

**解决方案**:
```sql
-- 检查表是否存在
SHOW TABLES LIKE 'user_favorite';

-- 如果不存在，执行创建脚本
source E:\aaaruanjian\Gongxiangyuyuyue\database_upgrade.sql;

-- 检查是否有重复数据
SELECT user_id, resource_type, resource_id, COUNT(*) 
FROM user_favorite 
GROUP BY user_id, resource_type, resource_id 
HAVING COUNT(*) > 1;
```

---

### 问题 4: 筛选结果为空

**可能原因**:
- 数据库中没有满足条件的数据
- 筛选参数传递错误
- SQL 查询条件错误

**解决方案**:
```sql
-- 检查数据库中是否有数据
SELECT COUNT(*) FROM lab_room WHERE status = 0 AND deleted = false;
SELECT COUNT(*) FROM equipment WHERE status = 0 AND deleted = false;
SELECT COUNT(*) FROM consumable WHERE status = 0 AND deleted = false;

-- 如果没有数据，执行测试数据脚本
source E:\aaaruanjian\Gongxiangyuyuyue\test-data.sql;
```

---

### 问题 5: 前端控制台报错

**常见错误及解决方案**:

**错误**: `Cannot read property 'records' of undefined`
```javascript
// 原因：后端返回的数据格式不正确
// 解决：检查后端接口返回的 JSON 结构
console.log(res.data); // 查看实际返回的数据
```

**错误**: `Network Error`
```javascript
// 原因：后端服务未启动或端口错误
// 解决：检查后端是否在 8080 端口运行
// 检查前端代理配置是否正确
```

**错误**: `CORS policy`
```javascript
// 原因：跨域请求被阻止
// 解决：在后端添加 @CrossOrigin 注解或配置 CORS
```

---

## 📊 功能验证清单

完成以下检查，确保所有功能正常工作：

### 后端验证
- [ ] 数据库表 `user_favorite` 已创建
- [ ] 索引已添加（idx_user_id, idx_resource_type 等）
- [ ] Controller 中有分页接口方法
- [ ] Service 层实现了分页逻辑
- [ ] 应用日志无错误

### 前端验证
- [ ] 资源卡片显示图片
- [ ] 图片可以点击预览
- [ ] 筛选条件下拉框有选项
- [ ] 筛选功能正常工作
- [ ] 收藏按钮可以切换状态
- [ ] 分页控件显示正确
- [ ] 页码切换正常
- [ ] "立即预约"按钮正常工作

### 性能验证
- [ ] 分页查询响应时间 < 500ms
- [ ] 图片加载时间 < 1s
- [ ] 筛选操作响应时间 < 1s
- [ ] 收藏操作响应时间 < 500ms

---

## 🎯 下一步建议

功能验证通过后，可以考虑：

1. **上传真实图片**
   - 在后台管理界面为资源上传图片
   - 替换默认的占位图

2. **配置图片服务器**
   - 搭建 OSS 或 CDN
   - 配置图片压缩和裁剪

3. **优化推荐算法**
   - 收集用户行为数据
   - 调整推荐权重参数
   - A/B 测试不同策略

4. **添加更多筛选条件**
   - 按容量范围筛选
   - 按楼层筛选
   - 按时间段筛选

5. **移动端适配**
   - 响应式布局优化
   - 触摸手势支持
   - 小程序开发

---

## 📞 技术支持

如遇到问题，请提供以下信息：

1. **错误截图**: 浏览器控制台完整错误信息
2. **网络请求**: Network 面板中的请求和响应
3. **后端日志**: logs/application.log 中的错误堆栈
4. **环境信息**: 
   - JDK 版本
   - Node.js 版本
   - 浏览器版本
   - 操作系统

---

**祝您使用愉快！** 🎉

如有任何问题，请随时联系开发团队。
