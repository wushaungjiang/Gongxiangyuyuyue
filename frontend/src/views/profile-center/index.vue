<template>
  <div class="profile">
    <el-row :gutter="20">
      <!-- 个人信息卡片 -->
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>个人信息</span>
          </template>
          <div class="user-info">
            <el-avatar :size="80" :src="userInfo.avatar">
              {{ userInfo.realName?.charAt(0) }}
            </el-avatar>
            <h3 class="user-name">{{ userInfo.realName }}</h3>
            <p class="user-role">{{ userInfo.roleName }}</p>
          </div>
          <el-descriptions :column="1" border class="user-details">
            <el-descriptions-item label="用户名">{{ userInfo.username }}</el-descriptions-item>
            <el-descriptions-item label="学号/工号">{{ userInfo.userNo }}</el-descriptions-item>
            <el-descriptions-item label="手机号">{{ userInfo.phone || '-' }}</el-descriptions-item>
            <el-descriptions-item label="邮箱">{{ userInfo.email || '-' }}</el-descriptions-item>
            <el-descriptions-item label="所属院系">{{ userInfo.deptName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="实名认证状态">
              <el-tag :type="userInfo.verified ? 'success' : 'warning'">
                {{ userInfo.verified ? '已认证' : '未认证' }}
              </el-tag>
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>

      <!-- 操作区域 -->
      <el-col :span="16">
        <el-card class="operation-card">
          <template #header>
            <span>账户管理</span>
          </template>

          <el-tabs v-model="activeTab">
            <!-- 信息修改 -->
            <el-tab-pane label="信息修改" name="info">
              <el-form :model="infoForm" :rules="infoRules" ref="infoFormRef" label-width="100px">
                <el-form-item label="真实姓名" prop="realName">
                  <el-input v-model="infoForm.realName" placeholder="请输入真实姓名" />
                </el-form-item>
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="infoForm.phone" placeholder="请输入手机号" />
                </el-form-item>
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="infoForm.email" placeholder="请输入邮箱" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="handleUpdateInfo" :loading="infoLoading">
                    保存修改
                  </el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>

            <!-- 修改密码 -->
            <el-tab-pane label="修改密码" name="password">
              <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="100px">
                <el-form-item label="原密码" prop="oldPassword">
                  <el-input
                    v-model="passwordForm.oldPassword"
                    type="password"
                    placeholder="请输入原密码"
                    show-password
                  />
                </el-form-item>
                <el-form-item label="新密码" prop="newPassword">
                  <el-input
                    v-model="passwordForm.newPassword"
                    type="password"
                    placeholder="请输入新密码"
                    show-password
                  />
                </el-form-item>
                <el-form-item label="确认密码" prop="confirmPassword">
                  <el-input
                    v-model="passwordForm.confirmPassword"
                    type="password"
                    placeholder="请再次输入新密码"
                    show-password
                  />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="handleUpdatePassword" :loading="passwordLoading">
                    修改密码
                  </el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>

            <!-- 实名认证 -->
            <el-tab-pane label="实名认证" name="verify">
              <div v-if="userInfo.verified" class="verified-info">
                <el-result icon="success" title="已完成实名认证" sub-title="您的身份信息已通过验证">
                  <template #extra>
                    <el-descriptions :column="2" border>
                      <el-descriptions-item label="真实姓名">{{ userInfo.realName }}</el-descriptions-item>
                      <el-descriptions-item label="证件类型">身份证</el-descriptions-item>
                      <el-descriptions-item label="证件号码">
                        {{ maskIdCard(userInfo.idCard) }}
                      </el-descriptions-item>
                      <el-descriptions-item label="认证时间">
                        {{ formatDateTime(userInfo.verifyTime) }}
                      </el-descriptions-item>
                    </el-descriptions>
                  </template>
                </el-result>
              </div>
              <div v-else>
                <el-alert
                  title="实名认证说明"
                  type="info"
                  description="实名认证后可使用更多功能，请确保填写的信息与证件一致"
                  :closable="false"
                  show-icon
                  class="verify-alert"
                />
                <el-form :model="verifyForm" :rules="verifyRules" ref="verifyFormRef" label-width="100px">
                  <el-form-item label="真实姓名" prop="realName">
                    <el-input v-model="verifyForm.realName" placeholder="请输入真实姓名" />
                  </el-form-item>
                  <el-form-item label="证件类型" prop="idType">
                    <el-select v-model="verifyForm.idType" placeholder="请选择证件类型" style="width: 100%">
                      <el-option label="身份证" value="idcard" />
                      <el-option label="护照" value="passport" />
                      <el-option label="学生证" value="student" />
                    </el-select>
                  </el-form-item>
                  <el-form-item label="证件号码" prop="idCard">
                    <el-input v-model="verifyForm.idCard" placeholder="请输入证件号码" />
                  </el-form-item>
                  <el-form-item label="证件照片" prop="idCardImage">
                    <el-upload
                      class="upload-demo"
                      action="/api/upload"
                      :on-success="handleUploadSuccess"
                      :file-list="fileList"
                      list-type="picture"
                    >
                      <el-button type="primary">点击上传</el-button>
                      <template #tip>
                        <div class="el-upload__tip">
                          请上传证件照片，支持jpg、png格式，大小不超过5MB
                        </div>
                      </template>
                    </el-upload>
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" @click="handleVerify" :loading="verifyLoading">
                      提交认证
                    </el-button>
                  </el-form-item>
                </el-form>
              </div>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getUserInfo, updateUserInfo, updatePassword, verifyIdentity } from '@/api/user'

// 数据
const activeTab = ref('info')
const userInfo = ref({})
const fileList = ref([])

// 信息修改表单
const infoFormRef = ref(null)
const infoLoading = ref(false)
const infoForm = reactive({
  realName: '',
  phone: '',
  email: ''
})

const infoRules = {
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

// 密码修改表单
const passwordFormRef = ref(null)
const passwordLoading = ref(false)
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

// 实名认证表单
const verifyFormRef = ref(null)
const verifyLoading = ref(false)
const verifyForm = reactive({
  realName: '',
  idType: 'idcard',
  idCard: '',
  idCardImage: ''
})

const verifyRules = {
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  idType: [{ required: true, message: '请选择证件类型', trigger: 'change' }],
  idCard: [
    { required: true, message: '请输入证件号码', trigger: 'blur' },
    { pattern: /(^\d{15}$)|(^\d{18}$)|(^\d{17}(\d|X|x)$)/, message: '请输入正确的证件号码', trigger: 'blur' }
  ]
}

// 方法
const loadUserInfo = async () => {
  try {
    const res = await getUserInfo()
    userInfo.value = res.data
    // 填充信息修改表单
    infoForm.realName = res.data.realName
    infoForm.phone = res.data.phone
    infoForm.email = res.data.email
    // 填充实名认证表单
    verifyForm.realName = res.data.realName
  } catch (error) {
    ElMessage.error('加载用户信息失败')
  }
}

const handleUpdateInfo = async () => {
  await infoFormRef.value.validate()
  infoLoading.value = true
  try {
    await updateUserInfo(infoForm)
    ElMessage.success('修改成功')
    loadUserInfo()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '修改失败')
  } finally {
    infoLoading.value = false
  }
}

const handleUpdatePassword = async () => {
  await passwordFormRef.value.validate()
  passwordLoading.value = true
  try {
    await updatePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    ElMessage.success('密码修改成功，请重新登录')
    // 清空表单
    passwordFormRef.value.resetFields()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '修改失败')
  } finally {
    passwordLoading.value = false
  }
}

const handleUploadSuccess = (response) => {
  verifyForm.idCardImage = response.data.url
  ElMessage.success('上传成功')
}

const handleVerify = async () => {
  await verifyFormRef.value.validate()
  verifyLoading.value = true
  try {
    await verifyIdentity(verifyForm)
    ElMessage.success('实名认证成功')
    loadUserInfo()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '认证失败')
  } finally {
    verifyLoading.value = false
  }
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  return new Date(dateTime).toLocaleString('zh-CN')
}

const maskIdCard = (idCard) => {
  if (!idCard) return '-'
  return idCard.substring(0, 6) + '********' + idCard.substring(14)
}

// 生命周期
onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.profile {
  padding: 20px;
}

.user-info {
  text-align: center;
  margin-bottom: 20px;
}

.user-name {
  margin: 10px 0 5px;
  font-size: 18px;
}

.user-role {
  color: #909399;
  font-size: 14px;
  margin: 0;
}

.user-details {
  margin-top: 20px;
}

.operation-card {
  min-height: 500px;
}

.verify-alert {
  margin-bottom: 20px;
}

.verified-info {
  padding: 20px 0;
}
</style>