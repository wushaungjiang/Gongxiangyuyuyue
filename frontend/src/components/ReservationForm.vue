<template>
  <el-dialog
    v-model="visible"
    :title="dialogTitle"
    width="700px"
    @close="handleClose"
    destroy-on-close
  >
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="120px"
      v-loading="loading"
    >
      <!-- 资源信息 -->
      <el-alert
        v-if="resource"
        :title="`预约资源：${resource.name}`"
        type="info"
        :closable="false"
        show-icon
        style="margin-bottom: 20px;"
      >
        <template #default>
          <div style="margin-top: 8px;">
            <el-tag size="small" style="margin-right: 8px;">{{ resource.deptName || '公共' }}</el-tag>
            <el-tag size="small" type="info">{{ resourceTypeName }}</el-tag>
          </div>
        </template>
      </el-alert>

      <!-- 预约时间 -->
      <el-form-item label="预约时间" prop="reservationTime">
        <el-date-picker
          v-model="form.reservationTime"
          type="datetimerange"
          range-separator="至"
          start-placeholder="开始时间"
          end-placeholder="结束时间"
          :disabled-date="disabledDate"
          :disabled-hours="disabledHours"
          :disabled-minutes="disabledMinutes"
          format="YYYY-MM-DD HH:mm"
          value-format="YYYY-MM-DD HH:mm:ss"
          style="width: 100%"
        />
      </el-form-item>

      <!-- 预约数量（设备/耗材） -->
      <el-form-item 
        v-if="resourceType !== 'lab_room'" 
        label="预约数量" 
        prop="quantity"
      >
        <el-input-number
          v-model="form.quantity"
          :min="1"
          :max="maxQuantity"
          style="width: 200px"
        />
        <span style="margin-left: 10px; color: #909399;">
          可用数量：{{ maxQuantity }}
        </span>
      </el-form-item>

      <!-- 使用人数（场地） -->
      <el-form-item 
        v-if="resourceType === 'lab_room'" 
        label="使用人数" 
        prop="peopleCount"
      >
        <el-input-number
          v-model="form.peopleCount"
          :min="1"
          :max="resource?.capacity || 100"
          style="width: 200px"
        />
        <span style="margin-left: 10px; color: #909399;">
          最大容量：{{ resource?.capacity || 100 }} 人
        </span>
      </el-form-item>

      <!-- 使用目的 -->
      <el-form-item label="使用目的" prop="purpose">
        <el-select
          v-model="form.purpose"
          placeholder="请选择使用目的"
          style="width: 100%"
        >
          <el-option label="教学实验" value="教学实验" />
          <el-option label="科研项目" value="科研项目" />
          <el-option label="毕业设计" value="毕业设计" />
          <el-option label="课程设计" value="课程设计" />
          <el-option label="竞赛培训" value="竞赛培训" />
          <el-option label="学术会议" value="学术会议" />
          <el-option label="其他" value="其他" />
        </el-select>
      </el-form-item>

      <!-- 详细说明 -->
      <el-form-item label="详细说明" prop="description">
        <el-input
          v-model="form.description"
          type="textarea"
          :rows="4"
          placeholder="请详细描述使用需求、实验内容等"
          maxlength="500"
          show-word-limit
        />
      </el-form-item>

      <!-- 附件上传 -->
      <el-form-item label="附件材料">
        <el-upload
          v-model:file-list="fileList"
          :action="uploadUrl"
          :headers="uploadHeaders"
          :on-success="handleUploadSuccess"
          :on-error="handleUploadError"
          :before-upload="beforeUpload"
          :limit="5"
          :on-exceed="handleExceed"
          accept=".pdf,.doc,.docx,.xls,.xlsx,.jpg,.png"
        >
          <el-button type="primary" plain>
            <el-icon><Upload /></el-icon>
            上传附件
          </el-button>
          <template #tip>
            <div class="upload-tip">
              支持 PDF、Word、Excel、图片格式，单个文件不超过 10MB，最多上传 5 个文件
            </div>
          </template>
        </el-upload>
      </el-form-item>

      <!-- 安全须知确认 -->
      <el-form-item label="安全须知" prop="safetyConfirmed">
        <el-checkbox v-model="form.safetyConfirmed">
          我已阅读并同意遵守
          <el-link type="primary" @click="showSafetyGuidelines">《实验室安全使用须知》</el-link>
        </el-checkbox>
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" @click="handleSubmit" :loading="submitting">
        提交预约
      </el-button>
    </template>
  </el-dialog>

  <!-- 安全须知弹窗 -->
  <el-dialog
    v-model="showSafety"
    title="实验室安全使用须知"
    width="600px"
  >
    <div class="safety-content">
      <h3>一、实验前准备</h3>
      <ol>
        <li>认真阅读实验指导书，了解实验目的、原理和步骤</li>
        <li>检查实验设备是否完好，发现问题及时报告</li>
        <li>穿戴好实验服、护目镜等防护用品</li>
        <li>了解实验室安全设施的位置和使用方法</li>
      </ol>

      <h3>二、实验过程中</h3>
      <ol>
        <li>严格按照操作规程进行实验</li>
        <li>不得擅自离开实验现场</li>
        <li>注意观察实验现象，及时记录数据</li>
        <li>发现异常情况立即停止实验并报告</li>
        <li>保持实验区域整洁，物品摆放有序</li>
      </ol>

      <h3>三、实验结束后</h3>
      <ol>
        <li>整理实验器材，恢复设备原状</li>
        <li>清理实验废弃物，分类投放</li>
        <li>填写实验记录，如实报告实验情况</li>
        <li>关闭水、电、气等设施</li>
        <li>经指导教师检查同意后方可离开</li>
      </ol>

      <h3>四、禁止事项</h3>
      <ol>
        <li>禁止在实验室内进食、饮水、吸烟</li>
        <li>禁止私自携带危险品进入实验室</li>
        <li>禁止擅自拆卸、改装实验设备</li>
        <li>禁止在无人看管的情况下进行实验</li>
        <li>禁止将实验器材带出实验室</li>
      </ol>
    </div>
    <template #footer>
      <el-button type="primary" @click="showSafety = false">我已阅读</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Upload } from '@element-plus/icons-vue'
import { createReservation } from '@/api/reservation'
import { useUserStore } from '@/stores/user'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  resource: {
    type: Object,
    default: null
  },
  resourceType: {
    type: String,
    default: 'lab_room' // lab_room, equipment, consumable
  }
})

const emit = defineEmits(['update:modelValue', 'success'])

const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)
const submitting = ref(false)
const showSafety = ref(false)
const fileList = ref([])

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const form = ref({
  reservationTime: [],
  quantity: 1,
  peopleCount: 1,
  purpose: '',
  description: '',
  safetyConfirmed: false,
  attachments: []
})

const rules = {
  reservationTime: [
    { required: true, message: '请选择预约时间', trigger: 'change' }
  ],
  quantity: [
    { required: true, message: '请输入预约数量', trigger: 'blur' }
  ],
  peopleCount: [
    { required: true, message: '请输入使用人数', trigger: 'blur' }
  ],
  purpose: [
    { required: true, message: '请选择使用目的', trigger: 'change' }
  ],
  description: [
    { required: true, message: '请输入详细说明', trigger: 'blur' },
    { min: 10, message: '详细说明至少 10 个字符', trigger: 'blur' }
  ],
  safetyConfirmed: [
    { 
      validator: (rule, value, callback) => {
        if (!value) {
          callback(new Error('请阅读并同意安全须知'))
        } else {
          callback()
        }
      },
      trigger: 'change'
    }
  ]
}

// 对话框标题
const dialogTitle = computed(() => {
  const titles = {
    lab_room: '场地预约申请',
    equipment: '设备预约申请',
    consumable: '耗材领用申请'
  }
  return titles[props.resourceType] || '预约申请'
})

// 资源类型名称
const resourceTypeName = computed(() => {
  const names = {
    lab_room: '场地',
    equipment: '设备',
    consumable: '耗材'
  }
  return names[props.resourceType] || '资源'
})

// 最大可预约数量
const maxQuantity = computed(() => {
  if (props.resourceType === 'equipment') {
    return props.resource?.availableQuantity || 1
  } else if (props.resourceType === 'consumable') {
    return props.resource?.stockQuantity || 1
  }
  return 1
})

// 上传配置
const uploadUrl = computed(() => {
  return import.meta.env.VITE_API_BASE_URL + '/api/upload/file'
})

const uploadHeaders = computed(() => {
  return {
    Authorization: `Bearer ${userStore.token}`
  }
})

// 禁用日期（只能选择今天及以后）
const disabledDate = (time) => {
  return time.getTime() < Date.now() - 24 * 60 * 60 * 1000
}

// 禁用小时（工作时间 8:00-22:00）
const disabledHours = () => {
  return [0, 1, 2, 3, 4, 5, 6, 7, 22, 23]
}

// 禁用分钟（只能选择 0 或 30）
const disabledMinutes = () => {
  const minutes = []
  for (let i = 0; i < 60; i++) {
    if (i !== 0 && i !== 30) {
      minutes.push(i)
    }
  }
  return minutes
}

// 显示安全须知
const showSafetyGuidelines = () => {
  showSafety.value = true
}

// 上传前检查
const beforeUpload = (file) => {
  const isLt10M = file.size / 1024 / 1024 < 10
  if (!isLt10M) {
    ElMessage.error('文件大小不能超过 10MB')
    return false
  }
  return true
}

// 上传成功
const handleUploadSuccess = (response, file) => {
  if (response.code === 200) {
    form.value.attachments.push({
      name: file.name,
      url: response.data.url
    })
    ElMessage.success('文件上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

// 上传失败
const handleUploadError = () => {
  ElMessage.error('文件上传失败，请重试')
}

// 文件超出限制
const handleExceed = () => {
  ElMessage.warning('最多只能上传 5 个文件')
}

// 提交预约
const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    
    if (!props.resource) {
      ElMessage.error('资源信息不存在')
      return
    }
    
    submitting.value = true
    
    const data = {
      resourceId: props.resource.id,
      resourceType: props.resourceType,
      startTime: form.value.reservationTime[0],
      endTime: form.value.reservationTime[1],
      quantity: props.resourceType === 'lab_room' ? form.value.peopleCount : form.value.quantity,
      purpose: form.value.purpose,
      description: form.value.description,
      attachments: form.value.attachments
    }
    
    const res = await createReservation(data)
    
    if (res.code === 200) {
      ElMessage.success('预约申请提交成功，请等待审批')
      emit('success')
      handleClose()
    } else {
      ElMessage.error(res.message || '提交失败')
    }
  } catch (error) {
    console.error('提交预约失败:', error)
    ElMessage.error('提交失败，请重试')
  } finally {
    submitting.value = false
  }
}

// 关闭对话框
const handleClose = () => {
  formRef.value?.resetFields()
  fileList.value = []
  form.value = {
    reservationTime: [],
    quantity: 1,
    peopleCount: 1,
    purpose: '',
    description: '',
    safetyConfirmed: false,
    attachments: []
  }
  visible.value = false
}

// 监听对话框打开
watch(visible, (val) => {
  if (val && props.resource) {
    // 可以在这里加载资源的可用时间段等信息
  }
})
</script>

<style lang="scss" scoped>
.upload-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
}

.safety-content {
  max-height: 500px;
  overflow-y: auto;
  
  h3 {
    margin-top: 20px;
    margin-bottom: 10px;
    color: #303133;
    
    &:first-child {
      margin-top: 0;
    }
  }
  
  ol {
    padding-left: 20px;
    color: #606266;
    line-height: 1.8;
    
    li {
      margin-bottom: 5px;
    }
  }
}
</style>