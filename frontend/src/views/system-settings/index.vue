<template>
  <div class="system-settings-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>系统设置</span>
        </div>
      </template>

      <el-tabs v-model="activeTab">
        <!-- 基础设置 -->
        <el-tab-pane label="基础设置" name="basic">
          <el-form :model="basicForm" label-width="150px" style="max-width: 600px">
            <el-form-item label="系统名称">
              <el-input v-model="basicForm.systemName" placeholder="请输入系统名称" />
            </el-form-item>
            <el-form-item label="系统Logo">
              <el-upload
                class="logo-uploader"
                action="#"
                :show-file-list="false"
              >
                <img v-if="basicForm.logo" :src="basicForm.logo" class="logo" />
                <el-icon v-else class="logo-uploader-icon"><Plus /></el-icon>
              </el-upload>
            </el-form-item>
            <el-form-item label="联系邮箱">
              <el-input v-model="basicForm.contactEmail" placeholder="请输入联系邮箱" />
            </el-form-item>
            <el-form-item label="联系电话">
              <el-input v-model="basicForm.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
            <el-form-item label="系统公告">
              <el-input v-model="basicForm.systemNotice" type="textarea" :rows="3" placeholder="请输入系统公告" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="saveLoading" @click="saveBasicSettings">保存设置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 预约设置 -->
        <el-tab-pane label="预约设置" name="reservation">
          <el-form :model="reservationForm" label-width="150px" style="max-width: 600px">
            <el-form-item label="提前预约天数">
              <el-input-number v-model="reservationForm.advanceDays" :min="1" :max="30" />
              <span style="margin-left: 10px; color: #909399">天</span>
            </el-form-item>
            <el-form-item label="最大预约时长">
              <el-input-number v-model="reservationForm.maxDuration" :min="1" :max="24" />
              <span style="margin-left: 10px; color: #909399">小时</span>
            </el-form-item>
            <el-form-item label="取消预约时限">
              <el-input-number v-model="reservationForm.cancelDeadline" :min="1" :max="48" />
              <span style="margin-left: 10px; color: #909399">小时前可取消</span>
            </el-form-item>
            <el-form-item label="超时提醒时间">
              <el-input-number v-model="reservationForm.reminderTime" :min="10" :max="60" />
              <span style="margin-left: 10px; color: #909399">分钟前提醒</span>
            </el-form-item>
            <el-form-item label="自动审核">
              <el-switch v-model="reservationForm.autoApprove" />
              <span style="margin-left: 10px; color: #909399">开启后学生预约自动通过</span>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="saveLoading" @click="saveReservationSettings">保存设置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 安全须知设置 -->
        <el-tab-pane label="安全须知" name="safety">
          <el-form :model="safetyForm" label-width="150px">
            <el-form-item label="安全须知内容">
              <el-input v-model="safetyForm.content" type="textarea" :rows="15" placeholder="请输入安全须知内容" />
            </el-form-item>
            <el-form-item label="确认有效期">
              <el-input-number v-model="safetyForm.validDays" :min="30" :max="365" />
              <span style="margin-left: 10px; color: #909399">天</span>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="saveLoading" @click="saveSafetySettings">保存设置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 通知设置 -->
        <el-tab-pane label="通知设置" name="notification">
          <el-form :model="notificationForm" label-width="150px" style="max-width: 600px">
            <el-form-item label="预约成功通知">
              <el-switch v-model="notificationForm.reservationSuccess" />
            </el-form-item>
            <el-form-item label="预约取消通知">
              <el-switch v-model="notificationForm.reservationCancel" />
            </el-form-item>
            <el-form-item label="审核结果通知">
              <el-switch v-model="notificationForm.approvalResult" />
            </el-form-item>
            <el-form-item label="超时提醒通知">
              <el-switch v-model="notificationForm.overtimeReminder" />
            </el-form-item>
            <el-form-item label="库存预警通知">
              <el-switch v-model="notificationForm.stockWarning" />
            </el-form-item>
            <el-form-item label="通知方式">
              <el-checkbox-group v-model="notificationForm.methods">
                <el-checkbox label="email">邮件</el-checkbox>
                <el-checkbox label="sms">短信</el-checkbox>
                <el-checkbox label="system">系统消息</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="saveLoading" @click="saveNotificationSettings">保存设置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getSystemConfig, saveSystemConfig } from '@/api/system'

const activeTab = ref('basic')
const saveLoading = ref(false)

const basicForm = reactive({
  systemName: '实验室资源共享预约系统',
  logo: '',
  contactEmail: '',
  contactPhone: '',
  systemNotice: ''
})

const reservationForm = reactive({
  advanceDays: 7,
  maxDuration: 4,
  cancelDeadline: 24,
  reminderTime: 30,
  autoApprove: false
})

const safetyForm = reactive({
  content: '',
  validDays: 180
})

const notificationForm = reactive({
  reservationSuccess: true,
  reservationCancel: true,
  approvalResult: true,
  overtimeReminder: true,
  stockWarning: true,
  methods: ['system']
})

const loadConfig = async () => {
  try {
    const res = await getSystemConfig()
    if (res.data) {
      Object.assign(basicForm, res.data.basic || {})
      Object.assign(reservationForm, res.data.reservation || {})
      Object.assign(safetyForm, res.data.safety || {})
      Object.assign(notificationForm, res.data.notification || {})
    }
  } catch (error) {
    console.error(error)
  }
}

const saveBasicSettings = async () => {
  saveLoading.value = true
  try {
    await saveSystemConfig({ type: 'basic', data: basicForm })
    ElMessage.success('保存成功')
  } finally {
    saveLoading.value = false
  }
}

const saveReservationSettings = async () => {
  saveLoading.value = true
  try {
    await saveSystemConfig({ type: 'reservation', data: reservationForm })
    ElMessage.success('保存成功')
  } finally {
    saveLoading.value = false
  }
}

const saveSafetySettings = async () => {
  saveLoading.value = true
  try {
    await saveSystemConfig({ type: 'safety', data: safetyForm })
    ElMessage.success('保存成功')
  } finally {
    saveLoading.value = false
  }
}

const saveNotificationSettings = async () => {
  saveLoading.value = true
  try {
    await saveSystemConfig({ type: 'notification', data: notificationForm })
    ElMessage.success('保存成功')
  } finally {
    saveLoading.value = false
  }
}

onMounted(() => {
  loadConfig()
})
</script>

<style lang="scss" scoped>
.system-settings-container {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .logo-uploader {
    :deep(.el-upload) {
      border: 1px dashed #d9d9d9;
      border-radius: 6px;
      cursor: pointer;
      position: relative;
      overflow: hidden;
      
      &:hover {
        border-color: #409eff;
      }
    }

    .logo {
      width: 120px;
      height: 120px;
      display: block;
    }

    .logo-uploader-icon {
      font-size: 28px;
      color: #8c939d;
      width: 120px;
      height: 120px;
      text-align: center;
      line-height: 120px;
    }
  }
}
</style>