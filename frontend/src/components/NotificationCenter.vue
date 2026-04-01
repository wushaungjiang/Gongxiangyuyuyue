<template>
  <div class="notification-center">
    <!-- 通知图标 -->
    <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="notification-badge">
      <el-icon class="notification-icon" @click="showNotifications = !showNotifications">
        <Bell />
      </el-icon>
    </el-badge>

    <!-- 通知列表弹出框 -->
    <el-drawer
      v-model="showNotifications"
      title="消息通知"
      direction="rtl"
      size="400px"
      :before-close="handleClose"
    >
      <div class="notification-header">
        <el-button type="primary" size="small" @click="markAllAsRead" :disabled="unreadCount === 0">
          全部已读
        </el-button>
        <el-button size="small" @click="clearAllNotifications" :disabled="notifications.length === 0">
          清空通知
        </el-button>
      </div>

      <el-scrollbar class="notification-list">
        <el-empty v-if="notifications.length === 0" description="暂无通知" />
        
        <div
          v-for="notification in notifications"
          :key="notification.id"
          class="notification-item"
          :class="{ unread: !notification.isRead }"
          @click="handleNotificationClick(notification)"
        >
          <div class="notification-icon-wrapper">
            <el-icon :size="24" :color="getNotificationColor(notification.type)">
              <component :is="getNotificationIcon(notification.type)" />
            </el-icon>
          </div>
          <div class="notification-content">
            <div class="notification-title">{{ notification.title }}</div>
            <div class="notification-message">{{ notification.message }}</div>
            <div class="notification-time">{{ formatTime(notification.createTime) }}</div>
          </div>
          <el-icon class="delete-icon" @click.stop="deleteNotification(notification.id)">
            <Close />
          </el-icon>
        </div>
      </el-scrollbar>
    </el-drawer>

    <!-- 通知详情弹窗 -->
    <el-dialog
      v-model="showDetail"
      :title="currentNotification?.title"
      width="500px"
    >
      <div v-if="currentNotification" class="notification-detail">
        <div class="detail-row">
          <span class="label">通知类型：</span>
          <el-tag :type="getNotificationTagType(currentNotification.type)">
            {{ getNotificationTypeText(currentNotification.type) }}
          </el-tag>
        </div>
        <div class="detail-row">
          <span class="label">通知内容：</span>
          <p>{{ currentNotification.message }}</p>
        </div>
        <div class="detail-row">
          <span class="label">通知时间：</span>
          <span>{{ formatTime(currentNotification.createTime) }}</span>
        </div>
      </div>
      <template #footer>
        <el-button @click="showDetail = false">关闭</el-button>
        <el-button 
          v-if="currentNotification?.link" 
          type="primary" 
          @click="handleNavigate(currentNotification.link)"
        >
          查看详情
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Bell, Close, Calendar, Document, Warning, 
  ChatDotRound, Tools, CircleCheck 
} from '@element-plus/icons-vue'
import notificationWS from '@/utils/notification'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const showNotifications = ref(false)
const showDetail = ref(false)
const currentNotification = ref(null)
const notifications = ref([])

// 未读消息数量
const unreadCount = computed(() => {
  return notifications.value.filter(n => !n.isRead).length
})

// 获取通知图标
const getNotificationIcon = (type) => {
  const icons = {
    reservation: Calendar,
    approval: Document,
    warning: Warning,
    system: ChatDotRound,
    maintenance: Tools,
    default: CircleCheck
  }
  return icons[type] || icons.default
}

// 获取通知颜色
const getNotificationColor = (type) => {
  const colors = {
    reservation: '#409EFF',
    approval: '#67C23A',
    warning: '#E6A23C',
    system: '#909399',
    maintenance: '#F56C6C',
    default: '#409EFF'
  }
  return colors[type] || colors.default
}

// 获取通知标签类型
const getNotificationTagType = (type) => {
  const types = {
    reservation: 'primary',
    approval: 'success',
    warning: 'warning',
    system: 'info',
    maintenance: 'danger',
    default: 'primary'
  }
  return types[type] || types.default
}

// 获取通知类型文本
const getNotificationTypeText = (type) => {
  const texts = {
    reservation: '预约通知',
    approval: '审批通知',
    warning: '预警通知',
    system: '系统通知',
    maintenance: '维护通知',
    default: '其他通知'
  }
  return texts[type] || texts.default
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  
  // 1分钟内
  if (diff < 60000) {
    return '刚刚'
  }
  // 1小时内
  if (diff < 3600000) {
    return `${Math.floor(diff / 60000)}分钟前`
  }
  // 今天内
  if (date.toDateString() === now.toDateString()) {
    return `今天 ${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`
  }
  // 昨天
  const yesterday = new Date(now)
  yesterday.setDate(yesterday.getDate() - 1)
  if (date.toDateString() === yesterday.toDateString()) {
    return `昨天 ${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`
  }
  // 其他
  return `${date.getMonth() + 1}/${date.getDate()} ${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`
}

// 处理通知点击
const handleNotificationClick = (notification) => {
  currentNotification.value = notification
  showDetail.value = true
  
  // 标记为已读
  if (!notification.isRead) {
    notification.isRead = true
    saveNotifications()
  }
}

// 删除通知
const deleteNotification = (id) => {
  const index = notifications.value.findIndex(n => n.id === id)
  if (index > -1) {
    notifications.value.splice(index, 1)
    saveNotifications()
  }
}

// 全部标记为已读
const markAllAsRead = () => {
  notifications.value.forEach(n => n.isRead = true)
  saveNotifications()
  ElMessage.success('已全部标记为已读')
}

// 清空所有通知
const clearAllNotifications = () => {
  ElMessageBox.confirm('确定要清空所有通知吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    notifications.value = []
    saveNotifications()
    ElMessage.success('已清空所有通知')
  }).catch(() => {})
}

// 导航到链接
const handleNavigate = (link) => {
  showDetail.value = false
  showNotifications.value = false
  router.push(link)
}

// 关闭抽屉
const handleClose = (done) => {
  done()
}

// 保存通知到本地存储
const saveNotifications = () => {
  localStorage.setItem('notifications', JSON.stringify(notifications.value))
}

// 加载通知
const loadNotifications = () => {
  const saved = localStorage.getItem('notifications')
  if (saved) {
    notifications.value = JSON.parse(saved)
  }
}

// 初始化 WebSocket 连接
const initWebSocket = () => {
  const token = userStore.token
  if (!token) return

  // 连接 WebSocket
  notificationWS.connect(token)

  // 监听新通知
  notificationWS.on('notification', (data) => {
    // 添加新通知到列表顶部
    notifications.value.unshift({
      id: Date.now(),
      type: data.type || 'default',
      title: data.title,
      message: data.message,
      link: data.link,
      createTime: new Date().toISOString(),
      isRead: false
    })
    
    // 保存通知
    saveNotifications()
    
    // 显示桌面通知
    showDesktopNotification(data.title, data.message)
  })

  // 监听预约通知
  notificationWS.on('reservation', (data) => {
    handleNewNotification('reservation', data)
  })

  // 监听审批通知
  notificationWS.on('approval', (data) => {
    handleNewNotification('approval', data)
  })

  // 监听系统通知
  notificationWS.on('system', (data) => {
    handleNewNotification('system', data)
  })
}

// 处理新通知
const handleNewNotification = (type, data) => {
  notifications.value.unshift({
    id: Date.now(),
    type: type,
    title: data.title,
    message: data.message,
    link: data.link,
    createTime: new Date().toISOString(),
    isRead: false
  })
  
  saveNotifications()
  showDesktopNotification(data.title, data.message)
}

// 显示桌面通知
const showDesktopNotification = (title, message) => {
  // 浏览器通知
  if (Notification.permission === 'granted') {
    new Notification(title, {
      body: message,
      icon: '/logo.png'
    })
  } else if (Notification.permission !== 'denied') {
    Notification.requestPermission().then(permission => {
      if (permission === 'granted') {
        new Notification(title, {
          body: message,
          icon: '/logo.png'
        })
      }
    })
  }
  
  // Element Plus 消息提示
  ElMessage.info({
    message: `${title}: ${message}`,
    duration: 5000,
    showClose: true
  })
}

onMounted(() => {
  loadNotifications()
  initWebSocket()
  
  // 请求浏览器通知权限
  if (Notification.permission === 'default') {
    Notification.requestPermission()
  }
})

onUnmounted(() => {
  notificationWS.close()
})
</script>

<style lang="scss" scoped>
.notification-center {
  display: inline-block;
  margin-right: 20px;
  
  .notification-badge {
    cursor: pointer;
    
    .notification-icon {
      font-size: 20px;
      color: #606266;
      transition: color 0.3s;
      
      &:hover {
        color: #409EFF;
      }
    }
  }
}

.notification-header {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px solid #EBEEF5;
}

.notification-list {
  height: calc(100vh - 200px);
}

.notification-item {
  display: flex;
  align-items: flex-start;
  padding: 15px;
  margin-bottom: 10px;
  background: #fff;
  border-radius: 8px;
  border: 1px solid #EBEEF5;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
  
  &:hover {
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
    transform: translateY(-2px);
  }
  
  &.unread {
    background: #F0F9FF;
    border-left: 3px solid #409EFF;
  }
  
  .notification-icon-wrapper {
    flex-shrink: 0;
    margin-right: 12px;
  }
  
  .notification-content {
    flex: 1;
    min-width: 0;
    
    .notification-title {
      font-size: 14px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 5px;
    }
    
    .notification-message {
      font-size: 13px;
      color: #606266;
      margin-bottom: 5px;
      overflow: hidden;
      text-overflow: ellipsis;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
    }
    
    .notification-time {
      font-size: 12px;
      color: #909399;
    }
  }
  
  .delete-icon {
    position: absolute;
    top: 10px;
    right: 10px;
    font-size: 16px;
    color: #909399;
    opacity: 0;
    transition: opacity 0.3s;
    
    &:hover {
      color: #F56C6C;
    }
  }
  
  &:hover .delete-icon {
    opacity: 1;
  }
}

.notification-detail {
  .detail-row {
    margin-bottom: 20px;
    
    .label {
      display: block;
      font-weight: 600;
      color: #606266;
      margin-bottom: 8px;
    }
    
    p {
      color: #303133;
      line-height: 1.6;
      margin: 0;
    }
  }
}
</style>