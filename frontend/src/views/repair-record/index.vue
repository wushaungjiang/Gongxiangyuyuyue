<template>
  <div class="repair-record-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>维修记录管理</span>
          <el-button type="primary" @click="handleAdd">新增维修记录</el-button>
        </div>
      </template>

      <!-- 搜索 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="工单编号">
          <el-input v-model="queryParams.repairId" placeholder="请输入工单编号" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="设备名称">
          <el-input v-model="queryParams.equipmentName" placeholder="请输入设备名称" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="维修人员">
          <el-input v-model="queryParams.maintainerName" placeholder="请输入维修人员" clearable style="width: 150px" />
        </el-form-item>
        <el-form-item label="维修时间">
          <el-date-picker
            v-model="queryParams.repairTimeRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 维修记录列表 -->
      <el-table :data="recordList" v-loading="loading" stripe>
        <el-table-column prop="repairId" label="工单编号" width="100" />
        <el-table-column prop="equipmentName" label="设备名称" min-width="150" />
        <el-table-column prop="maintainerName" label="维修人员" width="120" />
        <el-table-column prop="repairContent" label="维修内容" min-width="200" show-overflow-tooltip />
        <el-table-column prop="consumablesUsed" label="更换配件" min-width="150" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.consumablesUsed || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="repairCost" label="维修费用" width="100">
          <template #default="{ row }">
            {{ row.repairCost ? `¥${row.repairCost}` : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="repairStartTime" label="开始时间" width="160" />
        <el-table-column prop="repairEndTime" label="完成时间" width="160" />
        <el-table-column prop="repairResult" label="维修结果" width="100">
          <template #default="{ row }">
            <el-tag :type="getResultTag(row.repairResult)">
              {{ getResultName(row.repairResult) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDetail(row)">详情</el-button>
            <el-button type="warning" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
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

    <!-- 新增/编辑维修记录弹窗 -->
    <el-dialog v-model="addVisible" :title="editMode ? '编辑维修记录' : '新增维修记录'" width="700px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="关联工单" prop="repairId" v-if="!editMode">
          <el-select v-model="form.repairId" placeholder="请选择待维修的工单" filterable style="width: 100%">
            <el-option
              v-for="item in pendingRepairList"
              :key="item.id"
              :label="`${item.id} - ${item.equipmentName} (${item.faultDescription})`"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="设备名称" v-if="editMode">
          <el-input v-model="form.equipmentName" disabled />
        </el-form-item>
        <el-form-item label="维修人员" prop="maintainerId">
          <el-select v-model="form.maintainerId" placeholder="请选择维修人员" filterable style="width: 100%">
            <el-option
              v-for="item in maintainerList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="维修内容" prop="repairContent">
          <el-input v-model="form.repairContent" type="textarea" :rows="4" placeholder="请详细描述维修内容" />
        </el-form-item>
        <el-form-item label="更换配件">
          <el-input v-model="form.consumablesUsed" placeholder="请输入更换的配件名称（多个用逗号分隔）" />
        </el-form-item>
        <el-form-item label="维修费用">
          <el-input-number v-model="form.repairCost" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="维修开始时间" prop="repairStartTime">
          <el-date-picker
            v-model="form.repairStartTime"
            type="datetime"
            placeholder="选择开始时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="维修完成时间" prop="repairEndTime">
          <el-date-picker
            v-model="form.repairEndTime"
            type="datetime"
            placeholder="选择完成时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="维修结果" prop="repairResult">
          <el-radio-group v-model="form.repairResult">
            <el-radio value="SUCCESS">维修成功</el-radio>
            <el-radio value="PARTIAL">部分修复</el-radio>
            <el-radio value="FAILED">维修失败</el-radio>
            <el-radio value="PENDING">待继续维修</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="请输入备注信息" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">提交</el-button>
      </template>
    </el-dialog>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="维修记录详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="工单编号">{{ detail.repairId }}</el-descriptions-item>
        <el-descriptions-item label="设备名称">{{ detail.equipmentName }}</el-descriptions-item>
        <el-descriptions-item label="维修人员">{{ detail.maintainerName }}</el-descriptions-item>
        <el-descriptions-item label="维修费用">
          {{ detail.repairCost ? `¥${detail.repairCost}` : '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ detail.repairStartTime }}</el-descriptions-item>
        <el-descriptions-item label="完成时间">{{ detail.repairEndTime }}</el-descriptions-item>
        <el-descriptions-item label="维修结果">
          <el-tag :type="getResultTag(detail.repairResult)">{{ getResultName(detail.repairResult) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="维修时长">
          {{ calculateDuration(detail.repairStartTime, detail.repairEndTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="维修内容" :span="2">{{ detail.repairContent }}</el-descriptions-item>
        <el-descriptions-item label="更换配件" :span="2">{{ detail.consumablesUsed || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detail.remark || '-' }}</el-descriptions-item>
      </el-descriptions>

      <!-- 关联工单信息 -->
      <div v-if="detail.repairOrder" style="margin-top: 20px">
        <el-divider>关联工单信息</el-divider>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="报修人">{{ detail.repairOrder.reporterName }}</el-descriptions-item>
          <el-descriptions-item label="报修时间">{{ detail.repairOrder.createTime }}</el-descriptions-item>
          <el-descriptions-item label="故障类型">{{ getFaultTypeName(detail.repairOrder.faultType) }}</el-descriptions-item>
          <el-descriptions-item label="紧急程度">
            <el-tag :type="getUrgencyTag(detail.repairOrder.urgency)">
              {{ getUrgencyName(detail.repairOrder.urgency) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="故障描述" :span="2">{{ detail.repairOrder.faultDescription }}</el-descriptions-item>
          <el-descriptions-item label="审核人">{{ detail.repairOrder.auditorName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="审核时间">{{ detail.repairOrder.auditTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="审核意见" :span="2">{{ detail.repairOrder.auditRemark || '-' }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  getRepairRecordList,
  createRepairRecord,
  updateRepairRecord,
  deleteRepairRecord,
  getRepairRecordDetail,
  getPendingRepairList
} from '@/api/repair-record'
import { getUserList } from '@/api/user'

const loading = ref(false)
const submitLoading = ref(false)
const addVisible = ref(false)
const detailVisible = ref(false)
const editMode = ref(false)
const detail = ref({})
const total = ref(0)
const recordList = ref([])
const pendingRepairList = ref([])
const maintainerList = ref([])
const formRef = ref(null)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  repairId: '',
  equipmentName: '',
  maintainerName: '',
  repairTimeRange: null
})

const form = reactive({
  id: null,
  repairId: '',
  equipmentName: '',
  maintainerId: '',
  maintainerName: '',
  repairContent: '',
  consumablesUsed: '',
  repairCost: 0,
  repairStartTime: null,
  repairEndTime: null,
  repairResult: 'SUCCESS',
  remark: ''
})

const rules = {
  repairId: [{ required: true, message: '请选择关联工单', trigger: 'change' }],
  maintainerId: [{ required: true, message: '请选择维修人员', trigger: 'change' }],
  repairContent: [{ required: true, message: '请输入维修内容', trigger: 'blur' }],
  repairStartTime: [{ required: true, message: '请选择维修开始时间', trigger: 'change' }],
  repairEndTime: [{ required: true, message: '请选择维修完成时间', trigger: 'change' }],
  repairResult: [{ required: true, message: '请选择维修结果', trigger: 'change' }]
}

const getResultTag = (result) => {
  const map = { 'SUCCESS': 'success', 'PARTIAL': 'warning', 'FAILED': 'danger', 'PENDING': 'info' }
  return map[result] || 'info'
}

const getResultName = (result) => {
  const map = { 'SUCCESS': '维修成功', 'PARTIAL': '部分修复', 'FAILED': '维修失败', 'PENDING': '待继续维修' }
  return map[result] || '未知'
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

const calculateDuration = (startTime, endTime) => {
  if (!startTime || !endTime) return '-'
  const start = new Date(startTime)
  const end = new Date(endTime)
  const diff = end - start
  const hours = Math.floor(diff / (1000 * 60 * 60))
  const minutes = Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60))
  return `${hours}小时${minutes}分钟`
}

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getRepairRecordList(queryParams)
    recordList.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const fetchPendingRepairList = async () => {
  try {
    const res = await getPendingRepairList()
    pendingRepairList.value = res.data || []
  } catch (error) {
    console.error(error)
  }
}

const fetchMaintainerList = async () => {
  try {
    const res = await getUserList({ pageNum: 1, pageSize: 100, role: 'TEACHER' })
    maintainerList.value = res.data.list || []
  } catch (error) {
    console.error(error)
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  fetchList()
}

const handleReset = () => {
  queryParams.repairId = ''
  queryParams.equipmentName = ''
  queryParams.maintainerName = ''
  queryParams.repairTimeRange = null
  queryParams.pageNum = 1
  fetchList()
}

const handleAdd = () => {
  editMode.value = false
  form.id = null
  form.repairId = ''
  form.equipmentName = ''
  form.maintainerId = ''
  form.maintainerName = ''
  form.repairContent = ''
  form.consumablesUsed = ''
  form.repairCost = 0
  form.repairStartTime = null
  form.repairEndTime = null
  form.repairResult = 'SUCCESS'
  form.remark = ''
  addVisible.value = true
  fetchPendingRepairList()
}

const handleEdit = (row) => {
  editMode.value = true
  form.id = row.id
  form.repairId = row.repairId
  form.equipmentName = row.equipmentName
  form.maintainerId = row.maintainerId
  form.maintainerName = row.maintainerName
  form.repairContent = row.repairContent
  form.consumablesUsed = row.consumablesUsed
  form.repairCost = row.repairCost
  form.repairStartTime = row.repairStartTime
  form.repairEndTime = row.repairEndTime
  form.repairResult = row.repairResult
  form.remark = row.remark
  addVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    if (editMode.value) {
      await updateRepairRecord(form.id, form)
      ElMessage.success('维修记录更新成功')
    } else {
      await createRepairRecord(form)
      ElMessage.success('维修记录创建成功')
    }
    addVisible.value = false
    fetchList()
  } finally {
    submitLoading.value = false
  }
}

const handleDetail = async (row) => {
  try {
    const res = await getRepairRecordDetail(row.id)
    detail.value = res.data
    detailVisible.value = true
  } catch (error) {
    ElMessage.error('获取详情失败')
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确认删除此维修记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteRepairRecord(row.id)
    ElMessage.success('删除成功')
    fetchList()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  fetchList()
  fetchMaintainerList()
})
</script>

<style lang="scss" scoped>
.repair-record-container {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>