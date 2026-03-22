<template>
  <div class="reminder-list">
    <el-empty v-if="reminderList.length === 0" description="暂无提醒" />
    
    <div v-else class="reminder-items">
      <el-card 
        v-for="item in reminderList" 
        :key="item.id" 
        class="reminder-card"
        :class="{ unread: !read }"
      >
        <div class="reminder-header">
          <el-tag :type="getReminderType(item.type)">{{ item.typeName }}</el-tag>
          <span class="reminder-time">{{ item.createTime }}</span>
        </div>
        <div class="reminder-content">
          <h4>{{ item.title }}</h4>
          <p>{{ item.content }}</p>
        </div>
        <div class="reminder-footer">
          <el-button size="small" @click="$emit('read', item)" v-if="!read">标记已读</el-button>
          <el-button type="primary" size="small" @click="$emit('handle', item)" v-if="item.canHandle">处理</el-button>
        </div>
      </el-card>
    </div>

    <el-pagination
      v-model:current-page="pagination.page"
      v-model:page-size="pagination.size"
      :total="pagination.total"
      :page-sizes="[10, 20, 50]"
      layout="total, sizes, prev, pager, next, jumper"
      @size-change="loadData"
      @current-change="loadData"
      style="margin-top: 20px"
    />
  </div>
</template>

<script>
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { getOvertimeReminders } from '@/api/reminder'

export default {
  name: 'ReminderList',
  props: {
    read: {
      type: Boolean,
      default: false
    }
  },
  emits: ['read', 'handle'],
  setup(props) {
    const reminderList = ref([])

    const pagination = reactive({
      page: 1,
      size: 10,
      total: 0
    })

    const getReminderType = (type) => {
      const types = {
        OVERTIME: 'warning',
        EXPIRING: 'danger',
        SYSTEM: 'info'
      }
      return types[type] || 'info'
    }

    const loadData = async () => {
      try {
        const res = await getOvertimeReminders({
          page: pagination.page,
          size: pagination.size,
          isRead: props.read
        })
        reminderList.value = res.data.content
        pagination.total = res.data.totalElements
      } catch (error) {
        ElMessage.error('加载数据失败')
      }
    }

    watch(() => props.read, () => {
      pagination.page = 1
      loadData()
    })

    onMounted(() => {
      loadData()
    })

    return {
      reminderList,
      pagination,
      getReminderType,
      loadData
    }
  }
}
</script>

<style scoped>
.reminder-items {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.reminder-card {
  transition: all 0.3s;
}

.reminder-card.unread {
  border-left: 4px solid #409eff;
}

.reminder-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.reminder-time {
  color: #909399;
  font-size: 12px;
}

.reminder-content h4 {
  margin: 0 0 10px 0;
  font-size: 16px;
}

.reminder-content p {
  margin: 0;
  color: #606266;
  line-height: 1.6;
}

.reminder-footer {
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid #ebeef5;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>