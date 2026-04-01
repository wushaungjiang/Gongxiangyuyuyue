<template>
  <div class="equipment-repair-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>设备报修</span>
          <el-button type="primary" @click="handleAdd">提交报修</el-button>
        </div>
      </template>

      <!-- 搜索 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="设备名称">
          <el-input v-model="queryParams.equipmentName" placeholder="请输入设备名称" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部状态" clearable style="width: 150px">
            <el-option label="待处理" value="0" />
            <el-option label="处理中" value="1" />
            <el-option label="已完成" value="2" />
            <el-option label="已关闭" value="3" />
            <el-option label="已驳回" value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 报修列表 -->
      <el-table :data="repairList" v-loading="loading" stripe>
        <el-table-column prop="equipmentName" label="设备名称" min-width="150" />
        <el-table-column prop="equipmentCode" label="设备编号" width="120" />
        <el-table-column prop="faultType" label="故障类型" width="120">
          <template #default="{ row }">
            <el-tag>{{ getFaultTypeName(row.faultType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="faultDescription" label="故障描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="urgency" label="紧急程度" width="100">
          <template #default="{ row }">
            <el-tag :type="getUrgencyTag(row.urgency)">
              {{ getUrgencyName(row.urgency) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status)">
              {{ getStatusName(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="报修时间" width="160" />
        <el-table-column prop="handleResult" label="处理结果" min-width="150" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.handleResult || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDetail(row)">详情</el-button>
            <el-button 
              v-if="row.status === '0' && (userRole === 'admin' || userRole === 'teacher')" 
              type="success" 
              link 
              @click="handleAudit(row)"
            >审核</el-button>
            <el-button 
              v-if="row.status === '1' && (userRole === 'admin' || userRole === 'teacher')" 
              type="warning" 
              link 
              @click="handleRecord(row)"
            >维修记录</el-button>
            <el-button 
              v-if="row.status === '1' && (userRole === 'admin' || userRole === 'teacher')" 
              type="success" 
              link 
              @click="handleComplete(row)"
            >完成</el-button>
            <el-button 
              v-if="row.status === '4' && row.reporterId === currentUserId" 
              type="primary" 
              link 
              @click="handleReapply(row)"
            >重新申请</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="fetchList"
        @current-change="fetchList"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <!-- 新增报修弹窗 -->
    <el-dialog v-model="addVisible" title="提交报修" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="设备" prop="equipmentId">
          <el-select v-model="form.equipmentId" placeholder="请选择设备" filterable style="width: 100%">
            <el-option
              v-for="item in equipmentList"
              :key="item.id"
              :label="`${item.name} (${item.code})`"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="故障类型" prop="faultType">
          <el-select v-model="form.faultType" placeholder="请选择故障类型" style="width: 100%">
            <el-option label="硬件故障" value="hardware" />
            <el-option label="软件故障" value="software" />
            <el-option label="网络问题" value="network" />
            <el-option label="电源问题" value="power" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="紧急程度" prop="urgency">
          <el-radio-group v-model="form.urgency">
            <el-radio value="low">一般</el-radio>
            <el-radio value="medium">较急</el-radio>
            <el-radio value="high">紧急</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="故障描述" prop="faultDescription">
          <el-input v-model="form.faultDescription" type="textarea" :rows="4" placeholder="请详细描述故障情况" />
        </el-form-item>
        <el-form-item label="上传图片">
          <el-upload
            action="#"
            list-type="picture-card"
            :auto-upload="false"
            :limit="3"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">提交</el-button>
      </template>
    </el-dialog>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="报修详情" width="800px">
      <!-- 流程状态展示 -->
      <div class="process-flow">
        <el-steps :active="getProcessStep(detail.status)" align-center>
          <el-step title="提交报修" :description="detail.createTime">
            <template #icon>
              <el-icon><Edit /></el-icon>
            </template>
          </el-step>
          <el-step title="审核" :description="detail.auditTime || '待审核'">
            <template #icon>
              <el-icon><Checked /></el-icon>
            </template>
          </el-step>
          <el-step title="维修中" :description="detail.repairStartTime || '待维修'">
            <template #icon>
              <el-icon><Tools /></el-icon>
            </template>
          </el-step>
          <el-step title="完成" :description="detail.repairEndTime || '待完成'">
            <template #icon>
              <el-icon><CircleCheck /></el-icon>
            </template>
          </el-step>
        </el-steps>
      </div>

      <el-divider content-position="left">基本信息</el-divider>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="设备名称">{{ detail.equipmentName }}</el-descriptions-item>
        <el-descriptions-item label="设备编号">{{ detail.equipmentCode }}</el-descriptions-item>
        <el-descriptions-item label="故障类型">{{ getFaultTypeName(detail.faultType) }}</el-descriptions-item>
        <el-descriptions-item label="紧急程度">
          <el-tag :type="getUrgencyTag(detail.urgency)">{{ getUrgencyName(detail.urgency) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusTag(detail.status)">{{ getStatusName(detail.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="报修时间">{{ detail.createTime }}</el-descriptions-item>
        <el-descriptions-item label="报修人">{{ detail.reporterName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ detail.contactPhone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="故障描述" :span="2">{{ detail.faultDescription }}</el-descriptions-item>
      </el-descriptions>

      <!-- 审核信息 -->
      <div v-if="detail.auditorName" style="margin-top: 20px">
        <el-divider content-position="left">审核信息</el-divider>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="审核人">{{ detail.auditorName }}</el-descriptions-item>
          <el-descriptions-item label="审核时间">{{ detail.auditTime }}</el-descriptions-item>
          <el-descriptions-item label="审核结果">
            <el-tag :type="detail.status === 'rejected' ? 'danger' : 'success'">
              {{ detail.status === 'rejected' ? '已驳回' : '已通过' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="审核意见">{{ detail.auditRemark || '-' }}</el-descriptions-item>
        </el-descriptions>
      </div>

      <!-- 维修信息 -->
      <div v-if="detail.maintainerName" style="margin-top: 20px">
        <el-divider content-position="left">维修信息</el-divider>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="维修人员">{{ detail.maintainerName }}</el-descriptions-item>
          <el-descriptions-item label="维修费用">{{ detail.repairCost ? `¥${detail.repairCost}` : '-' }}</el-descriptions-item>
          <el-descriptions-item label="开始时间">{{ detail.repairStartTime }}</el-descriptions-item>
          <el-descriptions-item label="完成时间">{{ detail.repairEndTime }}</el-descriptions-item>
          <el-descriptions-item label="维修内容" :span="2">{{ detail.repairContent }}</el-descriptions-item>
          <el-descriptions-item label="更换配件" :span="2">{{ detail.consumablesUsed || '-' }}</el-descriptions-item>
        </el-descriptions>
      </div>
      
      <!-- 维修记录时间线 -->
      <div v-if="detail.repairRecords && detail.repairRecords.length > 0" style="margin-top: 20px">
        <el-divider content-position="left">维修记录</el-divider>
        <el-timeline>
          <el-timeline-item 
            v-for="record in detail.repairRecords" 
            :key="record.id"
            :timestamp="record.createTime"
            placement="top"
          >
            <el-card>
              <p><strong>维修内容：</strong>{{ record.repairContent }}</p>
              <p v-if="record.replacementParts"><strong>更换配件：</strong>{{ record.replacementParts }}</p>
              <p v-if="record.cost"><strong>维修费用：</strong>¥{{ record.cost }}</p>
              <p><strong>维修人员：</strong>{{ record.maintainerName }}</p>
            </el-card>
          </el-timeline-item>
        </el-timeline>
      </div>
    </el-dialog>

    <!-- 审核弹窗 -->
    <el-dialog v-model="auditVisible" title="审核报修申请" width="500px">
      <el-form ref="auditFormRef" :model="auditForm" label-width="100px">
        <el-form-item label="审核结果" prop="passed">
          <el-radio-group v-model="auditForm.passed">
            <el-radio :value="true">通过</el-radio>
            <el-radio :value="false">驳回</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审核意见" prop="comment">
          <el-input v-model="auditForm.comment" type="textarea" :rows="3" placeholder="请输入审核意见" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="auditVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAudit">提交</el-button>
      </template>
    </el-dialog>

    <!-- 维修记录弹窗 -->
    <el-dialog v-model="recordVisible" title="录入维修记录" width="600px">
      <el-form ref="recordFormRef" :model="recordForm" label-width="100px">
        <el-form-item label="维修内容" prop="repairContent">
          <el-input v-model="recordForm.repairContent" type="textarea" :rows="4" placeholder="请详细描述维修内容" />
        </el-form-item>
        <el-form-item label="更换配件" prop="replacementParts">
          <el-input v-model="recordForm.replacementParts" placeholder="请输入更换的配件名称" />
        </el-form-item>
        <el-form-item label="维修费用" prop="cost">
          <el-input-number v-model="recordForm.cost" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="recordVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRecord">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { 
  getRepairList, 
  createRepair, 
  getRepairDetailWithRecords,
  approveRepair,
  rejectRepair,
  recordRepairDetail,
  completeRepair
} from '@/api/equipment-repair'
import { getEquipmentList } from '@/api/equipment'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const loading = ref(false)
const submitLoading = ref(false)
const addVisible = ref(false)
const detailVisible = ref(false)
const auditVisible = ref(false)
const recordVisible = ref(false)
const detail = ref({})
const total = ref(0)
const repairList = ref([])
const equipmentList = ref([])
const formRef = ref(null)
const auditFormRef = ref(null)
const recordFormRef = ref(null)

// 获取当前用户角色
const userRole = computed(() => {
  const roles = userStore.roles || []
  if (roles.includes('super_admin') || roles.includes('admin') || roles.includes('lab_manager')) {
    return 'admin'
  }
  if (roles.includes('teacher')) {
    return 'teacher'
  }
  if (roles.includes('student')) {
    return 'student'
  }
  return ''
})

// 获取当前用户ID
const currentUserId = computed(() => userStore.userInfo?.id || 0)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  equipmentName: '',
  status: ''
})

const form = reactive({
  equipmentId: '',
  faultType: '',
  urgency: 'medium',
  faultDescription: ''
})

const auditForm = reactive({
  passed: true,
  comment: ''
})

const recordForm = reactive({
  repairContent: '',
  replacementParts: '',
  cost: 0
})

const rules = {
  equipmentId: [{ required: true, message: '请选择设备', trigger: 'change' }],
  faultType: [{ required: true, message: '请选择故障类型', trigger: 'change' }],
  urgency: [{ required: true, message: '请选择紧急程度', trigger: 'change' }],
  faultDescription: [{ required: true, message: '请输入故障描述', trigger: 'blur' }]
}

const getFaultTypeName = (type) => {
  const map = { 'hardware': '硬件故障', 'software': '软件故障', 'network': '网络问题', 'power': '电源问题', 'other': '其他' }
  return map[type] || '未知'
}

const getUrgencyTag = (urgency) => {
  const map = { 'low': '', 'medium': 'warning', 'high': 'danger' }
  return map[urgency] || 'info'
}

const getUrgencyName = (urgency) => {
  const map = { 'low': '一般', 'medium': '较急', 'high': '紧急' }
  return map[urgency] || '未知'
}

const getStatusTag = (status) => {
  // 支持数字格式和英文格式
  const map = { 
    '0': 'warning', 'pending': 'warning',
    '1': 'primary', 'processing': 'primary', 'repairing': 'primary',
    '2': 'success', 'completed': 'success',
    '3': 'info', 'closed': 'info',
    '4': 'danger', 'rejected': 'danger'
  }
  return map[status] || 'info'
}

const getStatusName = (status) => {
  // 支持数字格式和英文格式
  const map = { 
    '0': '待处理', 'pending': '待处理',
    '1': '处理中', 'processing': '处理中', 'repairing': '维修中',
    '2': '已完成', 'completed': '已完成',
    '3': '已关闭', 'closed': '已关闭',
    '4': '已驳回', 'rejected': '已驳回'
  }
  return map[status] || '未知'
}

const getProcessStep = (status) => {
  // 支持数字格式和英文格式
  const map = { 
    '0': 0, 'pending': 0,
    '4': 1, 'rejected': 1,
    '1': 2, 'processing': 2, 'repairing': 2,
    '2': 4, 'completed': 4,
    '3': 4, 'closed': 4
  }
  return map[status] || 0
}

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getRepairList(queryParams)
    repairList.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const fetchEquipmentList = async () => {
  try {
    const res = await getEquipmentList({ pageNum: 1, pageSize: 1000 })
    equipmentList.value = res.data.list || []
  } catch (error) {
    console.error(error)
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  fetchList()
}

const handleReset = () => {
  queryParams.equipmentName = ''
  queryParams.status = ''
  queryParams.pageNum = 1
  fetchList()
}

const handleAdd = () => {
  form.equipmentId = ''
  form.faultType = ''
  form.urgency = 'medium'
  form.faultDescription = ''
  addVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    await createRepair(form)
    ElMessage.success('报修提交成功')
    addVisible.value = false
    fetchList()
  } finally {
    submitLoading.value = false
  }
}

const handleDetail = async (row) => {
  try {
    const res = await getRepairDetailWithRecords(row.id)
    detail.value = res.data
    detailVisible.value = true
  } catch (error) {
    ElMessage.error('获取详情失败')
  }
}

const handleAudit = (row) => {
  auditForm.passed = true
  auditForm.comment = ''
  detail.value = row
  auditVisible.value = true
}

const submitAudit = async () => {
  try {
    const auditData = {
      auditorId: localStorage.getItem('userId'),
      auditorName: localStorage.getItem('username') || '',
      remark: auditForm.comment
    }
    if (auditForm.passed) {
      await approveRepair(detail.value.id, auditData)
      ElMessage.success('审核通过')
    } else {
      await rejectRepair(detail.value.id, auditData)
      ElMessage.success('已驳回申请')
    }
    auditVisible.value = false
    fetchList()
  } catch (error) {
    ElMessage.error('审核失败')
  }
}

const handleRecord = (row) => {
  recordForm.repairContent = ''
  recordForm.replacementParts = ''
  recordForm.cost = 0
  detail.value = row
  recordVisible.value = true
}

const submitRecord = async () => {
  if (!recordForm.repairContent) {
    ElMessage.warning('请输入维修内容')
    return
  }
  try {
    const recordData = {
      maintainerId: localStorage.getItem('userId'),
      maintainerName: localStorage.getItem('username') || '',
      repairContent: recordForm.repairContent,
      consumablesUsed: recordForm.replacementParts || null
    }
    await recordRepairDetail(detail.value.id, recordData)
    ElMessage.success('维修记录成功')
    recordVisible.value = false
    fetchList()
  } catch (error) {
    ElMessage.error('维修记录失败')
  }
}

const handleComplete = async (row) => {
  try {
    await ElMessageBox.confirm('确认完成此维修工单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const completeData = {
      repairResult: '已完成',
      repairCost: 0
    }
    await completeRepair(row.id, completeData)
    ElMessage.success('维修已完成')
    fetchList()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const handleReapply = (row) => {
  detail.value = row
  form.equipmentId = row.equipmentId
  form.faultType = row.faultType
  form.urgency = row.urgency
  form.faultDescription = row.faultDescription
  addVisible.value = true
}

onMounted(() => {
  fetchList()
  fetchEquipmentList()
})
</script>

<style lang="scss" scoped>
.equipment-repair-container {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>