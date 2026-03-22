<template>
  <div class="operation-log-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>操作日志</span>
        </div>
      </template>

      <!-- 搜索 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="操作人">
          <el-input v-model="queryParams.operatorName" placeholder="请输入操作人" clearable style="width: 150px" />
        </el-form-item>
        <el-form-item label="操作类型">
          <el-select v-model="queryParams.operationType" placeholder="全部类型" clearable style="width: 150px">
            <el-option label="登录" value="login" />
            <el-option label="新增" value="create" />
            <el-option label="修改" value="update" />
            <el-option label="删除" value="delete" />
            <el-option label="审核" value="approve" />
            <el-option label="导出" value="export" />
          </el-select>
        </el-form-item>
        <el-form-item label="操作模块">
          <el-select v-model="queryParams.module" placeholder="全部模块" clearable style="width: 150px">
            <el-option label="用户管理" value="user" />
            <el-option label="场地管理" value="lab_room" />
            <el-option label="设备管理" value="equipment" />
            <el-option label="耗材管理" value="consumable" />
            <el-option label="预约管理" value="reservation" />
            <el-option label="系统设置" value="system" />
          </el-select>
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="queryParams.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="success" @click="handleExport">导出</el-button>
        </el-form-item>
      </el-form>

      <!-- 日志列表 -->
      <el-table :data="logList" v-loading="loading" stripe>
        <el-table-column prop="operatorName" label="操作人" width="120" />
        <el-table-column prop="module" label="操作模块" width="120">
          <template #default="{ row }">
            <el-tag>{{ getModuleName(row.module) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operationType" label="操作类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getOperationTypeTag(row.operationType)">
              {{ getOperationTypeName(row.operationType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="操作描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="ip" label="IP地址" width="140" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 'success' ? 'success' : 'danger'">
              {{ row.status === 'success' ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="操作时间" width="160" />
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
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="fetchList"
        @current-change="fetchList"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="日志详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="操作人">{{ detail.operatorName }}</el-descriptions-item>
        <el-descriptions-item label="操作模块">{{ getModuleName(detail.module) }}</el-descriptions-item>
        <el-descriptions-item label="操作类型">{{ getOperationTypeName(detail.operationType) }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="detail.status === 'success' ? 'success' : 'danger'">
            {{ detail.status === 'success' ? '成功' : '失败' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="IP地址">{{ detail.ip }}</el-descriptions-item>
        <el-descriptions-item label="操作时间">{{ detail.createTime }}</el-descriptions-item>
        <el-descriptions-item label="操作描述" :span="2">{{ detail.description }}</el-descriptions-item>
        <el-descriptions-item label="请求参数" :span="2">
          <el-input v-model="detail.requestParams" type="textarea" :rows="4" readonly />
        </el-descriptions-item>
        <el-descriptions-item label="响应结果" :span="2">
          <el-input v-model="detail.responseResult" type="textarea" :rows="4" readonly />
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getOperationLogList, exportOperationLog } from '@/api/operation-log'

const loading = ref(false)
const detailVisible = ref(false)
const detail = ref({})
const total = ref(0)
const logList = ref([])

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  operatorName: '',
  operationType: '',
  module: '',
  dateRange: []
})

const getModuleName = (module) => {
  const map = {
    'user': '用户管理',
    'lab_room': '场地管理',
    'equipment': '设备管理',
    'consumable': '耗材管理',
    'reservation': '预约管理',
    'system': '系统设置'
  }
  return map[module] || module
}

const getOperationTypeTag = (type) => {
  const map = {
    'login': 'success',
    'create': 'primary',
    'update': 'warning',
    'delete': 'danger',
    'approve': 'info',
    'export': ''
  }
  return map[type] || 'info'
}

const getOperationTypeName = (type) => {
  const map = {
    'login': '登录',
    'create': '新增',
    'update': '修改',
    'delete': '删除',
    'approve': '审核',
    'export': '导出'
  }
  return map[type] || type
}

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getOperationLogList(queryParams)
    logList.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  fetchList()
}

const handleReset = () => {
  queryParams.operatorName = ''
  queryParams.operationType = ''
  queryParams.module = ''
  queryParams.dateRange = []
  queryParams.pageNum = 1
  fetchList()
}

const handleExport = async () => {
  try {
    const res = await exportOperationLog(queryParams)
    const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `操作日志_${new Date().toISOString().slice(0, 10)}.xlsx`
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (error) {
    console.error(error)
  }
}

const handleDetail = (row) => {
  detail.value = row
  detailVisible.value = true
}

onMounted(() => {
  fetchList()
})
</script>

<style lang="scss" scoped>
.operation-log-container {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>