<template>
  <div class="recovery-container">
    <div class="recovery-box">
      <div class="title">
        <h2>找回密码</h2>
        <p>通过邮箱验证重置您的密码</p>
      </div>

      <!-- 步骤1：输入账号信息 -->
      <el-form
        v-if="step === 1"
        ref="recoveryFormRef"
        :model="recoveryForm"
        :rules="recoveryRules"
        class="recovery-form"
      >
        <el-form-item prop="userName">
          <el-input
            v-model="recoveryForm.userName"
            placeholder="请输入用户名"
            prefix-icon="User"
            size="large"
          />
        </el-form-item>

        <el-form-item prop="email">
          <el-input
            v-model="recoveryForm.email"
            placeholder="请输入注册邮箱"
            prefix-icon="Message"
            size="large"
          />
        </el-form-item>

        <el-form-item prop="phone">
          <el-input
            v-model="recoveryForm.phone"
            placeholder="请输入注册手机号"
            prefix-icon="Phone"
            size="large"
          />
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            size="large"
            :loading="loading"
            class="recovery-btn"
            @click="handleRecovery"
          >
            发送重置链接
          </el-button>
        </el-form-item>

        <div class="back-link">
          <router-link to="/login">返回登录</router-link>
          <span class="separator">|</span>
          <router-link to="/register">立即注册</router-link>
        </div>
      </el-form>

      <!-- 步骤2：输入新密码 -->
      <el-form
        v-if="step === 2"
        ref="resetFormRef"
        :model="resetForm"
        :rules="resetRules"
        class="recovery-form"
      >
        <el-alert
          title="验证成功，请设置新密码"
          type="success"
          :closable="false"
          style="margin-bottom: 20px"
        />

        <el-form-item prop="newPassword">
          <el-input
            v-model="resetForm.newPassword"
            type="password"
            placeholder="请输入新密码"
            prefix-icon="Lock"
            size="large"
            show-password
          />
        </el-form-item>

        <el-form-item prop="confirmPassword">
          <el-input
            v-model="resetForm.confirmPassword"
            type="password"
            placeholder="请确认新密码"
            prefix-icon="Lock"
            size="large"
            show-password
          />
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            size="large"
            :loading="loading"
            class="recovery-btn"
            @click="handleReset"
          >
            重置密码
          </el-button>
        </el-form-item>

        <div class="back-link">
          <router-link to="/login">返回登录</router-link>
        </div>
      </el-form>

      <!-- 步骤3：重置成功 -->
      <div v-if="step === 3" class="success-container">
        <el-result
          icon="success"
          title="密码重置成功"
          sub-title="您的密码已成功重置，请使用新密码登录"
        >
          <template #extra>
            <el-button type="primary" @click="$router.push('/login')">
              立即登录
            </el-button>
          </template>
        </el-result>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { requestPasswordRecovery, resetPasswordByToken, validateResetToken } from '@/api/user'

const router = useRouter()
const route = useRoute()
const recoveryFormRef = ref(null)
const resetFormRef = ref(null)
const loading = ref(false)
const step = ref(1)

const recoveryForm = reactive({
  userName: '',
  email: '',
  phone: ''
})

const resetForm = reactive({
  token: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== resetForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const recoveryRules = {
  userName: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const resetRules = {
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在6-20个字符之间', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

// 发送密码重置链接
const handleRecovery = async () => {
  const valid = await recoveryFormRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await requestPasswordRecovery(recoveryForm)
    ElMessage.success('密码重置链接已发送到您的邮箱，请注意查收')
    step.value = 2
  } catch (error) {
    ElMessage.error(error.message || '发送失败，请检查您的信息')
  } finally {
    loading.value = false
  }
}

// 重置密码
const handleReset = async () => {
  const valid = await resetFormRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await resetPasswordByToken(resetForm)
    ElMessage.success('密码重置成功')
    step.value = 3
  } catch (error) {
    ElMessage.error(error.message || '重置失败，请重试')
  } finally {
    loading.value = false
  }
}

// 页面加载时检查是否有token参数
onMounted(async () => {
  const token = route.query.token
  if (token) {
    // 验证token是否有效
    try {
      const res = await validateResetToken(token)
      if (res.data) {
        resetForm.token = token
        step.value = 2
      } else {
        ElMessage.error('重置链接已失效，请重新申请')
      }
    } catch (error) {
      ElMessage.error('重置链接验证失败')
    }
  }
})
</script>

<style lang="scss" scoped>
.recovery-container {
  width: 100%;
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 40px 0;
}

.recovery-box {
  width: 450px;
  padding: 40px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);

  .title {
    text-align: center;
    margin-bottom: 30px;

    h2 {
      font-size: 24px;
      color: #303133;
      margin-bottom: 8px;
    }

    p {
      font-size: 14px;
      color: #909399;
    }
  }

  .recovery-form {
    .recovery-btn {
      width: 100%;
    }

    .back-link {
      text-align: center;
      font-size: 14px;
      color: #909399;
      margin-top: 15px;

      a {
        color: #409eff;
        text-decoration: none;

        &:hover {
          text-decoration: underline;
        }
      }

      .separator {
        margin: 0 10px;
        color: #dcdfe6;
      }
    }
  }

  .success-container {
    padding: 20px 0;
  }
}
</style>
