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
            <el-option label="待处理" value="pending" />
            <el-option label="处理中" value="processing" />
            <el-option label="已完成" value="completed" />
            <el-option label="已关闭" value="closed" />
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
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDetail(row)">详情</el-button>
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
    <el-dialog v-model="detailVisible" title="报修详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="设备名称">{{ detail.equipmentName }}</el-descriptions-item>
        <el-descriptions-item label="设备编号">{{ detail.equipmentCode }}</el-descriptions-item>
        <el-descriptions-item label="故障类型">{{ getFaultTypeName(detail.faultType) }}</el-descriptions-item>
        <el-descriptions-item label="紧急程度">{{ getUrgencyName(detail.urgency) }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusTag(detail.status)">{{ getStatusName(detail.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="报修时间">{{ detail.createTime }}</el-descriptions-item>
        <el-descriptions-item label="故障描述" :span="2">{{ detail.faultDescription }}</el-descriptions-item>
        <el-descriptions-item label="处理人" v-if="detail.handlerName">{{ detail.handlerName }}</el-descriptions-item>
        <el-descriptions-item label="处理时间" v-if="detail.handleTime">{{ detail.handleTime }}</el-descriptions-item>
        <el-descriptions-item label="处理结果" :span="2" v-if="detail.handleResult">{{ detail.handleResult }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getRepairList, createRepair } from '@/api/equipment-repair'
import { getEquipmentList } from '@/api/equipment'

const loading = ref(false)
const submitLoading = ref(false)
const addVisible = ref(false)
const detailVisible = ref(false)
const detail = ref({})
const total = ref(0)
const repairList = ref([])
const equipmentList = ref([])
const formRef = ref(null)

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
  const map = { 'pending': 'warning', 'processing': 'primary', 'completed': 'success', 'closed': 'info' }
  return map[status] || 'info'
}

const getStatusName = (status) => {
  const map = { 'pending': '待处理', 'processing': '处理中', 'completed': '已完成', 'closed': '已关闭' }
  return map[status] || '未知'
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

const handleDetail = (row) => {
  detail.value = row
  detailVisible.value = true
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