<template>
  <el-dialog
    v-model="visible"
    title="取消预约"
    width="500px"
    :close-on-click-modal="false"
  >
    <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
      <el-form-item label="预约信息">
        <div class="reservation-info">
          <p><strong>资源名称：</strong>{{ reservation?.resourceName }}</p>
          <p><strong>预约时间：</strong>{{ reservation?.startTime }} ~ {{ reservation?.endTime }}</p>
        </div>
      </el-form-item>
      
      <el-form-item label="取消原因" prop="reason">
        <el-select v-model="form.reason" placeholder="请选择取消原因" style="width: 100%">
          <el-option label="时间冲突" value="时间冲突" />
          <el-option label="个人原因" value="个人原因" />
          <el-option label="实验取消" value="实验取消" />
          <el-option label="其他原因" value="其他原因" />
        </el-select>
      </el-form-item>
      
      <el-form-item label="详细说明" prop="description">
        <el-input
          v-model="form.description"
          type="textarea"
          :rows="4"
          placeholder="请输入详细说明"
        />
      </el-form-item>
    </el-form>
    
    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">
        确认取消
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { cancelReservation } from '@/api/reservation'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  reservation: {
    type: Object,
    default: () => ({})
  }
})

const emit = defineEmits(['update:modelValue', 'success'])

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const formRef = ref(null)
const submitting = ref(false)
const form = ref({
  reason: '',
  description: ''
})

const rules = {
  reason: [
    { required: true, message: '请选择取消原因', trigger: 'change' }
  ]
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    
    await ElMessageBox.confirm(
      '确定要取消该预约吗？取消后可能无法再次预约该时段。',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    submitting.value = true
    await cancelReservation(props.reservation.id, form.value)
    ElMessage.success('取消成功')
    emit('success')
    handleClose()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('取消失败')
    }
  } finally {
    submitting.value = false
  }
}

const handleClose = () => {
  formRef.value?.resetFields()
  visible.value = false
}
</script>

<style scoped>
.reservation-info {
  padding: 10px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.reservation-info p {
  margin: 5px 0;
}
</style>