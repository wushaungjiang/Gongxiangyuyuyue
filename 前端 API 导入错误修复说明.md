# 前端 API 导入错误修复说明

##  问题描述

启动前端项目时出现以下错误：

```
SyntaxError: The requested module '/src/api/equipment.js?t=1774685921337' does not provide an export named 'getEquipmentList' (at index.vue:189:10)
```

## 🔍 错误原因

在多个 Vue 组件文件中导入了 `getEquipmentList` 函数，但 `frontend/src/api/equipment.js` 文件中实际导出的函数名是 `listEquipment`，导致导入失败。

### 受影响的文件

1. `frontend/src/views/student/reservation/components/EquipmentReservation.vue` (第 142, 189 行)
2. `frontend/src/views/teacher/equipment-manage/index.vue` (第 182, 267 行)
3. `frontend/src/views/equipment/index.vue` (第 162, 239 行)
4. `frontend/src/views/dashboard/index.vue` (第 189, 272 行)
5. `frontend/src/views/equipment-repair/index.vue` (第 154, 225 行)
6. `frontend/src/equipment/index.vue` (第 175, 248 行)

## 🔧 修复方案

### 方案一：添加别名导出（推荐）✅

在 `frontend/src/api/equipment.js` 中添加一个别名导出，使 `getEquipmentList` 指向 `listEquipment`。

**修改文件**: `frontend/src/api/equipment.js`

**添加内容**（在第 11 行后）：

```javascript
// 别名：兼容旧代码
export const getEquipmentList = listEquipment
```

**优点**：
- ✅ 无需修改多个文件
- ✅ 保持向后兼容
- ✅ 最小化代码变更
- ✅ 降低出错风险

### 方案二：修改所有导入（不推荐）

将所有使用 `getEquipmentList` 的文件改为导入 `listEquipment`。

**缺点**：
- ❌ 需要修改 6 个文件
- ❌ 工作量大
- ❌ 容易遗漏
- ❌ 增加测试成本

## ✅ 已实施的修复

采用**方案一**，在 `frontend/src/api/equipment.js` 中添加了别名导出：

```javascript
// 查询设备列表（分页）
export function listEquipment(params) {
  return request({
    url: '/api/equipment/list',
    method: 'get',
    params
  })
}

// 别名：兼容旧代码
export const getEquipmentList = listEquipment
```

## 🧪 验证步骤

### 1. 重启前端开发服务器

```bash
cd E:\aaaruanjian\Gongxiangyuyue\frontend
npm run dev
```

### 2. 检查控制台

确保没有以下错误：
- ❌ `does not provide an export named 'getEquipmentList'`
- ❌ `Unexpected error when starting the router`

### 3. 测试相关页面

访问以下页面验证功能正常：

#### 设备管理相关
- **设备列表**: http://localhost:5173/equipment
- **设备管理（教师）**: http://localhost:5173/teacher/equipment-manage
- **设备报修**: http://localhost:5173/equipment-repair
- **仪表盘**: http://localhost:5173/dashboard
- **学生设备预约**: http://localhost:5173/student/reservation/equipment

#### 验证功能
- ✅ 页面正常加载
- ✅ 设备列表数据显示
- ✅ 分页功能正常
- ✅ 搜索筛选功能正常
- ✅ 无控制台错误

## 📊 API 函数对照表

| 导出名称 | 实际函数 | 用途 | 状态 |
|---------|---------|------|------|
| `listEquipment` | `listEquipment` | 官方标准命名 | ✅ |
| `getEquipmentList` | `listEquipment` (别名) | 兼容旧代码 | ✅ |
| `getAvailableEquipmentPage` | `getAvailableEquipmentPage` | 可用设备查询 | ✅ |
| `getEquipment` | `getEquipment` | 单个设备详情 | ✅ |

## 🎯 最佳实践建议

### 1. 新代码使用标准命名

在新编写的代码中，建议使用 `listEquipment` 而不是 `getEquipmentList`：

```javascript
// ✅ 推荐
import { listEquipment } from '@/api/equipment'

// ️ 旧代码兼容（可用但不推荐用于新代码）
import { getEquipmentList } from '@/api/equipment'
```

### 2. 统一命名规范

建议在后续开发中统一使用以下命名规范：

- **列表查询**: `listXxx(params)` 
- **详情查询**: `getXxx(id)`
- **可用资源**: `getAvailableXxxPage(params)`
- **新增**: `addXxx(data)`
- **修改**: `updateXxx(id, data)`
- **删除**: `deleteXxx(id)`

### 3. API 文件结构

每个 API 文件应包含：
- ✅ 标准 CRUD 函数
- ✅ 业务特定函数
- ✅ 必要的别名（用于向后兼容）
- ✅ 清晰的注释说明

##  相关文件

### API 文件
- `frontend/src/api/equipment.js` - 设备相关 API
- `frontend/src/api/labRoom.js` - 场地相关 API
- `frontend/src/api/consumable.js` - 耗材相关 API

### 使用文件
- `frontend/src/views/equipment/index.vue`
- `frontend/src/views/teacher/equipment-manage/index.vue`
- `frontend/src/views/student/reservation/components/EquipmentReservation.vue`
- `frontend/src/views/equipment-repair/index.vue`
- `frontend/src/views/dashboard/index.vue`
- `frontend/src/equipment/index.vue`

## ⚠️ 注意事项

1. **热更新**: 修改 API 文件后，Vite 通常会自动热更新，但如果仍有错误，请重启开发服务器。

2. **缓存清理**: 如果修改后仍有问题，尝试清理浏览器缓存或使用无痕模式。

3. **依赖检查**: 确保已安装所有依赖：
   ```bash
   npm install
   ```

4. **后端服务**: 确保后端服务已启动（端口 8080），否则 API 调用会失败。

##  修复完成

现在前端项目应该可以正常启动和运行了。所有使用 `getEquipmentList` 的代码都将正常工作。

### 快速启动命令

```bash
# 进入前端目录
cd E:\aaaruanjian\Gongxiangyuyue\frontend

# 安装依赖（如果需要）
npm install

# 启动开发服务器
npm run dev
```

### 访问地址

- **前端首页**: http://localhost:5173
- **设备管理**: http://localhost:5173/equipment
- **后端 API**: http://localhost:8080
- **API 文档**: http://localhost:8080/swagger-ui.html

---

**修复时间**: 2026-03-28  
**修复方式**: 添加 API 别名导出  
**影响范围**: 所有使用 `getEquipmentList` 的组件
