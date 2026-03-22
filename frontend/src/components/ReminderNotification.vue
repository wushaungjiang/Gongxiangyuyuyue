<template>
  <div class="reminder-container">
    <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="reminder-badge">
      <el-button :icon="Bell" circle @click="showReminders = true" />
    </el-badge>
    
    <el-drawer
      v-model="showReminders"
      title="预约提醒"
      direction="rtl"
      size="400px"
    >
      <el-tabs v-model="activeTab">
        <el-tab-pane label="即将到期" name="upcoming">
          <div v-if="upcomingReminders.length === 0" class="empty-text">
            暂无即将到期的预约
          </div>
          <div v-else>
            <el-card
              v-for="reminder in upcomingReminders"
              :key="reminder.id"
              class="reminder-card"
              shadow="hover"
            >
              <div class="reminder-header">
                <el-tag :type="getReminderType(reminder.minutesLeft)">
                  {{ reminder.resourceName }}
                </el-tag>
                <span class="time-left">{{ formatTimeLeft(reminder.minutesLeft) }}</span>
              </div>
              <div class="reminder-content">
                <p><strong>预约时段：</strong></p>
                <p>{{ reminder.startTime }} ~ {{ reminder.endTime }}</p>
              </div>
              <div class="reminder-actions">
                <el-button
                  size="small"
                  type="primary"
                  @click="handleExtend(reminder)"
                >
                  延长时间
                </el-button>
                <el-button
                  size="small"
                  @click="handleComplete(reminder)"
                >
                  完成使用
                </el-button>
              </div>
            </el-card>
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="已超时" name="overdue">
          <div v-if="overdueReminders.length === 0" class="empty-text">
            暂无超时的预约
          </div>
          <div v-else>
            <el-card
              v-for="reminder in overdueReminders"
              :key="reminder.id"
              class="reminder-card overdue"
              shadow="hover"
            >
              <div class="reminder-header">
                <el-tag type="danger">{{ reminder.resourceName }}</el-tag>
                <span class="time-left overdue-text">
                  已超时 {{ formatTimeLeft(Math.abs(reminder.minutesLeft)) }}
                </span>
              </div>
              <div class="reminder-content">
                <p><strong>预约时段：</strong></p>
                <p>{{ reminder.startTime }} ~ {{ reminder.endTime }}</p>
              </div>
              <div class="reminder-actions">
                <el-button
                  size="small"
                  type="danger"
                  @click="handleComplete(reminder)"
                >
                  立即结束
                </el-button>
              </div>
            </el-card>
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="待审核" name="pending">
          <div v-if="pendingReminders.length === 0" class="empty-text">
            暂无待审核的预约
          </div>
          <div v-else>
            <el-card
              v-for="reminder in pendingReminders"
              :key="reminder.id"
              class="reminder-card"
              shadow="hover"
            >
              <div class="reminder-header">
                <el-tag type="warning">{{ reminder.resourceName }}</el-tag>
                <span class="apply-time">申请时间：{{ reminder.applyTime }}</span>
              </div>
              <div class="reminder-content">
                <p><strong>预约时段：</strong></p>
                <p>{{ reminder.startTime }} ~ {{ reminder.endTime }}</p>
              </div>
            </el-card>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-drawer>
    
    <!-- 延长时间对话框 -->
    <el-dialog
      v-model="showExtendDialog"
      title="延长时间"
      width="400px"
    >
      <el-form :model="extendForm" label-width="100px">
        <el-form-item label="延长时间">
          <el-input-number
            v-model="extendForm.extendMinutes"
            :min="30"
            :max="180"
            :step="30"
          />
          <span style="margin-left: 10px">分钟</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showExtendDialog = false">取消</el-button>
        <el-button type="primary" :loading="extending" @click="submitExtend">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Bell } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { 
  getReminders, 
  extendReservation, 
  completeReservation,
  markReminderRead 
} from '@/api/reminder'

const showReminders = ref(false)
const activeTab = ref('upcoming')
const reminders = ref([])
const showExtendDialog = ref(false)
const extending = ref(false)
const currentReminder = ref(null)
const extendForm = ref({
  extendMinutes: 30
})

// 未读数量
const unreadCount = computed(() => {
  return reminders.value.filter(r => !r.isRead).length
})

// 即将到期的提醒
const upcomingReminders = computed(() => {
  return reminders.value.filter(r => r.minutesLeft > 0 && r.minutesLeft <= 30)
})

// 已超时的提醒
const overdueReminders = computed(() => {
  return reminders.value.filter(r => r.minutesLeft < 0)
})

// 待审核的提醒
const pendingReminders = computed(() => {
  return reminders.value.filter(r => r.status === 'PENDING')
})

// 获取提醒列表
const fetchReminders = async () => {
  try {
    const res = await getReminders()
    reminders.value = res.data || []
  } catch (error) {
    console.error('获取提醒失败', error)
  }
}

// 格式化剩余时间
const formatTimeLeft = (minutes) => {
  if (minutes < 60) {
    return `${minutes}分钟`
  }
  const hours = Math.floor(minutes / 60)
  const mins = minutes % 60
  return mins > 0 ? `${hours}小时${mins}分钟` : `${hours}小时`
}

// 获取提醒类型
const getReminderType = (minutesLeft) => {
  if (minutesLeft <= 10) return 'danger'
  if (minutesLeft <= 20) return 'warning'
  return 'info'
}

// 延长时间
const handleExtend = (reminder) => {
  currentReminder.value = reminder
  extendForm.value.extendMinutes = 30
  showExtendDialog.value = true
}

// 提交延长时间
const submitExtend = async () => {
  extending.value = true
  try {
    await extendReservation(currentReminder.value.id, extendForm.value)
    ElMessage.success('延长时间成功')
    showExtendDialog.value = false
    fetchReminders()
  } catch (error) {
    ElMessage.error('延长时间失败')
  } finally {
    extending.value = false
  }
}

// 完成使用
const handleComplete = async (reminder) => {
  try {
    await completeReservation(reminder.id)
    ElMessage.success('已完成使用')
    fetchReminders()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

// 标记已读
const handleMarkRead = async (reminderId) => {
  try {
    await markReminderRead(reminderId)
    fetchReminders()
  } catch (error) {
    console.error('标记已读失败', error)
  }
}

onMounted(() => {
  fetchReminders()
  // 每5分钟刷新一次
  setInterval(fetchReminders, 5 * 60 * 1000)
})
</script>

<style scoped>
.reminder-badge {
  margin-right: 10px;
}

.reminder-card {
  margin-bottom: 15px;
}

.reminder-card.overdue {
  border-left: 3px solid #f56c6c;
}

.reminder-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.time-left {
  color: #409eff;
  font-weight: bold;
}

.overdue-text {
  color: #f56c6c;
}

.reminder-content {
  margin-bottom: 10px;
  font-size: 14px;
  color: #606266;
}

.reminder-content p {
  margin: 5px 0;
}

.reminder-actions {
  text-align: right;
}

.empty-text {
  text-align: center;
  color: #909399;
  padding: 20px;
}

.apply-time {
  font-size: 12px;
  color: #909399;
}
</style>