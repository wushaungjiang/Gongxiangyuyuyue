<template>
  <div class="system-settings">
    <el-card>
      <template #header>
        <span>系统设置</span>
      </template>

      <el-tabs v-model="activeTab">
        <!-- 基础设置 -->
        <el-tab-pane label="基础设置" name="basic">
          <el-form :model="basicForm" label-width="150px" class="settings-form">
            <el-form-item label="系统名称">
              <el-input v-model="basicForm.systemName" placeholder="请输入系统名称" />
            </el-form-item>
            <el-form-item label="系统Logo">
              <el-upload
                class="logo-uploader"
                action="/api/upload"
                :show-file-list="false"
                :on-success="handleLogoSuccess"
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
              <el-input
                v-model="basicForm.systemAnnouncement"
                type="textarea"
                :rows="4"
                placeholder="请输入系统公告"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSaveBasic">保存设置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 预约设置 -->
        <el-tab-pane label="预约设置" name="reservation">
          <el-form :model="reservationForm" label-width="150px" class="settings-form">
            <el-form-item label="预约提前时间">
              <el-input-number v-model="reservationForm.advanceDays" :min="0" :max="30" />
              <span class="unit">天</span>
            </el-form-item>
            <el-form-item label="预约时长限制">
              <el-input-number v-model="reservationForm.maxDuration" :min="1" :max="480" />
              <span class="unit">分钟</span>
            </el-form-item>
            <el-form-item label="每日预约次数限制">
              <el-input-number v-model="reservationForm.dailyLimit" :min="1" :max="10" />
              <span class="unit">次</span>
            </el-form-item>
            <el-form-item label="取消预约提前时间">
              <el-input-number v-model="reservationForm.cancelAdvanceHours" :min="1" :max="48" />
              <span class="unit">小时</span>
            </el-form-item>
            <el-form-item label="超时提醒时间">
              <el-input-number v-model="reservationForm.reminderMinutes" :min="5" :max="60" />
              <span class="unit">分钟前提醒</span>
            </el-form-item>
            <el-form-item label="自动取消超时预约">
              <el-switch v-model="reservationForm.autoCancelOvertime" />
            </el-form-item>
            <el-form-item label="需要安全须知确认">
              <el-switch v-model="reservationForm.requireSafetyConfirm" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSaveReservation">保存设置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 耗材设置 -->
        <el-tab-pane label="耗材设置" name="consumable">
          <el-form :model="consumableForm" label-width="150px" class="settings-form">
            <el-form-item label="库存预警阈值">
              <el-input-number v-model="consumableForm.warningThreshold" :min="1" :max="100" />
              <span class="unit">件</span>
            </el-form-item>
            <el-form-item label="单次领用上限">
              <el-input-number v-model="consumableForm.maxTakeAmount" :min="1" :max="100" />
              <span class="unit">件</span>
            </el-form-item>
            <el-form-item label="领用需要审批">
              <el-switch v-model="consumableForm.requireApproval" />
            </el-form-item>
            <el-form-item label="启用限量管控">
              <el-switch v-model="consumableForm.enableLimitControl" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSaveConsumable">保存设置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 设备设置 -->
        <el-tab-pane label="设备设置" name="equipment">
          <el-form :model="equipmentForm" label-width="150px" class="settings-form">
            <el-form-item label="设备使用时长限制">
              <el-input-number v-model="equipmentForm.maxUsageHours" :min="1" :max="24" />
              <span class="unit">小时</span>
            </el-form-item>
            <el-form-item label="设备维护提醒周期">
              <el-input-number v-model="equipmentForm.maintenanceCycleDays" :min="7" :max="365" />
              <span class="unit">天</span>
            </el-form-item>
            <el-form-item label="设备损坏需要赔偿">
              <el-switch v-model="equipmentForm.requireCompensation" />
            </el-form-item>
            <el-form-item label="启用设备使用培训">
              <el-switch v-model="equipmentForm.enableTraining" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSaveEquipment">保存设置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 通知设置 -->
        <el-tab-pane label="通知设置" name="notification">
          <el-form :model="notificationForm" label-width="180px" class="settings-form">
            <el-form-item label="启用邮件通知">
              <el-switch v-model="notificationForm.enableEmail" />
            </el-form-item>
            <el-form-item label="SMTP服务器地址">
              <el-input v-model="notificationForm.smtpHost" placeholder="smtp.example.com" :disabled="!notificationForm.enableEmail" />
            </el-form-item>
            <el-form-item label="SMTP端口">
              <el-input-number v-model="notificationForm.smtpPort" :min="25" :max="65535" :disabled="!notificationForm.enableEmail" />
            </el-form-item>
            <el-form-item label="发件人邮箱">
              <el-input v-model="notificationForm.senderEmail" placeholder="noreply@example.com" :disabled="!notificationForm.enableEmail" />
            </el-form-item>
            <el-divider />
            <el-form-item label="启用短信通知">
              <el-switch v-model="notificationForm.enableSms" />
            </el-form-item>
            <el-form-item label="短信服务商">
              <el-select v-model="notificationForm.smsProvider" placeholder="请选择" :disabled="!notificationForm.enableSms">
                <el-option label="阿里云" value="aliyun" />
                <el-option label="腾讯云" value="tencent" />
                <el-option label="其他" value="other" />
              </el-select>
            </el-form-item>
            <el-divider />
            <el-form-item label="启用站内通知">
              <el-switch v-model="notificationForm.enableInApp" />
            </el-form-item>
            <el-form-item label="启用 WebSocket 实时推送">
              <el-switch v-model="notificationForm.enableWebSocket" />
            </el-form-item>
            <el-divider content-position="left">库存预警通知配置</el-divider>
            <el-form-item label="库存预警通知方式">
              <el-checkbox-group v-model="notificationForm.stockWarningChannels">
                <el-checkbox label="inApp">站内通知</el-checkbox>
                <el-checkbox label="email">邮件通知</el-checkbox>
                <el-checkbox label="sms">短信通知</el-checkbox>
                <el-checkbox label="websocket">实时推送</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
            <el-form-item label="预警通知接收人">
              <el-select v-model="notificationForm.stockWarningReceivers" multiple placeholder="请选择接收人" style="width: 100%">
                <el-option label="管理员" value="admin" />
                <el-option label="实验室管理员" value="lab_manager" />
                <el-option label="教师" value="teacher" />
              </el-select>
            </el-form-item>
            <el-form-item label="低库存阈值提醒">
              <el-input-number v-model="notificationForm.lowStockThreshold" :min="1" :max="50" />
              <span class="unit">件（低于此值发送提醒）</span>
            </el-form-item>
            <el-form-item label="紧急库存阈值提醒">
              <el-input-number v-model="notificationForm.criticalStockThreshold" :min="1" :max="20" />
              <span class="unit">件（低于此值发送紧急提醒）</span>
            </el-form-item>
            <el-divider content-position="left">其他通知场景</el-divider>
            <el-form-item label="预约成功通知">
              <el-checkbox v-model="notificationForm.notifyReservationSuccess" />
            </el-form-item>
            <el-form-item label="预约取消通知">
              <el-checkbox v-model="notificationForm.notifyReservationCancel" />
            </el-form-item>
            <el-form-item label="预约提醒通知">
              <el-checkbox v-model="notificationForm.notifyReservationReminder" />
            </el-form-item>
            <el-form-item label="审核结果通知">
              <el-checkbox v-model="notificationForm.notifyApprovalResult" />
            </el-form-item>
            <el-form-item label="设备维护提醒">
              <el-checkbox v-model="notificationForm.notifyMaintenanceReminder" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSaveNotification">保存设置</el-button>
              <el-button @click="testNotification">发送测试通知</el-button>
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
import { getSystemConfig, updateSystemConfig } from '@/api/system'

// 数据
const activeTab = ref('basic')

const basicForm = reactive({
  systemName: '',
  logo: '',
  contactEmail: '',
  contactPhone: '',
  systemAnnouncement: ''
})

const reservationForm = reactive({
  advanceDays: 7,
  maxDuration: 120,
  dailyLimit: 3,
  cancelAdvanceHours: 2,
  reminderMinutes: 30,
  autoCancelOvertime: true,
  requireSafetyConfirm: true
})

const consumableForm = reactive({
  warningThreshold: 10,
  maxTakeAmount: 5,
  requireApproval: true,
  enableLimitControl: true
})

const equipmentForm = reactive({
  maxUsageHours: 4,
  maintenanceCycleDays: 30,
  requireCompensation: true,
  enableTraining: true
})

const notificationForm = reactive({
  enableEmail: true,
  smtpHost: 'smtp.example.com',
  smtpPort: 587,
  senderEmail: 'noreply@example.com',
  enableSms: false,
  smsProvider: 'aliyun',
  enableInApp: true,
  enableWebSocket: true,
  stockWarningChannels: ['inApp', 'email'],
  stockWarningReceivers: ['admin', 'lab_manager'],
  lowStockThreshold: 10,
  criticalStockThreshold: 5,
  notifyReservationSuccess: true,
  notifyReservationCancel: true,
  notifyReservationReminder: true,
  notifyApprovalResult: true,
  notifyStockWarning: true,
  notifyMaintenanceReminder: true
})

// 方法
const loadSettings = async () => {
  try {
    const res = await getSystemConfig()
    if (res.data) {
      Object.assign(basicForm, res.data.basic || {})
      Object.assign(reservationForm, res.data.reservation || {})
      Object.assign(consumableForm, res.data.consumable || {})
      Object.assign(equipmentForm, res.data.equipment || {})
      Object.assign(notificationForm, res.data.notification || {})
    }
  } catch (error) {
    ElMessage.error('加载设置失败')
  }
}

const handleLogoSuccess = (response) => {
  if (response.code === 200) {
    basicForm.logo = response.data.url
    ElMessage.success('上传成功')
  } else {
    ElMessage.error('上传失败')
  }
}

const handleSaveBasic = async () => {
  try {
    await updateSystemConfig('basic', basicForm)
    ElMessage.success('保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const handleSaveReservation = async () => {
  try {
    await updateSystemConfig('reservation', reservationForm)
    ElMessage.success('保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const handleSaveConsumable = async () => {
  try {
    await updateSystemConfig('consumable', consumableForm)
    ElMessage.success('保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const handleSaveEquipment = async () => {
  try {
    await updateSystemConfig('equipment', equipmentForm)
    ElMessage.success('保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const handleSaveNotification = async () => {
  try {
    await updateSystemConfig('notification', notificationForm)
    ElMessage.success('保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const testNotification = async () => {
  try {
    const { default: api } = await import('@/api/notification')
    await api.sendTest()
    ElMessage.success('测试通知已发送，请检查您的通知渠道')
  } catch (error) {
    ElMessage.error('发送测试通知失败')
  }
}

// 生命周期
onMounted(() => {
  loadSettings()
})
</script>

<style scoped>
.system-settings {
  padding: 20px;
}

.settings-form {
  max-width: 600px;
}

.unit {
  margin-left: 10px;
  color: #909399;
}

.logo-uploader {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  width: 178px;
  height: 178px;
}

.logo-uploader:hover {
  border-color: #409eff;
}

.logo-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  line-height: 178px;
  text-align: center;
}

.logo {
  width: 178px;
  height: 178px;
  display: block;
}
</style>