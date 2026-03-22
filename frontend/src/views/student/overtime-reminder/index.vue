<template>
  <div class="overtime-reminder">
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>超时提醒</span>
          <el-badge :value="unreadCount" :hidden="unreadCount === 0">
            <el-button size="small" @click="markAllRead">全部已读</el-button>
          </el-badge>
        </div>
      </template>

      <el-tabs v-model="activeTab" @tab-click="handleTabClick">
        <el-tab-pane label="未读提醒" name="unread">
          <reminder-list 
            ref="unreadList" 
            :read="false" 
            @read="handleRead"
            @handle="handleReminder"
          />
        </el-tab-pane>
        <el-tab-pane label="已读提醒" name="read">
          <reminder-list 
            ref="readList" 
            :read="true" 
            @read="handleRead"
            @handle="handleReminder"
          />
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 处理弹窗 -->
    <el-dialog v-model="handleDialogVisible" title="处理超时" width="500px">
      <el-form :model="handleForm" :rules="handleRules" ref="handleFormRef" label-width="100px">
        <el-form-item label="预约信息">
          <el-descriptions :column="1" border>
            <el-descriptions-item label="资源名称">{{ currentReminder?.resourceName }}</el-descriptions-item>
            <el-descriptions-item label="预约时间">{{ currentReminder?.reserveDate }} {{ currentReminder?.startTime }}-{{ currentReminder?.endTime }}</el-descriptions-item>
            <el-descriptions-item label="超时时长">{{ currentReminder?.overtimeHours }}小时</el-descriptions-item>
          </el-descriptions>
        </el-form-item>
        <el-form-item label="处理方式" prop="handleType">
          <el-radio-group v-model="handleForm.handleType">
            <el-radio value="EXTEND">申请延时</el-radio>
            <el-radio value="RETURN">立即归还</el-radio>
            <el-radio value="REPORT">上报问题</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="延时时间" prop="extendHours" v-if="handleForm.handleType === 'EXTEND'">
          <el-input-number v-model="handleForm.extendHours" :min="1" :max="4" />
          <span style="margin-left: 10px">小时</span>
        </el-form-item>
        <el-form-item label="说明" prop="remark">
          <el-input v-model="handleForm.remark" type="textarea" :rows="3" placeholder="请输入说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitHandle" :loading="submitting">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import ReminderList from './components/ReminderList.vue'
import { getOvertimeReminders, markReminderRead, handleOvertimeReminder } from '@/api/reminder'

export default {
  name: 'OvertimeReminder',
  components: {
    ReminderList
  },
  setup() {
    const activeTab = ref('unread')
    const handleDialogVisible = ref(false)
    const submitting = ref(false)
    const currentReminder = ref(null)
    const handleFormRef = ref(null)
    const unreadList = ref(null)
    const readList = ref(null)

    const reminders = ref([])
    const unreadCount = computed(() => {
      return reminders.value.filter(r => !r.isRead).length
    })

    const handleForm = reactive({
      handleType: 'EXTEND',
      extendHours: 1,
      remark: ''
    })

    const handleRules = {
      handleType: [{ required: true, message: '请选择处理方式', trigger: 'change' }],
      extendHours: [{ required: true, message: '请输入延时时间', trigger: 'change' }],
      remark: [{ required: true, message: '请输入说明', trigger: 'blur' }]
    }

    const loadData = async () => {
      try {
        const res = await getOvertimeReminders()
        reminders.value = res.data
      } catch (error) {
        console.error('加载提醒失败', error)
      }
    }

    const handleTabClick = () => {
      // 切换标签时刷新数据
    }

    const handleRead = async (reminder) => {
      try {
        await markReminderRead(reminder.id)
        reminder.isRead = true
        ElMessage.success('已标记为已读')
      } catch (error) {
        ElMessage.error('操作失败')
      }
    }

    const handleReminder = (reminder) => {
      currentReminder.value = reminder
      handleForm.handleType = 'EXTEND'
      handleForm.extendHours = 1
      handleForm.remark = ''
      handleDialogVisible.value = true
    }

    const submitHandle = async () => {
      await handleFormRef.value.validate()
      
      submitting.value = true
      try {
        await handleOvertimeReminder(currentReminder.value.id, handleForm)
        ElMessage.success('处理成功')
        handleDialogVisible.value = false
        loadData()
      } catch (error) {
        ElMessage.error(error.message || '处理失败')
      } finally {
        submitting.value = false
      }
    }

    const markAllRead = async () => {
      try {
        const unreadIds = reminders.value.filter(r => !r.isRead).map(r => r.id)
        for (const id of unreadIds) {
          await markReminderRead(id)
        }
        reminders.value.forEach(r => r.isRead = true)
        ElMessage.success('已全部标记为已读')
      } catch (error) {
        ElMessage.error('操作失败')
      }
    }

    onMounted(() => {
      loadData()
    })

    return {
      activeTab,
      handleDialogVisible,
      submitting,
      currentReminder,
      handleFormRef,
      unreadList,
      readList,
      reminders,
      unreadCount,
      handleForm,
      handleRules,
      handleTabClick,
      handleRead,
      handleReminder,
      submitHandle,
      markAllRead
    }
  }
}
</script>

<style scoped>
.overtime-reminder {
  padding: 20px;
}
</style>