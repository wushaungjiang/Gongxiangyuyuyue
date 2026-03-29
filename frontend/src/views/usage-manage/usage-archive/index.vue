<template>
  <div class="usage-archive">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>使用记录归档</span>
          <el-button type="primary" @click="handleArchive">归档选中记录</el-button>
        </div>
      </template>
      
      <!-- 搜索表单 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="归档类型">
          <el-select v-model="queryParams.archiveType" placeholder="请选择类型" clearable>
            <el-option label="实验室使用" value="LAB_USAGE" />
            <el-option label="设备使用" value="EQUIPMENT_USAGE" />
            <el-option label="耗材使用" value="CONSUMABLE_USAGE" />
          </el-select>
        </el-form-item>
        <el-form-item label="归档时间">
          <el-date-picker
            v-model="queryParams.archiveTime"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 数据表格 -->
      <el-table :data="tableData" v-loading="loading" border stripe @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="archiveType" label="归档类型" width="120">
          <template #default="{ row }">
            {{ getArchiveTypeText(row.archiveType) }}
          </template>
        </el-table-column>
        <el-table-column prop="resourceName" label="资源名称" width="150" />
        <el-table-column prop="userName" label="使用人" width="100" />
        <el-table-column prop="usageTime" label="使用时间" width="160" />
        <el-table-column prop="archiveTime" label="归档时间" width="160" />
        <el-table-column prop="archiveByName" label="归档人" width="100" />
        <el-table-column prop="remark" label="备注" min-width="200" show-overflow-tooltip />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
            <el-button type="primary" link @click="handleExport(row)">导出</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <el-pagination
        v-model:current-page="queryParams.page"
        v-model:page-size="queryParams.size"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </el-card>
    
    <!-- 归档对话框 -->
    <el-dialog v-model="archiveDialogVisible" title="归档使用记录" width="600px">
      <el-form :model="archiveForm" :rules="archiveRules" ref="archiveFormRef" label-width="100px">
        <el-form-item label="归档类型" prop="archiveType">
          <el-select v-model="archiveForm.archiveType" placeholder="请选择归档类型">
            <el-option label="实验室使用" value="LAB_USAGE" />
            <el-option label="设备使用" value="EQUIPMENT_USAGE" />
            <el-option label="耗材使用" value="CONSUMABLE_USAGE" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始日期" prop="startDate">
          <el-date-picker v-model="archiveForm.startDate" type="date" placeholder="请选择开始日期" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="结束日期" prop="endDate">
          <el-date-picker v-model="archiveForm.endDate" type="date" placeholder="请选择结束日期" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="archiveForm.remark" type="textarea" :rows="3" placeholder="请输入归档备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="archiveDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitArchive">确定归档</el-button>
      </template>
    </el-dialog>
    
    <!-- 详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="归档详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="归档类型">{{ getArchiveTypeText(currentDetail.archiveType) }}</el-descriptions-item>
        <el-descriptions-item label="资源名称">{{ currentDetail.resourceName }}</el-descriptions-item>
        <el-descriptions-item label="使用人">{{ currentDetail.userName }}</el-descriptions-item>
        <el-descriptions-item label="使用时间">{{ currentDetail.usageTime }}</el-descriptions-item>
        <el-descriptions-item label="归档时间">{{ currentDetail.archiveTime }}</el-descriptions-item>
        <el-descriptions-item label="归档人">{{ currentDetail.archiveByName }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ currentDetail.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
      <div v-if="currentDetail.archiveData" style="margin-top: 20px">
        <h4>归档数据详情</h4>
        <el-table :data="parseArchiveData(currentDetail.archiveData)" border stripe max-height="400">
          <el-table-column prop="field" label="字段" width="150" />
          <el-table-column prop="value" label="值" />
        </el-table>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as usageManageApi from '@/api/usageManage'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const selectedRows = ref([])
const archiveDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const archiveFormRef = ref(null)
const currentDetail = ref({})

const queryParams = reactive({
  page: 1,
  size: 10,
  archiveType: '',
  archiveTime: null
})

const archiveForm = reactive({
  archiveType: '',
  startDate: '',
  endDate: '',
  remark: ''
})

const archiveRules = {
  archiveType: [{ required: true, message: '请选择归档类型', trigger: 'change' }],
  startDate: [{ required: true, message: '请选择开始日期', trigger: 'change' }],
  endDate: [{ required: true, message: '请选择结束日期', trigger: 'change' }]
}

onMounted(() => {
  loadData()
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await api.usageArchive.list(queryParams)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.page = 1
  loadData()
}

const handleReset = () => {
  queryParams.archiveType = ''
  queryParams.archiveTime = null
  handleSearch()
}

const handleSelectionChange = (rows) => {
  selectedRows.value = rows
}

const handleArchive = () => {
  Object.assign(archiveForm, {
    archiveType: '',
    startDate: '',
    endDate: '',
    remark: ''
  })
  archiveDialogVisible.value = true
}

const handleSubmitArchive = async () => {
  try {
    await archiveFormRef.value.validate()
    await api.usageArchive.create(archiveForm)
    ElMessage.success('归档成功')
    archiveDialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('归档失败')
  }
}

const handleView = (row) => {
  currentDetail.value = row
  detailDialogVisible.value = true
}

const handleExport = async (row) => {
  try {
    const res = await api.usageArchive.export(row.id)
    const blob = new Blob([res], { type: 'application/json' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `archive-${row.id}.json`
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (error) {
    ElMessage.error('导出失败')
  }
}

const handleSizeChange = (size) => {
  queryParams.size = size
  loadData()
}

const handleCurrentChange = (page) => {
  queryParams.page = page
  loadData()
}

const getArchiveTypeText = (type) => {
  const map = {
    'LAB_USAGE': '实验室使用',
    'EQUIPMENT_USAGE': '设备使用',
    'CONSUMABLE_USAGE': '耗材使用'
  }
  return map[type] || type
}

const parseArchiveData = (data) => {
  try {
    const obj = JSON.parse(data)
    return Object.entries(obj).map(([field, value]) => ({
      field,
      value: typeof value === 'object' ? JSON.stringify(value, null, 2) : String(value)
    }))
  } catch {
    return []
  }
}
</script>

<style scoped>
.usage-archive {
  padding: 0;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.search-form {
  margin-bottom: 20px;
}
.el-pagination {
  margin-top: 20px;
  justify-content: flex-end;
}
</style>