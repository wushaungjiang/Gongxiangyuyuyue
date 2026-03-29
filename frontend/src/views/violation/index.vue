<template>
  <div class="violation-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>违规记录</span>
          <el-button type="primary" @click="handleAdd">登记违规</el-button>
        </div>
      </template>

      <!-- 搜索 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="用户名">
          <el-input v-model="queryParams.userName" placeholder="请输入用户名" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="违规类型">
          <el-select v-model="queryParams.violationType" placeholder="全部类型" clearable style="width: 150px">
            <el-option label="设备损坏" value="damage" />
            <el-option label="逾期归还" value="late_return" />
            <el-option label="违规使用" value="misuse" />
            <el-option label="安全违规" value="safety" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部状态" clearable style="width: 120px">
            <el-option label="待处理" value="PENDING" />
            <el-option label="已处理" value="RESOLVED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 违规列表 -->
      <el-table :data="violationList" v-loading="loading" stripe>
        <el-table-column prop="userName" label="用户名" width="120" />
        <el-table-column prop="resourceType" label="资源类型" width="100">
          <template #default="{ row }">
            {{ getResourceTypeName(row.resourceType) }}
          </template>
        </el-table-column>
        <el-table-column prop="resourceName" label="资源名称" width="150" show-overflow-tooltip />
        <el-table-column prop="violationType" label="违规类型" width="100">
          <template #default="{ row }">
            <el-tag type="danger">{{ getViolationTypeName(row.violationType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="violationDesc" label="违规描述" min-width="180" show-overflow-tooltip />
        <el-table-column prop="penaltyType" label="处罚类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getPenaltyTypeStyle(row.penaltyType)">{{ getPenaltyTypeName(row.penaltyType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="penaltyScore" label="扣分" width="80" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusStyle(row.status)">
              {{ getStatusName(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="记录时间" width="160" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button 
              v-if="row.status === 'PENDING'" 
              type="success" 
              link 
              @click="handleRelease(row)"
            >
              处理
            </el-button>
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

    <!-- 新增违规弹窗 -->
    <el-dialog v-model="addVisible" title="登记违规记录" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="用户" prop="userId">
          <el-select v-model="form.userId" placeholder="请选择用户" filterable style="width: 100%">
            <el-option
              v-for="item in userList"
              :key="item.id"
              :label="`${item.realName || item.userName} (${item.userName})`"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="资源类型" prop="resourceType">
          <el-select v-model="form.resourceType" placeholder="请选择资源类型" style="width: 100%">
            <el-option label="场地" value="lab" />
            <el-option label="设备" value="equipment" />
            <el-option label="耗材" value="consumable" />
          </el-select>
        </el-form-item>
        <el-form-item label="资源名称" prop="resourceName">
          <el-input v-model="form.resourceName" placeholder="请输入资源名称" />
        </el-form-item>
        <el-form-item label="违规类型" prop="violationType">
          <el-select v-model="form.violationType" placeholder="请选择违规类型" style="width: 100%">
            <el-option label="设备损坏" value="damage" />
            <el-option label="逾期归还" value="late_return" />
            <el-option label="违规使用" value="misuse" />
            <el-option label="安全违规" value="safety" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="违规描述" prop="violationDesc">
          <el-input v-model="form.violationDesc" type="textarea" :rows="3" placeholder="请输入违规描述" />
        </el-form-item>
        <el-form-item label="处罚类型" prop="penaltyType">
          <el-select v-model="form.penaltyType" placeholder="请选择处罚类型" style="width: 100%">
            <el-option label="警告" value="warning" />
            <el-option label="禁用" value="ban" />
            <el-option label="扣分" value="score" />
          </el-select>
        </el-form-item>
        <el-form-item label="禁用天数" prop="penaltyDays" v-if="form.penaltyType === 'ban'">
          <el-input-number v-model="form.penaltyDays" :min="1" :max="365" placeholder="禁用天数" />
        </el-form-item>
        <el-form-item label="扣分分数" prop="penaltyScore" v-if="form.penaltyType === 'score'">
          <el-input-number v-model="form.penaltyScore" :min="1" :max="100" placeholder="扣分分数" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">提交</el-button>
      </template>
    </el-dialog>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="违规详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="用户名">{{ detail.userName }}</el-descriptions-item>
        <el-descriptions-item label="资源类型">{{ getResourceTypeName(detail.resourceType) }}</el-descriptions-item>
        <el-descriptions-item label="资源名称">{{ detail.resourceName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="违规类型">{{ getViolationTypeName(detail.violationType) }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusStyle(detail.status)">
            {{ getStatusName(detail.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="处罚类型">
          <el-tag :type="getPenaltyTypeStyle(detail.penaltyType)">{{ getPenaltyTypeName(detail.penaltyType) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="违规描述" :span="2">{{ detail.violationDesc }}</el-descriptions-item>
        <el-descriptions-item label="禁用天数">{{ detail.penaltyDays || '-' }}</el-descriptions-item>
        <el-descriptions-item label="扣分分数">{{ detail.penaltyScore || '-' }}</el-descriptions-item>
        <el-descriptions-item label="记录时间">{{ detail.createTime }}</el-descriptions-item>
        <el-descriptions-item label="处理人">{{ detail.handlerName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="处理意见" :span="2">{{ detail.handleComment || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getViolationList, createViolation, releaseViolation } from '@/api/violation'
import { getUserList } from '@/api/user-manage'

const loading = ref(false)
const submitLoading = ref(false)
const addVisible = ref(false)
const detailVisible = ref(false)
const detail = ref({})
const total = ref(0)
const violationList = ref([])
const userList = ref([])
const formRef = ref(null)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  userName: '',
  violationType: '',
  status: ''
})

const form = reactive({
  userId: '',
  resourceType: '',
  resourceName: '',
  violationType: '',
  violationDesc: '',
  penaltyType: '',
  penaltyDays: null,
  penaltyScore: null
})

const rules = {
  userId: [{ required: true, message: '请选择用户', trigger: 'change' }],
  violationType: [{ required: true, message: '请选择违规类型', trigger: 'change' }],
  violationDesc: [{ required: true, message: '请输入违规描述', trigger: 'blur' }],
  penaltyType: [{ required: true, message: '请选择处罚类型', trigger: 'change' }]
}

const getViolationTypeName = (type) => {
  const map = {
    'damage': '设备损坏',
    'late_return': '逾期归还',
    'misuse': '违规使用',
    'safety': '安全违规',
    'other': '其他'
  }
  return map[type] || type || '未知'
}

const getPenaltyTypeName = (type) => {
  const map = {
    'warning': '警告',
    'ban': '禁用',
    'score': '扣分'
  }
  return map[type] || type || '-'
}

const getPenaltyTypeStyle = (type) => {
  const map = {
    'warning': 'warning',
    'ban': 'danger',
    'score': 'danger'
  }
  return map[type] || 'info'
}

const getStatusName = (status) => {
  const map = {
    'PENDING': '待处理',
    'RESOLVED': '已处理'
  }
  return map[status] || status || '未知'
}

const getStatusStyle = (status) => {
  const map = {
    'PENDING': 'warning',
    'RESOLVED': 'success'
  }
  return map[status] || 'info'
}

const getResourceTypeName = (type) => {
  const map = {
    'lab': '场地',
    'equipment': '设备',
    'consumable': '耗材'
  }
  return map[type] || type || '-'
}

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getViolationList(queryParams)
    console.log('违规记录响应:', res)
    violationList.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('获取违规记录失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchUserList = async () => {
  try {
    const res = await getUserList({ page: 0, size: 1000 })
    userList.value = res.data.content || []
  } catch (error) {
    console.error(error)
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  fetchList()
}

const handleReset = () => {
  queryParams.userName = ''
  queryParams.violationType = ''
  queryParams.status = ''
  queryParams.pageNum = 1
  fetchList()
}

const handleAdd = () => {
  form.userId = ''
  form.resourceType = ''
  form.resourceName = ''
  form.violationType = ''
  form.violationDesc = ''
  form.penaltyType = ''
  form.penaltyDays = null
  form.penaltyScore = null
  addVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    await createViolation(form)
    ElMessage.success('登记成功')
    addVisible.value = false
    fetchList()
  } finally {
    submitLoading.value = false
  }
}

const handleRelease = async (row) => {
  try {
    await ElMessageBox.confirm('确定要解除该违规记录吗？', '提示', {
      type: 'warning'
    })
    await releaseViolation(row.id)
    ElMessage.success('解除成功')
    fetchList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const handleDetail = (row) => {
  detail.value = row
  detailVisible.value = true
}

onMounted(() => {
  fetchList()
  fetchUserList()
})
</script>

<style lang="scss" scoped>
.violation-container {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>