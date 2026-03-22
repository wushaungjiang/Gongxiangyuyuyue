<template>
  <div class="data-export">
    <el-card>
      <template #header>
        <span>数据统计导出</span>
      </template>

      <el-form :model="exportForm" :rules="exportRules" ref="exportFormRef" label-width="120px">
        <el-form-item label="数据类型" prop="dataType">
          <el-select v-model="exportForm.dataType" placeholder="请选择数据类型" style="width: 100%">
            <el-option label="预约记录" value="reservation" />
            <el-option label="使用记录" value="usage" />
            <el-option label="违规记录" value="violation" />
            <el-option label="设备报修" value="repair" />
            <el-option label="耗材使用" value="consumable" />
            <el-option label="用户数据" value="user" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="时间范围" prop="timeRange">
          <el-date-picker
            v-model="exportForm.timeRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleExport" :loading="exporting">
            <el-icon><Download /></el-icon>
            导出数据
          </el-button>
        </el-form-item>
      </el-form>

      <el-divider />

      <h3>导出记录</h3>
      <el-table :data="exportRecords" v-loading="loading" border stripe>
        <el-table-column prop="dataType" label="数据类型" width="120">
          <template #default="{ row }">
            {{ getDataTypeName(row.dataType) }}
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.startTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="endTime" label="结束时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="recordCount" label="记录数" width="100" />
        <el-table-column prop="fileSize" label="文件大小" width="100">
          <template #default="{ row }">
            {{ formatFileSize(row.fileSize) }}
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="导出时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column prop="operatorName" label="操作人" width="100" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleDownload(row)">
              下载
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :page-sizes="[10, 20, 50]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
        class="pagination"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Download } from '@element-plus/icons-vue'
import { exportData, getExportRecords } from '@/api/system'

// 数据
const loading = ref(false)
const exporting = ref(false)
const exportFormRef = ref(null)
const exportRecords = ref([])

const exportForm = reactive({
  dataType: '',
  timeRange: []
})

const exportRules = {
  dataType: [{ required: true, message: '请选择数据类型', trigger: 'change' }],
  timeRange: [{ required: true, message: '请选择时间范围', trigger: 'change' }]
}

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 方法
const handleExport = async () => {
  await exportFormRef.value.validate()
  exporting.value = true
  try {
    const params = {
      dataType: exportForm.dataType,
      startTime: exportForm.timeRange[0],
      endTime: exportForm.timeRange[1]
    }
    
    const response = await exportData(params)
    
    // 创建下载链接
    const blob = new Blob([response], {
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
    })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `${exportForm.dataType}_${new Date().getTime()}.xlsx`
    link.click()
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('导出成功')
    loadExportRecords()
  } catch (error) {
    ElMessage.error('导出失败')
  } finally {
    exporting.value = false
  }
}

const loadExportRecords = async () => {
  loading.value = true
  try {
    const res = await getExportRecords({
      page: pagination.page,
      size: pagination.size
    })
    exportRecords.value = res.data.data
    pagination.total = res.data.total
  } catch (error) {
    ElMessage.error('加载记录失败')
  } finally {
    loading.value = false
  }
}

const handleDownload = (row) => {
  window.location.href = `/api/system/export/download/${row.id}`
}

const handleSizeChange = () => {
  pagination.page = 1
  loadExportRecords()
}

const handlePageChange = () => {
  loadExportRecords()
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  return new Date(dateTime).toLocaleString('zh-CN')
}

const formatFileSize = (bytes) => {
  if (!bytes) return '-'
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(2) + ' KB'
  return (bytes / (1024 * 1024)).toFixed(2) + ' MB'
}

const getDataTypeName = (type) => {
  const map = {
    'reservation': '预约记录',
    'usage': '使用记录',
    'violation': '违规记录',
    'repair': '设备报修',
    'consumable': '耗材使用',
    'user': '用户数据'
  }
  return map[type] || type
}

// 生命周期
onMounted(() => {
  loadExportRecords()
})
</script>

<style scoped>
.data-export {
  padding: 20px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>