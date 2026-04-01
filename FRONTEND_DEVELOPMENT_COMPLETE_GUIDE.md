# 前端开发完整指南

## 📋 目录

1. [技术栈](#技术栈)
2. [项目结构](#项目结构)
3. [环境配置](#环境配置)
4. [API接口对接](#api接口对接)
5. [页面开发](#页面开发)
6. [WebSocket集成](#websocket集成)
7. [状态管理](#状态管理)
8. [路由配置](#路由配置)
9. [组件开发](#组件开发)
10. [测试与部署](#测试与部署)

---

## 技术栈

### 核心框架
- **Vue 3** - 渐进式JavaScript框架
- **TypeScript** - 类型安全
- **Vite** - 快速构建工具

### UI组件库
- **Element Plus** - Vue 3组件库
- **Ant Design Vue** - 备选方案

### 状态管理
- **Pinia** - Vue 3状态管理

### 路由
- **Vue Router 4** - 路由管理

### HTTP请求
- **Axios** - HTTP客户端

### WebSocket
- **原生WebSocket** - 实时通信
- **Socket.io** - 备选方案

### 工具库
- **Day.js** - 日期处理
- **Lodash** - 工具函数
- **ECharts** - 图表库

---

## 项目结构

```
frontend/
├── public/                 # 静态资源
│   └── index.html
├── src/
│   ├── api/               # API接口
│   │   ├── equipment.ts   # 设备相关API
│   │   ├── reservation.ts # 预约相关API
│   │   ├── user.ts        # 用户相关API
│   │   └── statistics.ts  # 统计相关API
│   ├── assets/            # 资源文件
│   │   ├── images/
│   │   └── styles/
│   ├── components/        # 公共组件
│   │   ├── common/        # 通用组件
│   │   ├── layout/        # 布局组件
│   │   └── business/      # 业务组件
│   ├── composables/       # 组合式函数
│   │   ├── useAuth.ts     # 认证相关
│   │   ├── useWebSocket.ts# WebSocket
│   │   └── useCache.ts    # 缓存相关
│   ├── directives/        # 自定义指令
│   ├── router/            # 路由配置
│   │   └── index.ts
│   ├── stores/            # Pinia状态管理
│   │   ├── user.ts        # 用户状态
│   │   ├── equipment.ts   # 设备状态
│   │   └── notification.ts# 通知状态
│   ├── types/             # TypeScript类型定义
│   │   ├── api.d.ts       # API类型
│   │   ├── models.d.ts    # 数据模型
│   │   └── common.d.ts    # 通用类型
│   ├── utils/             # 工具函数
│   │   ├── request.ts     # Axios封装
│   │   ├── auth.ts        # 认证工具
│   │   ├── websocket.ts   # WebSocket工具
│   │   └── format.ts      # 格式化工具
│   ├── views/             # 页面组件
│   │   ├── equipment/     # 设备管理
│   │   ├── reservation/   # 预约管理
│   │   ├── user/          # 用户管理
│   │   ├── statistics/    # 数据统计
│   │   └── login/         # 登录页面
│   ├── App.vue            # 根组件
│   └── main.ts            # 入口文件
├── .env.development       # 开发环境变量
├── .env.production        # 生产环境变量
├── vite.config.ts         # Vite配置
├── tsconfig.json          # TypeScript配置
└── package.json           # 项目依赖
```

---

## 环境配置

### 1. 安装依赖

```bash
# 创建Vue项目
npm create vite@latest frontend -- --template vue-ts

# 进入项目目录
cd frontend

# 安装依赖
npm install

# 安装Element Plus
npm install element-plus @element-plus/icons-vue

# 安装Axios
npm install axios

# 安装Pinia
npm install pinia

# 安装Vue Router
npm install vue-router@4

# 安装Day.js
npm install dayjs

# 安装ECharts
npm install echarts

# 安装Lodash
npm install lodash
npm install @types/lodash -D
```

### 2. 环境变量配置

**.env.development**
```env
VITE_API_BASE_URL=http://localhost:8080/api
VITE_WS_URL=ws://localhost:8080/ws/notification
VITE_APP_TITLE=实验室资源共享系统
```

**.env.production**
```env
VITE_API_BASE_URL=https://api.example.com/api
VITE_WS_URL=wss://api.example.com/ws/notification
VITE_APP_TITLE=实验室资源共享系统
```

### 3. Vite配置

**vite.config.ts**
```typescript
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src')
    }
  },
  server: {
    port: 3000,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/ws': {
        target: 'ws://localhost:8080',
        ws: true
      }
    }
  }
})
```

---

## API接口对接

### 1. Axios封装

**src/utils/request.ts**
```typescript
import axios, { AxiosInstance, AxiosRequestConfig, AxiosResponse } from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

// 创建axios实例
const service: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json;charset=UTF-8'
  }
})

// 请求拦截器
service.interceptors.request.use(
  (config) => {
    const userStore = useUserStore()
    if (userStore.token) {
      config.headers.Authorization = `Bearer ${userStore.token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  (response: AxiosResponse) => {
    const res = response.data
    
    // 如果是文件下载，直接返回
    if (response.config.responseType === 'blob') {
      return response
    }
    
    // 业务状态码判断
    if (res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      
      // 401: 未授权
      if (res.code === 401) {
        const userStore = useUserStore()
        userStore.logout()
        window.location.href = '/login'
      }
      
      return Promise.reject(new Error(res.message || 'Error'))
    }
    
    return res
  },
  (error) => {
    ElMessage.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

// 封装请求方法
export const request = {
  get<T>(url: string, params?: any, config?: AxiosRequestConfig): Promise<T> {
    return service.get(url, { params, ...config })
  },
  
  post<T>(url: string, data?: any, config?: AxiosRequestConfig): Promise<T> {
    return service.post(url, data, config)
  },
  
  put<T>(url: string, data?: any, config?: AxiosRequestConfig): Promise<T> {
    return service.put(url, data, config)
  },
  
  delete<T>(url: string, params?: any, config?: AxiosRequestConfig): Promise<T> {
    return service.delete(url, { params, ...config })
  },
  
  download(url: string, params?: any, filename?: string): Promise<void> {
    return service.get(url, {
      params,
      responseType: 'blob'
    }).then((response: any) => {
      const blob = new Blob([response.data])
      const link = document.createElement('a')
      link.href = window.URL.createObjectURL(blob)
      link.download = filename || 'download.xlsx'
      link.click()
      window.URL.revokeObjectURL(link.href)
    })
  }
}

export default service
```

### 2. API接口定义

**src/api/equipment.ts**
```typescript
import { request } from '@/utils/request'
import type { Equipment, EquipmentQuery, PageResult } from '@/types/models'

export const equipmentApi = {
  // 获取设备列表
  getList(params: EquipmentQuery): Promise<PageResult<Equipment>> {
    return request.get('/equipment/list', params)
  },
  
  // 获取设备详情
  getById(id: number): Promise<Equipment> {
    return request.get(`/equipment/${id}`)
  },
  
  // 创建设备
  create(data: Partial<Equipment>): Promise<Equipment> {
    return request.post('/equipment', data)
  },
  
  // 更新设备
  update(id: number, data: Partial<Equipment>): Promise<Equipment> {
    return request.put(`/equipment/${id}`, data)
  },
  
  // 删除设备
  delete(id: number): Promise<void> {
    return request.delete(`/equipment/${id}`)
  },
  
  // 导出设备列表
  export(params: EquipmentQuery): Promise<void> {
    return request.download('/equipment/export', params, '设备列表.xlsx')
  }
}
```

**src/api/reservation.ts**
```typescript
import { request } from '@/utils/request'
import type { Reservation, ReservationCreate, ReservationQuery, PageResult } from '@/types/models'

export const reservationApi = {
  // 创建预约
  create(data: ReservationCreate): Promise<Reservation> {
    return request.post('/reservation', data)
  },
  
  // 取消预约
  cancel(id: number, reason: string): Promise<void> {
    return request.post(`/reservation/${id}/cancel`, { reason })
  },
  
  // 审批预约
  approve(id: number, approved: boolean, comment: string): Promise<void> {
    return request.post(`/reservation/${id}/approve`, { approved, comment })
  },
  
  // 获取我的预约
  getMyReservations(params: ReservationQuery): Promise<PageResult<Reservation>> {
    return request.get('/reservation/my', params)
  },
  
  // 获取待审批预约
  getPendingApprovals(params: ReservationQuery): Promise<PageResult<Reservation>> {
    return request.get('/reservation/pending', params)
  }
}
```

**src/api/statistics.ts**
```typescript
import { request } from '@/utils/request'
import type { StatisticsOverview, UsageStatistics, DepartmentStatistics } from '@/types/models'

export const statisticsApi = {
  // 获取概览统计
  getOverview(): Promise<StatisticsOverview> {
    return request.get('/statistics/overview')
  },
  
  // 获取使用统计
  getUsageStatistics(startDate: string, endDate: string): Promise<UsageStatistics> {
    return request.get('/statistics/usage', { startDate, endDate })
  },
  
  // 获取院系统计
  getDepartmentStatistics(): Promise<DepartmentStatistics[]> {
    return request.get('/statistics/department')
  },
  
  // 导出统计报表
  exportReport(type: string, params: any): Promise<void> {
    return request.download(`/statistics/export/${type}`, params, `统计报表_${type}.xlsx`)
  }
}
```

---

## WebSocket集成

### 1. WebSocket工具类

**src/utils/websocket.ts**
```typescript
import { ElNotification } from 'element-plus'
import { useNotificationStore } from '@/stores/notification'

export interface WebSocketMessage {
  type: string
  title?: string
  content?: string
  data?: any
  timestamp: number
}

class WebSocketClient {
  private ws: WebSocket | null = null
  private reconnectTimer: number | null = null
  private heartbeatTimer: number | null = null
  private isConnecting: boolean = false
  
  private url: string
  private reconnectAttempts: number = 0
  private maxReconnectAttempts: number = 5
  private reconnectInterval: number = 3000
  private heartbeatInterval: number = 30000
  
  constructor(url: string) {
    this.url = url
  }
  
  // 连接WebSocket
  connect(userId: number): void {
    if (this.ws?.readyState === WebSocket.OPEN || this.isConnecting) {
      return
    }
    
    this.isConnecting = true
    const wsUrl = `${this.url}?userId=${userId}`
    
    try {
      this.ws = new WebSocket(wsUrl)
      
      this.ws.onopen = () => {
        console.log('WebSocket连接成功')
        this.isConnecting = false
        this.reconnectAttempts = 0
        this.startHeartbeat()
      }
      
      this.ws.onmessage = (event) => {
        this.handleMessage(event.data)
      }
      
      this.ws.onerror = (error) => {
        console.error('WebSocket错误:', error)
        this.isConnecting = false
      }
      
      this.ws.onclose = () => {
        console.log('WebSocket连接关闭')
        this.isConnecting = false
        this.stopHeartbeat()
        this.reconnect(userId)
      }
    } catch (error) {
      console.error('WebSocket连接失败:', error)
      this.isConnecting = false
      this.reconnect(userId)
    }
  }
  
  // 断开连接
  disconnect(): void {
    this.stopHeartbeat()
    this.stopReconnect()
    
    if (this.ws) {
      this.ws.close()
      this.ws = null
    }
  }
  
  // 发送消息
  send(message: any): void {
    if (this.ws?.readyState === WebSocket.OPEN) {
      this.ws.send(JSON.stringify(message))
    }
  }
  
  // 处理接收的消息
  private handleMessage(data: string): void {
    try {
      const message: WebSocketMessage = JSON.parse(data)
      const notificationStore = useNotificationStore()
      
      switch (message.type) {
        case 'CONNECTION_ESTABLISHED':
          console.log('WebSocket连接已建立')
          break
          
        case 'PONG':
          // 心跳响应
          break
          
        case 'NOTIFICATION':
          // 普通通知
          this.showNotification(message.title || '通知', message.content || '', 'info')
          notificationStore.addNotification(message)
          break
          
        case 'REMINDER':
          // 提醒消息
          this.showNotification(message.title || '提醒', message.content || '', 'warning')
          notificationStore.addNotification(message)
          break
          
        case 'ANNOUNCEMENT':
          // 系统公告
          this.showNotification(message.title || '公告', message.content || '', 'success')
          notificationStore.addNotification(message)
          break
          
        default:
          console.log('未知消息类型:', message.type)
      }
    } catch (error) {
      console.error('解析WebSocket消息失败:', error)
    }
  }
  
  // 显示通知
  private showNotification(title: string, message: string, type: 'success' | 'warning' | 'info' | 'error'): void {
    ElNotification({
      title,
      message,
      type,
      duration: 5000,
      position: 'top-right'
    })
  }
  
  // 开始心跳
  private startHeartbeat(): void {
    this.heartbeatTimer = window.setInterval(() => {
      this.send({ type: 'PING' })
    }, this.heartbeatInterval)
  }
  
  // 停止心跳
  private stopHeartbeat(): void {
    if (this.heartbeatTimer) {
      clearInterval(this.heartbeatTimer)
      this.heartbeatTimer = null
    }
  }
  
  // 重连
  private reconnect(userId: number): void {
    if (this.reconnectAttempts >= this.maxReconnectAttempts) {
      console.log('达到最大重连次数，停止重连')
      return
    }
    
    this.reconnectTimer = window.setTimeout(() => {
      console.log(`尝试重连 (${this.reconnectAttempts + 1}/${this.maxReconnectAttempts})`)
      this.reconnectAttempts++
      this.connect(userId)
    }, this.reconnectInterval)
  }
  
  // 停止重连
  private stopReconnect(): void {
    if (this.reconnectTimer) {
      clearTimeout(this.reconnectTimer)
      this.reconnectTimer = null
    }
    this.reconnectAttempts = 0
  }
}

// 创建单例
const wsUrl = import.meta.env.VITE_WS_URL
export const webSocketClient = new WebSocketClient(wsUrl)
```

### 2. WebSocket组合式函数

**src/composables/useWebSocket.ts**
```typescript
import { onMounted, onUnmounted } from 'vue'
import { webSocketClient } from '@/utils/websocket'
import { useUserStore } from '@/stores/user'

export function useWebSocket() {
  const userStore = useUserStore()
  
  const connect = () => {
    if (userStore.userId) {
      webSocketClient.connect(userStore.userId)
    }
  }
  
  const disconnect = () => {
    webSocketClient.disconnect()
  }
  
  const send = (message: any) => {
    webSocketClient.send(message)
  }
  
  onMounted(() => {
    connect()
  })
  
  onUnmounted(() => {
    disconnect()
  })
  
  return {
    connect,
    disconnect,
    send
  }
}
```

---

## 状态管理

### 1. 用户状态

**src/stores/user.ts**
```typescript
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { userApi } from '@/api/user'
import type { User, LoginForm } from '@/types/models'

export const useUserStore = defineStore('user', () => {
  // 状态
  const token = ref<string>(localStorage.getItem('token') || '')
  const userInfo = ref<User | null>(null)
  
  // 计算属性
  const isLoggedIn = computed(() => !!token.value)
  const userId = computed(() => userInfo.value?.id)
  const username = computed(() => userInfo.value?.username)
  const realName = computed(() => userInfo.value?.realName)
  const roles = computed(() => userInfo.value?.roles || [])
  
  // 登录
  async function login(loginForm: LoginForm) {
    const res = await userApi.login(loginForm)
    token.value = res.token
    userInfo.value = res.user
    localStorage.setItem('token', res.token)
    localStorage.setItem('userInfo', JSON.stringify(res.user))
  }
  
  // 登出
  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }
  
  // 获取用户信息
  async function getUserInfo() {
    const res = await userApi.getUserInfo()
    userInfo.value = res
    localStorage.setItem('userInfo', JSON.stringify(res))
  }
  
  // 初始化用户信息
  function initUserInfo() {
    const savedUserInfo = localStorage.getItem('userInfo')
    if (savedUserInfo) {
      userInfo.value = JSON.parse(savedUserInfo)
    }
  }
  
  return {
    token,
    userInfo,
    isLoggedIn,
    userId,
    username,
    realName,
    roles,
    login,
    logout,
    getUserInfo,
    initUserInfo
  }
})
```

### 2. 通知状态

**src/stores/notification.ts**
```typescript
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { WebSocketMessage } from '@/utils/websocket'

export const useNotificationStore = defineStore('notification', () => {
  // 状态
  const notifications = ref<WebSocketMessage[]>([])
  const unreadCount = ref<number>(0)
  
  // 计算属性
  const hasUnread = computed(() => unreadCount.value > 0)
  
  // 添加通知
  function addNotification(notification: WebSocketMessage) {
    notifications.value.unshift(notification)
    unreadCount.value++
    
    // 最多保留100条通知
    if (notifications.value.length > 100) {
      notifications.value = notifications.value.slice(0, 100)
    }
  }
  
  // 标记为已读
  function markAsRead(index: number) {
    if (notifications.value[index] && unreadCount.value > 0) {
      unreadCount.value--
    }
  }
  
  // 全部标记为已读
  function markAllAsRead() {
    unreadCount.value = 0
  }
  
  // 清空通知
  function clearNotifications() {
    notifications.value = []
    unreadCount.value = 0
  }
  
  return {
    notifications,
    unreadCount,
    hasUnread,
    addNotification,
    markAsRead,
    markAllAsRead,
    clearNotifications
  }
})
```

---

## 页面开发示例

### 1. 设备列表页面

**src/views/equipment/EquipmentList.vue**
```vue
<template>
  <div class="equipment-list">
    <!-- 搜索表单 -->
    <el-card class="search-card">
      <el-form :model="queryParams" inline>
        <el-form-item label="设备名称">
          <el-input v-model="queryParams.name" placeholder="请输入设备名称" clearable />
        </el-form-item>
        <el-form-item label="设备状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
            <el-option label="正常" value="正常" />
            <el-option label="维修中" value="维修中" />
            <el-option label="已报废" value="已报废" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <!-- 操作按钮 -->
    <el-card class="toolbar-card">
      <el-button type="primary" @click="handleAdd" v-permission="['ADMIN']">
        <el-icon><Plus /></el-icon>
        新增设备
      </el-button>
      <el-button @click="handleExport">
        <el-icon><Download /></el-icon>
        导出
      </el-button>
    </el-card>
    
    <!-- 数据表格 -->
    <el-card class="table-card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="name" label="设备名称" min-width="150" />
        <el-table-column prop="model" label="型号" width="120" />
        <el-table-column prop="brand" label="品牌" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="price" label="价格" width="120">
          <template #default="{ row }">
            ¥{{ row.price?.toLocaleString() }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">查看</el-button>
            <el-button link type="primary" @click="handleEdit(row)" v-permission="['ADMIN']">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)" v-permission="['ADMIN']">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <el-pagination
        v-model:current-page="queryParams.page"
        v-model:page-size="queryParams.size"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Download } from '@element-plus/icons-vue'
import { equipmentApi } from '@/api/equipment'
import type { Equipment, EquipmentQuery } from '@/types/models'

// 数据
const loading = ref(false)
const tableData = ref<Equipment[]>([])
const total = ref(0)

const queryParams = reactive<EquipmentQuery>({
  page: 1,
  size: 10,
  name: '',
  status: ''
})

// 方法
const loadData = async () => {
  loading.value = true
  try {
    const res = await equipmentApi.getList(queryParams)
    tableData.value = res.content
    total.value = res.totalElements
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.page = 1
  loadData()
}

const handleReset = () => {
  queryParams.name = ''
  queryParams.status = ''
  handleSearch()
}

const handleAdd = () => {
  // 跳转到新增页面
  // router.push('/equipment/add')
}

const handleView = (row: Equipment) => {
  // 查看详情
  // router.push(`/equipment/${row.id}`)
}

const handleEdit = (row: Equipment) => {
  // 编辑
  // router.push(`/equipment/${row.id}/edit`)
}

const handleDelete = async (row: Equipment) => {
  try {
    await ElMessageBox.confirm('确定要删除该设备吗？', '提示', {
      type: 'warning'
    })
    
    await equipmentApi.delete(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    // 用户取消或删除失败
  }
}

const handleExport = () => {
  equipmentApi.export(queryParams)
  ElMessage.success('导出成功')
}

const handleSizeChange = (size: number) => {
  queryParams.size = size
  loadData()
}

const handlePageChange = (page: number) => {
  queryParams.page = page
  loadData()
}

const getStatusType = (status: string) => {
  const statusMap: Record<string, string> = {
    '正常': 'success',
    '维修中': 'warning',
    '已报废': 'danger'
  }
  return statusMap[status] || 'info'
}

// 生命周期
onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.equipment-list {
  padding: 20px;
  
  .search-card,
  .toolbar-card,
  .table-card {
    margin-bottom: 20px;
  }
  
  .el-pagination {
    margin-top: 20px;
    justify-content: flex-end;
  }
}
</style>
```

---

## 测试与部署

### 1. 单元测试

**tests/unit/equipment.spec.ts**
```typescript
import { describe, it, expect, vi } from 'vitest'
import { mount } from '@vue/test-utils'
import EquipmentList from '@/views/equipment/EquipmentList.vue'

describe('EquipmentList', () => {
  it('renders properly', () => {
    const wrapper = mount(EquipmentList)
    expect(wrapper.find('.equipment-list').exists()).toBe(true)
  })
})
```

### 2. 构建部署

```bash
# 开发环境运行
npm run dev

# 生产环境构建
npm run build

# 预览构建结果
npm run preview
```

---

## 📚 相关文档

- [Vue 3 官方文档](https://vuejs.org/)
- [Element Plus 文档](https://element-plus.org/)
- [Pinia 文档](https://pinia.vuejs.org/)
- [Vite 文档](https://vitejs.dev/)
- [TypeScript 文档](https://www.typescriptlang.org/)

---

## 🎯 下一步工作

1. **完成页面开发**
   - 设备管理页面
   - 预约管理页面
   - 用户管理页面
   - 统计分析页面

2. **完善功能**
   - 权限控制
   - 表单验证
   - 错误处理
   - 性能优化

3. **测试与优化**
   - 单元测试
   - E2E测试
   - 性能优化
   - 代码审查

4. **部署上线**
   - 环境配置
   - Docker容器化
   - CI/CD流程
   - 监控告警
