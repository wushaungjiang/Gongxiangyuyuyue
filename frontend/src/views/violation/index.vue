<template>
  <div class="violation-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>违规记录</span>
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
            <el-option label="生效中" value="active" />
            <el-option label="已解除" value="released" />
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
        <el-table-column prop="realName" label="真实姓名" width="100" />
        <el-table-column prop="resourceName" label="相关资源" min-width="150" />
        <el-table-column prop="violationType" label="违规类型" width="120">
          <template #default="{ row }">
            <el-tag type="danger">{{ getViolationTypeName(row.violationType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="违规描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="penalty" label="处罚措施" width="150" />
        <el-table-column prop="penaltyDays" label="禁用天数" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'active' ? 'warning' : 'success'">
              {{ row.status === 'active' ? '生效中' : '已解除' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="记录时间" width="160" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button 
              v-if="row.status === 'active'" 
              type="success" 
              link 
              @click="handleRelease(row)"
            >
              解除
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
        <el-form-item label="相关资源" prop="resourceId">
          <el-input v-model="form.resourceName" placeholder="请输入相关资源名称" />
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
        <el-form-item label="违规描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入违规描述" />
        </el-form-item>
        <el-form-item label="处罚措施" prop="penalty">
          <el-input v-model="form.penalty" placeholder="请输入处罚措施" />
        </el-form-item>
        <el-form-item label="禁用天数" prop="penaltyDays">
          <el-input-number v-model="form.penaltyDays" :min="0" :max="365" placeholder="禁用天数" />
          <span style="margin-left: 10px; color: #909399">（0表示不禁用）</span>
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
        <el-descriptions-item label="真实姓名">{{ detail.realName }}</el-descriptions-item>
        <el-descriptions-item label="相关资源">{{ detail.resourceName }}</el-descriptions-item>
        <el-descriptions-item label="违规类型">{{ getViolationTypeName(detail.violationType) }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="detail.status === 'active' ? 'warning' : 'success'">
            {{ detail.status === 'active' ? '生效中' : '已解除' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="禁用天数">{{ detail.penaltyDays }}天</el-descriptions-item>
        <el-descriptions-item label="违规描述" :span="2">{{ detail.description }}</el-descriptions-item>
        <el-descriptions-item label="处罚措施" :span="2">{{ detail.penalty }}</el-descriptions-item>
        <el-descriptions-item label="记录时间">{{ detail.createTime }}</el-descriptions-item>
        <el-descriptions-item label="解除时间">{{ detail.releaseTime || '-' }}</el-descriptions-item>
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
  resourceName: '',
  violationType: '',
  description: '',
  penalty: '',
  penaltyDays: 7
})

const rules = {
  userId: [{ required: true, message: '请选择用户', trigger: 'change' }],
  violationType: [{ required: true, message: '请选择违规类型', trigger: 'change' }],
  description: [{ required: true, message: '请输入违规描述', trigger: 'blur' }],
  penalty: [{ required: true, message: '请输入处罚措施', trigger: 'blur' }]
}

const getViolationTypeName = (type) => {
  const map = {
    'damage': '设备损坏',
    'late_return': '逾期归还',
    'misuse': '违规使用',
    'safety': '安全违规',
    'other': '其他'
  }
  return map[type] || '未知'
}

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getViolationList(queryParams)
    violationList.value = res.data.list || []
    total.value = res.data.total || 0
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
  form.resourceName = ''
  form.violationType = ''
  form.description = ''
  form.penalty = ''
  form.penaltyDays = 7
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