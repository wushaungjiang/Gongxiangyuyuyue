<template>
  <div class="notification-settings">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>通知设置</span>
          <el-button type="primary" @click="handleSave">保存设置</el-button>
        </div>
      </template>
      
      <el-form :model="settings" label-width="150px" style="max-width: 600px">
        <el-divider content-position="left">库存预警通知</el-divider>
        
        <el-form-item label="邮件通知">
          <el-switch v-model="settings.enableStockWarningEmail" />
          <span style="margin-left: 10px; color: #909399; font-size: 12px;">
            启用后将通过邮件接收库存预警通知
          </span>
        </el-form-item>
        
        <el-form-item label="短信通知">
          <el-switch v-model="settings.enableStockWarningSms" />
          <span style="margin-left: 10px; color: #909399; font-size: 12px;">
            启用后将通过短信接收库存预警通知（可能产生费用）
          </span>
        </el-form-item>
        
        <el-divider content-position="left">设备维护提醒通知</el-divider>
        
        <el-form-item label="邮件通知">
          <el-switch v-model="settings.enableMaintenanceEmail" />
          <span style="margin-left: 10px; color: #909399; font-size: 12px;">
            启用后将通过邮件接收设备维护提醒
          </span>
        </el-form-item>
        
        <el-form-item label="短信通知">
          <el-switch v-model="settings.enableMaintenanceSms" />
          <span style="margin-left: 10px; color: #909399; font-size: 12px;">
            启用后将通过短信接收设备维护提醒
          </span>
        </el-form-item>
        
        <el-divider content-position="left">预约提醒通知</el-divider>
        
        <el-form-item label="邮件通知">
          <el-switch v-model="settings.enableReservationEmail" />
          <span style="margin-left: 10px; color: #909399; font-size: 12px;">
            启用后将通过邮件接收预约提醒
          </span>
        </el-form-item>
        
        <el-form-item label="短信通知">
          <el-switch v-model="settings.enableReservationSms" />
          <span style="margin-left: 10px; color: #909399; font-size: 12px;">
            启用后将通过短信接收预约提醒
          </span>
        </el-form-item>
        
        <el-divider content-position="left">WebSocket 实时通知</el-divider>
        
        <el-form-item label="实时通知">
          <el-switch v-model="settings.enableWebSocket" />
          <span style="margin-left: 10px; color: #909399; font-size: 12px;">
            启用后将在网页上实时接收各类通知
          </span>
        </el-form-item>
        
        <el-alert
          title="提示"
          type="info"
          show-icon
          style="margin-top: 20px"
        >
          <p>1. WebSocket 通知为系统级开关，关闭后将不接收任何实时通知。</p>
          <p>2. 短信通知可能需要额外费用，建议仅对重要通知开启。</p>
          <p>3. 请确保您的邮箱和手机号已正确填写，否则无法收到对应通知。</p>
        </el-alert>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import userStore from '@/store/user'
import { updateUserInfo } from '@/api/user'

const user = userStore()
const settings = ref({
  enableStockWarningEmail: true,
  enableStockWarningSms: false,
  enableMaintenanceEmail: true,
  enableMaintenanceSms: false,
  enableReservationEmail: true,
  enableReservationSms: false,
  enableWebSocket: true
})

// 加载用户设置
onMounted(() => {
  loadUserSettings()
})

const loadUserSettings = () => {
  const userInfo = user.userInfo
  if (userInfo) {
    settings.value.enableStockWarningEmail = userInfo.enableStockWarningEmail === 1
    settings.value.enableStockWarningSms = userInfo.enableStockWarningSms === 1
    // 其他设置可以从扩展字段或单独的配置表中读取
    settings.value.enableWebSocket = true // 默认启用
  }
}

const handleSave = async () => {
  try {
    await updateUserInfo({
      id: user.userInfo.id,
      enableStockWarningEmail: settings.value.enableStockWarningEmail ? 1 : 0,
      enableStockWarningSms: settings.value.enableStockWarningSms ? 1 : 0
    })
    
    ElMessage.success('保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
  }
}
</script>

<style scoped>
.notification-settings {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.el-divider {
  margin: 20px 0;
}

.el-alert {
  background-color: #f4f4f5;
}
</style>
