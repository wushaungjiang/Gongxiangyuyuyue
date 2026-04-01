<template>
  <div class="overtime-reminder">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>超时提醒</span>
          <div class="header-actions">
            <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="badge-item">
              <el-button @click="handleMarkAllRead" :disabled="unreadCount === 0">
                全部已读
              </el-button>
            </el-badge>
          </div>
        </div>
      </template>

      <!-- 筛选栏 -->
      <el-form :inline="true" :model="queryParams" class="filter-form">
        <el-form-item label="提醒状态">
          <el-select v-model="queryParams.isRead" placeholder="全部" clearable @change="handleQuery">
            <el-option label="未读" :value="false" />
            <el-option label="已读" :value="true" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 提醒列表 -->
      <el-table :data="reminderList" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="reservationId" label="预约ID" width="100" />
        <el-table-column prop="resourceName" label="资源名称" />
        <el-table-column prop="reminderType" label="提醒类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getReminderTypeTag(row.reminderType)">
              {{ getReminderTypeText(row.reminderType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="message" label="提醒内容" show-overflow-tooltip />
        <el-table-column prop="createTime" label="提醒时间" width="180" />
        <el-table-column prop="isRead" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.isRead ? 'success' : 'danger'">
              {{ row.isRead ? '已读' : '未读' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleViewReservation(row)">查看预约</el-button>
            <el-button link type="primary" @click="handleMarkRead(row)" v-if="!row.isRead">
              标记已读
            </el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="getList"
        @current-change="getList"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  getUnreadReminders, 
  getAllReminders, 
  markAsRead, 
  markAllAsRead, 
  getUnreadCount,
  deleteReminder 
} from '@/api/overtimeReminder'

const router = useRouter()
const loading = ref(false)
const reminderList = ref([])
const total = ref(0)
const unreadCount = ref(0)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  isRead: null
})

// 获取提醒列表
const getList = async () => {
  loading.value = true
  try {
    const userId = localStorage.getItem('userId')
    const res = await getAllReminders(userId)
    
    // 前端分页
    let list = res.data || []
    if (queryParams.isRead !== null && queryParams.isRead !== undefined) {
      list = list.filter(item => item.isRead === queryParams.isRead)
    }
    
    total.value = list.length
    const start = (queryParams.pageNum - 1) * queryParams.pageSize
    const end = start + queryParams.pageSize
    reminderList.value = list.slice(start, end)
  } catch (error) {
    ElMessage.error('获取提醒列表失败')
  } finally {
    loading.value = false
  }
}

// 获取未读数量
const getUnreadCountData = async () => {
  try {
    const userId = localStorage.getItem('userId')
    const res = await getUnreadCount(userId)
    unreadCount.value = res.data
  } catch (error) {
    console.error('获取未读数量失败')
  }
}

// 查询
const handleQuery = () => {
  queryParams.pageNum = 1
  getList()
}

// 重置
const resetQuery = () => {
  queryParams.isRead = null
  handleQuery()
}

// 查看预约
const handleViewReservation = (row) => {
  router.push({
    path: '/my-reservations',
    query: { id: row.reservationId }
  })
}

// 标记已读
const handleMarkRead = async (row) => {
  try {
    await markAsRead(row.id)
    ElMessage.success('已标记为已读')
    getList()
    getUnreadCountData()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

// 全部标记已读
const handleMarkAllRead = async () => {
  try {
    await ElMessageBox.confirm('确定将所有提醒标记为已读吗？', '提示', {
      type: 'warning'
    })
    const userId = localStorage.getItem('userId')
    await markAllAsRead(userId)
    ElMessage.success('已全部标记为已读')
    getList()
    getUnreadCountData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该提醒吗？', '提示', {
      type: 'warning'
    })
    await deleteReminder(row.id)
    ElMessage.success('删除成功')
    getList()
    getUnreadCountData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

// 获取提醒类型标签
const getReminderTypeTag = (type) => {
  const tagMap = {
    overtime: 'danger',
    upcoming: 'warning',
    expired: 'info'
  }
  return tagMap[type] || 'info'
}

// 获取提醒类型文本
const getReminderTypeText = (type) => {
  const textMap = {
    overtime: '超时',
    upcoming: '即将到期',
    expired: '已过期'
  }
  return textMap[type] || '未知'
}

onMounted(() => {
  getList()
  getUnreadCountData()
})
</script>

<style scoped>
.overtime-reminder {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.badge-item {
  line-height: 1;
}

.filter-form {
  margin-bottom: 20px;
}

.el-pagination {
  margin-top: 20px;
  justify-content: flex-end;
}
</style>