# 耗材预约审批模块修复方案

## 问题描述

您提到"没有看到处理耗材预约的审批"，经过代码分析发现：

✅ **后端功能完整**：
- `ConsumableReservationController.java` - 已实现所有 API
- `ConsumableReservationService.java` - 已实现审批逻辑
- 数据库表 `t_consumable_reservation` - 结构完整

✅ **前端页面存在**：
- `frontend/src/views/consumable-approval/index.vue` - 审批页面已开发完成
- `frontend/src/api/consumableReservation.js` - API 调用已封装

 **问题所在**：
- **前端路由未配置** - `consumable-approval` 页面没有在路由中注册
- **菜单项缺失** - 侧边栏没有显示耗材预约审批入口

---

## 修复步骤

### 步骤 1：添加路由配置

请在 `frontend/src/router/index.js` 中添加以下路由配置：

#### 教师角色菜单（约第 228 行后）

在 `TeacherConsumableReservation`（耗材预约）之后添加：

```javascript
// 耗材预约审批（新增）
{
  path: 'consumable-approval',
  name: 'TeacherConsumableApproval',
  component: () => import('@/views/consumable-approval/index.vue'),
  meta: { title: '耗材预约审批', icon: 'DocumentChecked', requiresAuth: true, roles: ['ADMIN', 'TEACHER'] }
}
```

#### 管理员角色菜单（约第 467 行后）

在 `AdminConsumableReservation`（耗材预约）之后添加：

```javascript
// 耗材预约审批（新增）
{
  path: 'consumable-approval',
  name: 'AdminConsumableApproval',
  component: () => import('@/views/consumable-approval/index.vue'),
  meta: { title: '耗材预约审批', icon: 'DocumentChecked', requiresAuth: true, roles: ['ADMIN'] }
}
```

---

### 步骤 2：修改前端 API 调用（可选优化）

当前 `frontend/src/views/consumable-approval/index.vue` 使用的 API 函数与后端 Controller 路径匹配，但为了统一规范，建议检查以下 API 调用：

**文件位置**: `frontend/src/api/consumableReservation.js`

确保以下函数存在且路径正确：

```javascript
// 获取待审批列表
export function getPendingConsumableReservations(params) {
  return request({
    url: '/api/consumable-reservation/pending',
    method: 'get',
    params
  })
}

// 搜索耗材预约
export function searchConsumableReservations(params) {
  return request({
    url: '/api/consumable-reservation/search',
    method: 'get',
    params
  })
}

// 审批耗材预约
export function approveConsumableReservation(id, approved, comment) {
  return request({
    url: `/api/consumable-reservation/${id}/approve`,
    method: 'put',
    params: { approved, comment }
  })
}
```

---

### 步骤 3：重启前端服务

修改完成后，重启前端开发服务器：

```bash
# 停止当前服务（Ctrl+C）
# 重新启动
npm run dev
```

---

## 验证修复结果

### 1. 检查菜单是否显示

登录教师或管理员账号后，在侧边栏应该能看到：

- ✅ **耗材管理** → 管理耗材库存
- ✅ **耗材预约** → 查看本人预约
- ✅ **耗材预约审批** → 【新增】审批学生提交的耗材预约

### 2. 测试完整流程

#### 学生端提交预约

1. 登录学生账号
2. 进入 **预约申请** → **耗材预约**
3. 选择耗材、填写数量、用途等
4. 提交预约

#### 教师端审批

1. 登录教师账号
2. 进入 **耗材预约审批** 菜单
3. 查看待审批列表（默认显示状态为"待审批"的记录）
4. 点击"通过"或"驳回"按钮
5. 填写审批意见
6. 确认审批

#### 查看审批记录

- 在耗材预约审批页面，可以切换状态筛选查看所有历史记录
- 点击"详情"按钮查看完整的审批信息

---

## 系统架构说明

### 为什么耗材预约有独立的审批模块？

这是合理的系统设计，原因如下：

| 预约类型 | 数据表 | 审批模块 | 业务特点 |
|---------|--------|---------|---------|
| **场地预约** | `t_reservation` | 预约审核（统一） | 检查时间冲突 |
| **设备预约** | `t_reservation` | 预约审核（统一） | 检查设备可用性 |
| **耗材预约** | `t_consumable_reservation` | **耗材预约审批（独立）** | **扣减库存、检查库存量** |

**设计优势**：
1. ✅ **业务分离** - 耗材需要管理库存，与场地/设备不同
2. ✅ **数据隔离** - 避免单表数据量过大
3. ✅ **专业化** - 耗材审批可以包含规格、单位等特殊字段
4. ✅ **扩展性** - 未来可以为耗材添加更多定制功能（如库存预警、领用统计等）

---

## 常见问题解答

### Q1: 为什么不在统一的"预约审核"模块中显示耗材预约？

**A**: 因为数据存储在不同的表中：
- 场地/设备预约 → `t_reservation` 表
- 耗材预约 → `t_consumable_reservation` 表

统一的"预约审核"模块只查询 `t_reservation` 表，所以看不到耗材预约。

### Q2: 耗材预约审批和耗材管理有什么区别？

**A**: 
- **耗材管理** → 管理耗材基础信息和库存（添加耗材、入库、调整库存等）
- **耗材预约审批** → 审批学生提交的耗材预约申请

### Q3: 如果不想使用独立的审批模块，可以合并吗？

**A**: 可以，但需要大量改造：
1. 修改数据库结构，将耗材预约合并到 `t_reservation` 表
2. 添加 `resource_type` 字段区分资源类型
3. 重构所有相关接口和前端页面
4. 处理库存扣减逻辑

**不建议这样做**，因为当前的分离设计更合理、更易维护。

---

## 相关文件清单

### 后端文件
- ✅ `src/main/java/com/shiyanshiziyuan/controller/ConsumableReservationController.java`
- ✅ `src/main/java/com/shiyanshiziyuan/service/ConsumableReservationService.java`
- ✅ `src/main/java/com/shiyanshiziyuan/service/impl/ConsumableReservationServiceImpl.java`
- ✅ `src/main/java/com/shiyanshiziyuan/repository/ConsumableReservationRepository.java`
- ✅ `src/main/java/com/shiyanshiziyuan/entity/ConsumableReservation.java`

### 前端文件
- ✅ `frontend/src/views/consumable-approval/index.vue` （审批页面）
- ⚠️ `frontend/src/router/index.js` （需要添加路由配置）
- ✅ `frontend/src/api/consumableReservation.js` （API 封装）

### 数据库表
- ✅ `t_consumable` （耗材基础信息）
- ✅ `t_consumable_reservation` （耗材预约记录）
- ✅ `t_consumable_stock_log` （库存变动日志）

---

## 快速修复脚本

如果您希望快速修复，可以执行以下操作：

### 1. 自动添加路由（推荐手动操作，更安全）

```bash
# 备份路由文件
cp frontend/src/router/index.js frontend/src/router/index.js.bak

# 使用文本编辑器打开 frontend/src/router/index.js
# 按照上述步骤 1 的描述添加路由配置
```

### 2. 验证后端 API 是否正常

```bash
# 测试待审批列表接口
curl -X GET "http://localhost:8080/api/consumable-reservation/pending?page=1&size=10" \
  -H "Authorization: Bearer YOUR_TOKEN"

# 测试审批接口
curl -X PUT "http://localhost:8080/api/consumable-reservation/1/approve?approved=true&comment=同意" \
  -H "Authorization: Bearer YOUR_TOKEN"
```

---

## 联系支持

如果修复后仍有问题，请提供以下信息：

1. **浏览器控制台错误截图**
2. **Network 标签中的请求和响应**
3. **后端日志**：`logs/lab-resource.log`
4. **当前路由配置**：`frontend/src/router/index.js` 相关内容

---

**文档创建时间**: 2026-03-29  
**版本**: v1.0  
**作者**: 飞算 AI 编程助手
