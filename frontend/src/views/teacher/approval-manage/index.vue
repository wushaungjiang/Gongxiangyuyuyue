<template>
  <div class="approval-manage">
    <el-card>
      <el-tabs v-model="activeTab" @tab-click="handleTabClick">
        <!-- 待审核 -->
        <el-tab-pane label="待审核" name="PENDING">
          <approval-list 
            ref="pendingList" 
            status="PENDING" 
            @approve="handleApprove"
            @reject="handleReject"
            @batch-approve="handleBatchApprove"
          />
        </el-tab-pane>
        
        <!-- 已通过 -->
        <el-tab-pane label="已通过" name="APPROVED">
          <approval-list ref="approvedList" status="APPROVED" />
        </el-tab-pane>
        
        <!-- 已驳回 -->
        <el-tab-pane label="已驳回" name="REJECTED">
          <approval-list ref="rejectedList" status="REJECTED" />
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 审核弹窗 -->
    <el-dialog v-model="approveDialogVisible" title="审核通过" width="500px">
      <el-form :model="approveForm" ref="approveFormRef" label-width="100px">
        <el-form-item label="预约信息">
          <el-descriptions :column="1" border>
            <el-descriptions-item label="资源类型">{{ currentReservation?.resourceTypeName }}</el-descriptions-item>
            <el-descriptions-item label="资源名称">{{ currentReservation?.resourceName }}</el-descriptions-item>
            <el-descriptions-item label="预约时间">{{ currentReservation?.reserveDate }} {{ currentReservation?.startTime }}-{{ currentReservation?.endTime }}</el-descriptions-item>
            <el-descriptions-item label="申请人">{{ currentReservation?.userName }}</el-descriptions-item>
          </el-descriptions>
        </el-form-item>
        <el-form-item label="审核意见">
          <el-input v-model="approveForm.remark" type="textarea" :rows="3" placeholder="请输入审核意见（选填）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="approveDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitApprove" :loading="submitting">确定通过</el-button>
      </template>
    </el-dialog>

    <!-- 驳回弹窗 -->
    <el-dialog v-model="rejectDialogVisible" title="审核驳回" width="500px">
      <el-form :model="rejectForm" :rules="rejectRules" ref="rejectFormRef" label-width="100px">
        <el-form-item label="预约信息">
          <el-descriptions :column="1" border>
            <el-descriptions-item label="资源类型">{{ currentReservation?.resourceTypeName }}</el-descriptions-item>
            <el-descriptions-item label="资源名称">{{ currentReservation?.resourceName }}</el-descriptions-item>
            <el-descriptions-item label="预约时间">{{ currentReservation?.reserveDate }} {{ currentReservation?.startTime }}-{{ currentReservation?.endTime }}</el-descriptions-item>
            <el-descriptions-item label="申请人">{{ currentReservation?.userName }}</el-descriptions-item>
          </el-descriptions>
        </el-form-item>
        <el-form-item label="驳回原因" prop="reason">
          <el-input v-model="rejectForm.reason" type="textarea" :rows="3" placeholder="请输入驳回原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="submitReject" :loading="submitting">确定驳回</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import ApprovalList from './components/ApprovalList.vue'
import { approveReservation, rejectReservation, batchApproveReservation } from '@/api/approval'

export default {
  name: 'ApprovalManage',
  components: {
    ApprovalList
  },
  setup() {
    const activeTab = ref('PENDING')
    const approveDialogVisible = ref(false)
    const rejectDialogVisible = ref(false)
    const submitting = ref(false)
    const currentReservation = ref(null)
    const approveFormRef = ref(null)
    const rejectFormRef = ref(null)
    const pendingList = ref(null)
    const approvedList = ref(null)
    const rejectedList = ref(null)

    const approveForm = reactive({
      remark: ''
    })

    const rejectForm = reactive({
      reason: ''
    })

    const rejectRules = {
      reason: [{ required: true, message: '请输入驳回原因', trigger: 'blur' }]
    }

    const handleTabClick = () => {
      // 切换标签时刷新数据
    }

    const handleApprove = (reservation) => {
      currentReservation.value = reservation
      approveForm.remark = ''
      approveDialogVisible.value = true
    }

    const submitApprove = async () => {
      submitting.value = true
      try {
        await approveReservation(currentReservation.value.id, approveForm)
        ElMessage.success('审核通过')
        approveDialogVisible.value = false
        pendingList.value?.loadData()
      } catch (error) {
        ElMessage.error(error.message || '操作失败')
      } finally {
        submitting.value = false
      }
    }

    const handleReject = (reservation) => {
      currentReservation.value = reservation
      rejectForm.reason = ''
      rejectDialogVisible.value = true
    }

    const submitReject = async () => {
      await rejectFormRef.value.validate()
      
      submitting.value = true
      try {
        await rejectReservation(currentReservation.value.id, rejectForm)
        ElMessage.success('已驳回')
        rejectDialogVisible.value = false
        pendingList.value?.loadData()
      } catch (error) {
        ElMessage.error(error.message || '操作失败')
      } finally {
        submitting.value = false
      }
    }

    const handleBatchApprove = async (ids) => {
      try {
        await batchApproveReservation({ ids })
        ElMessage.success('批量审核成功')
        pendingList.value?.loadData()
      } catch (error) {
        ElMessage.error(error.message || '批量审核失败')
      }
    }

    return {
      activeTab,
      approveDialogVisible,
      rejectDialogVisible,
      submitting,
      currentReservation,
      approveFormRef,
      rejectFormRef,
      pendingList,
      approvedList,
      rejectedList,
      approveForm,
      rejectForm,
      rejectRules,
      handleTabClick,
      handleApprove,
      submitApprove,
      handleReject,
      submitReject,
      handleBatchApprove
    }
  }
}
</script>

<style scoped>
.approval-manage {
  padding: 20px;
}
</style>