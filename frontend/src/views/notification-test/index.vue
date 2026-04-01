<template>
  <div class="notification-test-page">
    <el-row :gutter="20">
      <!-- WebSocket 连接状态 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>WebSocket 连接测试</span>
              <el-tag :type="connected ? 'success' : 'danger'">
                {{ connected ? '已连接' : '未连接' }}
              </el-tag>
            </div>
          </template>

          <el-form label-width="120px">
            <el-form-item label="WebSocket URL">
              <el-input v-model="wsUrl" placeholder="ws://localhost:8080/ws/notification">
                <template #append>
                  <el-button @click="handleConnect" :disabled="connected">
                    连接
                  </el-button>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item label="用户ID">
              <el-input v-model="userId" placeholder="请输入用户ID" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleConnect" :disabled="connected">
                连接 WebSocket
              </el-button>
              <el-button type="danger" @click="handleDisconnect" :disabled="!connected">
                断开连接
              </el-button>
            </el-form-item>
          </el-form>

          <el-divider />

          <div class="connection-info">
            <h4>连接信息</h4>
            <p><strong>状态：</strong>{{ connected ? '已连接' : '未连接' }}</p>
            <p><strong>连接时间：</strong>{{ connectTime || '-' }}</p>
            <p><strong>接收消息数：</strong>{{ messageCount }}</p>
            <p><strong>会话ID：</strong>{{ sessionId || '-' }}</p>
          </div>
        </el-card>
      </el-col>

      <!-- 发送测试消息 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>发送测试消息</span>
          </template>

          <el-form :model="messageForm" label-width="120px">
            <el-form-item label="消息类型">
              <el-select v-model="messageForm.type" placeholder="请选择消息类型">
                <el-option label="预约提醒" value="RESERVATION_REMINDER" />
                <el-option label="审批通知" value="APPROVAL_NOTIFICATION" />
                <el-option label="系统公告" value="SYSTEM_ANNOUNCEMENT" />
                <el-option label="维护提醒" value="MAINTENANCE_REMINDER" />
                <el-option label="库存预警" value="STOCK_WARNING" />
                <el-option label="违规警告" value="VIOLATION_WARNING" />
                <el-option label="自定义消息" value="CUSTOM" />
              </el-select>
            </el-form-item>
            <el-form-item label="消息标题">
              <el-input v-model="messageForm.title" placeholder="请输入消息标题" />
            </el-form-item>
            <el-form-item label="消息内容">
              <el-input
                v-model="messageForm.content"
                type="textarea"
                :rows="4"
                placeholder="请输入消息内容"
              />
            </el-form-item>
            <el-form-item label="优先级">
              <el-radio-group v-model="messageForm.priority">
                <el-radio label="low">低</el-radio>
                <el-radio label="normal">普通</el-radio>
                <el-radio label="high">高</el-radio>
                <el-radio label="urgent">紧急</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="目标用户">
              <el-radio-group v-model="messageForm.targetType">
                <el-radio label="self">仅自己</el-radio>
                <el-radio label="specific">指定用户</el-radio>
                <el-radio label="broadcast">广播所有用户</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item v-if="messageForm.targetType === 'specific'" label="用户ID">
              <el-input v-model="messageForm.targetUserId" placeholder="请输入目标用户ID" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSendMessage" :disabled="!connected">
                发送消息
              </el-button>
              <el-button @click="handleClearMessage">
                清空
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>

    <!-- 消息记录 -->
    <el-card style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span>消息记录</span>
          <div class="header-actions">
            <el-button type="danger" @click="handleClearMessages">
              清空记录
            </el-button>
          </div>
        </div>
      </template>

      <el-table :data="messages" stripe border max-height="400">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="type" label="消息类型" width="150" />
        <el-table-column prop="title" label="消息标题" min-width="200" />
        <el-table-column prop="content" label="消息内容" min-width="250" show-overflow-tooltip />
        <el-table-column prop="priority" label="优先级" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getPriorityTag(row.priority)">
              {{ getPriorityText(row.priority) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="time" label="接收时间" width="160" />
        <el-table-column label="操作" width="120" align="center">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleViewMessage(row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 消息详情对话框 -->
    <el-dialog
      v-model="messageDetailVisible"
      title="消息详情"
      width="600px"
    >
      <el-descriptions v-if="currentMessage" :column="1" border>
        <el-descriptions-item label="消息类型">
          {{ currentMessage.type }}
        </el-descriptions-item>
        <el-descriptions-item label="消息标题">
          {{ currentMessage.title }}
        </el-descriptions-item>
        <el-descriptions-item label="消息内容">
          <div style="white-space: pre-wrap;">{{ currentMessage.content }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="优先级">
          <el-tag :type="getPriorityTag(currentMessage.priority)">
            {{ getPriorityText(currentMessage.priority) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="接收时间">
          {{ currentMessage.time }}
        </el-descriptions-item>
        <el-descriptions-item v-if="currentMessage.data" label="附加数据">
          <el-input
            :model-value="JSON.stringify(currentMessage.data, null, 2)"
            type="textarea"
            :rows="5"
            readonly
          />
        </el-descriptions-item>
      </el-descriptions>

      <template #footer>
        <el-button @click="messageDetailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import { useNotification } from '@/utils/notification'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const wsUrl = ref('ws://localhost:8080/ws/notification')
const userId = ref(userStore.userInfo?.id || '')
const connected = ref(false)
const connectTime = ref('')
const messageCount = ref(0)
const sessionId = ref('')
const messages = ref([])
const messageDetailVisible = ref(false)
const currentMessage = ref(null)

const messageForm = reactive({
  type: 'CUSTOM',
  title: '',
  content: '',
  priority: 'normal',
  targetType: 'self',
  targetUserId: ''
})

let ws = null

// 获取优先级标签
const getPriorityTag = (priority) => {
  const tags = {
    low: 'info',
    normal: '',
    high: 'warning',
    urgent: 'danger'
  }
  return tags[priority] || ''
}

// 获取优先级文本
const getPriorityText = (priority) => {
  const texts = {
    low: '低',
    normal: '普通',
    high: '高',
    urgent: '紧急'
  }
  return texts[priority] || '普通'
}

// 连接 WebSocket
const handleConnect = () => {
  if (!userId.value) {
    ElMessage.warning('请输入用户ID')
    return
  }

  try {
    const url = `${wsUrl.value}?userId=${userId.value}`
    ws = new WebSocket(url)

    ws.onopen = () => {
      connected.value = true
      connectTime.value = new Date().toLocaleString()
      ElMessage.success('WebSocket 连接成功')
    }

    ws.onmessage = (event) => {
      try {
        const message = JSON.parse(event.data)
        handleReceiveMessage(message)
      } catch (error) {
        console.error('解析消息失败:', error)
      }
    }

    ws.onerror = (error) => {
      console.error('WebSocket 错误:', error)
      ElMessage.error('WebSocket 连接错误')
    }

    ws.onclose = () => {
      connected.value = false
      sessionId.value = ''
      ElMessage.info('WebSocket 连接已关闭')
    }
  } catch (error) {
    console.error('连接失败:', error)
    ElMessage.error('连接失败，请重试')
  }
}

// 断开连接
const handleDisconnect = () => {
  if (ws) {
    ws.close()
    ws = null
  }
  connected.value = false
  sessionId.value = ''
}

// 接收消息
const handleReceiveMessage = (message) => {
  messageCount.value++
  
  if (message.sessionId) {
    sessionId.value = message.sessionId
  }

  messages.value.unshift({
    ...message,
    time: new Date().toLocaleString()
  })

  // 显示通知
  ElMessage({
    type: message.priority === 'urgent' ? 'error' : 'info',
    message: message.title,
    duration: 5000
  })
}

// 发送消息
const handleSendMessage = () => {
  if (!messageForm.title || !messageForm.content) {
    ElMessage.warning('请填写消息标题和内容')
    return
  }

  const message = {
    type: messageForm.type,
    title: messageForm.title,
    content: messageForm.content,
    priority: messageForm.priority,
    fromUserId: userId.value,
    timestamp: Date.now()
  }

  if (messageForm.targetType === 'specific') {
    message.toUserId = messageForm.targetUserId
  } else if (messageForm.targetType === 'broadcast') {
    message.broadcast = true
  }

  try {
    ws.send(JSON.stringify(message))
    ElMessage.success('消息发送成功')
  } catch (error) {
    console.error('发送消息失败:', error)
    ElMessage.error('发送失败，请重试')
  }
}

// 清空消息表单
const handleClearMessage = () => {
  messageForm.title = ''
  messageForm.content = ''
  messageForm.priority = 'normal'
  messageForm.targetType = 'self'
  messageForm.targetUserId = ''
}

// 清空消息记录
const handleClearMessages = () => {
  messages.value = []
  messageCount.value = 0
}

// 查看消息详情
const handleViewMessage = (row) => {
  currentMessage.value = row
  messageDetailVisible.value = true
}

onMounted(() => {
  userId.value = userStore.userInfo?.id || ''
})

onBeforeUnmount(() => {
  handleDisconnect()
})
</script>

<style lang="scss" scoped>
.notification-test-page {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    .header-actions {
      display: flex;
      gap: 10px;
    }
  }
  
  .connection-info {
    h4 {
      margin-bottom: 15px;
      color: #303133;
    }
    
    p {
      margin: 10px 0;
      color: #606266;
      
      strong {
        display: inline-block;
        width: 100px;
      }
    }
  }
}
</style>