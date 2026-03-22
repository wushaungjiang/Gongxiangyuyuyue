<template>
  <div class="my-reservations">
    <el-card>
      <el-tabs v-model="activeTab" @tab-click="handleTabClick">
        <!-- 待审核 -->
        <el-tab-pane label="待审核" name="PENDING">
          <reservation-list 
            ref="pendingList" 
            status="PENDING" 
            @cancel="handleCancel"
            @view="handleView"
          />
        </el-tab-pane>
        
        <!-- 已通过 -->
        <el-tab-pane label="已通过" name="APPROVED">
          <reservation-list 
            ref="approvedList" 
            status="APPROVED" 
            @cancel="handleCancel"
            @view="handleView"
          />
        </el-tab-pane>
        
        <!-- 已驳回 -->
        <el-tab-pane label="已驳回" name="REJECTED">
          <reservation-list 
            ref="rejectedList" 
            status="REJECTED" 
            @view="handleView"
          />
        </el-tab-pane>
        
        <!-- 已完成 -->
        <el-tab-pane label="已完成" name="COMPLETED">
          <reservation-list 
            ref="completedList" 
            status="COMPLETED" 
            @view="handleView"
          />
        </el-tab-pane>
        
        <!-- 已取消 -->
        <el-tab-pane label="已取消" name="CANCELLED">
          <reservation-list 
            ref="cancelledList" 
            status="CANCELLED" 
            @view="handleView"
          />
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailDialogVisible" title="预约详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="资源类型">
          <el-tag v-if="currentReservation?.resourceType === 'LAB_ROOM'" type="success">场地</el-tag>
          <el-tag v-else-if="currentReservation?.resourceType === 'EQUIPMENT'" type="warning">设备</el-tag>
          <el-tag v-else-if="currentReservation?.resourceType === 'CONSUMABLE'" type="info">耗材</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="资源名称">{{ currentReservation?.resourceName }}</el-descriptions-item>
        <el-descriptions-item label="预约日期">{{ currentReservation?.reserveDate }}</el-descriptions-item>
        <el-descriptions-item label="预约时间">
          {{ currentReservation?.startTime }} - {{ currentReservation?.endTime }}
        </el-descriptions-item>
        <el-descriptions-item label="使用目的" :span="2">{{ currentReservation?.purpose }}</el-descriptions-item>
        <el-descriptions-item label="预约状态">
          <el-tag v-if="currentReservation?.status === 'PENDING'" type="warning">待审核</el-tag>
          <el-tag v-else-if="currentReservation?.status === 'APPROVED'" type="success">已通过</el-tag>
          <el-tag v-else-if="currentReservation?.status === 'REJECTED'" type="danger">已驳回</el-tag>
          <el-tag v-else-if="currentReservation?.status === 'COMPLETED'" type="info">已完成</el-tag>
          <el-tag v-else-if="currentReservation?.status === 'CANCELLED'">已取消</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentReservation?.createTime }}</el-descriptions-item>
        <el-descriptions-item label="驳回原因" :span="2" v-if="currentReservation?.status === 'REJECTED'">
          {{ currentReservation?.rejectReason }}
        </el-descriptions-item>
        <el-descriptions-item label="取消原因" :span="2" v-if="currentReservation?.status === 'CANCELLED'">
          {{ currentReservation?.cancelReason }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 取消预约弹窗 -->
    <el-dialog v-model="cancelDialogVisible" title="取消预约" width="400px">
      <el-form :model="cancelForm" :rules="cancelRules" ref="cancelFormRef" label-width="80px">
        <el-form-item label="取消原因" prop="reason">
          <el-input v-model="cancelForm.reason" type="textarea" :rows="3" placeholder="请输入取消原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="cancelDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmCancel" :loading="canceling">确认取消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import ReservationList from './components/ReservationList.vue'
import { cancelReservation, getReservationDetail } from '@/api/reservation'

export default {
  name: 'MyReservations',
  components: {
    ReservationList
  },
  setup() {
    const activeTab = ref('PENDING')
    const detailDialogVisible = ref(false)
    const cancelDialogVisible = ref(false)
    const currentReservation = ref(null)
    const canceling = ref(false)
    const cancelFormRef = ref(null)

    const cancelForm = reactive({
      reason: ''
    })

    const cancelRules = {
      reason: [{ required: true, message: '请输入取消原因', trigger: 'blur' }]
    }

    const handleTabClick = (tab) => {
      // 切换标签时刷新数据
    }

    const handleView = async (row) => {
      try {
        const res = await getReservationDetail(row.id)
        currentReservation.value = res.data
        detailDialogVisible.value = true
      } catch (error) {
        ElMessage.error('获取详情失败')
      }
    }

    const handleCancel = (row) => {
      currentReservation.value = row
      cancelForm.reason = ''
      cancelDialogVisible.value = true
    }

    const confirmCancel = async () => {
      await cancelFormRef.value.validate()
      
      canceling.value = true
      try {
        await cancelReservation(currentReservation.value.id, cancelForm.reason)
        ElMessage.success('预约已取消')
        cancelDialogVisible.value = false
        // 刷新列表
        // 可以通过ref调用子组件的loadData方法
      } catch (error) {
        ElMessage.error(error.message || '取消失败')
      } finally {
        canceling.value = false
      }
    }

    return {
      activeTab,
      detailDialogVisible,
      cancelDialogVisible,
      currentReservation,
      canceling,
      cancelFormRef,
      cancelForm,
      cancelRules,
      handleTabClick,
      handleView,
      handleCancel,
      confirmCancel
    }
  }
}
</script>

<style scoped>
.my-reservations {
  padding: 20px;
}
</style>