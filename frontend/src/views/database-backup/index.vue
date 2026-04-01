<template>
  <div class="database-backup">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>数据库备份管理</span>
          <el-button type="primary" @click="handleBackup">
            <el-icon><Download /></el-icon>
            立即备份
          </el-button>
        </div>
      </template>

      <!-- 备份列表 -->
      <el-table :data="backupList" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="fileName" label="备份文件名" />
        <el-table-column prop="fileSize" label="文件大小" width="120">
          <template #default="{ row }">
            {{ formatFileSize(row.fileSize) }}
          </template>
        </el-table-column>
        <el-table-column prop="backupType" label="备份类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.backupType === 'manual' ? 'primary' : 'success'">
              {{ row.backupType === 'manual' ? '手动备份' : '自动备份' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="备份时间" width="180" />
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleDownload(row)" :disabled="row.status !== 'success'">
              下载
            </el-button>
            <el-button link type="primary" @click="handleRestore(row)" :disabled="row.status !== 'success'">
              恢复
            </el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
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
        @size-change="getList"
        @current-change="getList"
      />
    </el-card>

    <!-- 备份对话框 -->
    <el-dialog v-model="backupDialogVisible" title="创建备份" width="500px">
      <el-form :model="backupForm" :rules="backupRules" ref="backupFormRef" label-width="100px">
        <el-form-item label="备份类型" prop="backupType">
          <el-radio-group v-model="backupForm.backupType">
            <el-radio label="manual">手动备份</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="backupForm.remark" type="textarea" :rows="3" placeholder="请输入备份备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="backupDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleBackupSubmit" :loading="backupLoading">确定</el-button>
      </template>
    </el-dialog>

    <!-- 恢复确认对话框 -->
    <el-dialog v-model="restoreDialogVisible" title="恢复数据库" width="500px">
      <el-alert
        title="警告"
        type="warning"
        description="恢复数据库将覆盖当前数据，此操作不可逆，请谨慎操作！"
        :closable="false"
        show-icon
        style="margin-bottom: 20px"
      />
      <el-form :model="restoreForm" ref="restoreFormRef" label-width="100px">
        <el-form-item label="备份文件">
          <el-input v-model="restoreForm.fileName" disabled />
        </el-form-item>
        <el-form-item label="确认密码" prop="password">
          <el-input v-model="restoreForm.password" type="password" placeholder="请输入管理员密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="restoreDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="handleRestoreSubmit" :loading="restoreLoading">确认恢复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Download } from '@element-plus/icons-vue'
import { 
  getBackupList, 
  createBackup, 
  downloadBackup, 
  restoreBackup, 
  deleteBackup 
} from '@/api/system'

const loading = ref(false)
const backupList = ref([])
const total = ref(0)
const backupDialogVisible = ref(false)
const restoreDialogVisible = ref(false)
const backupLoading = ref(false)
const restoreLoading = ref(false)
const backupFormRef = ref(null)
const restoreFormRef = ref(null)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const backupForm = reactive({
  backupType: 'manual',
  remark: ''
})

const backupRules = {
  backupType: [{ required: true, message: '请选择备份类型', trigger: 'change' }]
}

const restoreForm = reactive({
  id: null,
  fileName: '',
  password: ''
})

// 获取备份列表
const getList = async () => {
  loading.value = true
  try {
    const res = await getBackupList(queryParams)
    backupList.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    ElMessage.error('获取备份列表失败')
  } finally {
    loading.value = false
  }
}

// 立即备份
const handleBackup = () => {
  backupForm.backupType = 'manual'
  backupForm.remark = ''
  backupDialogVisible.value = true
}

// 提交备份
const handleBackupSubmit = async () => {
  try {
    await backupFormRef.value.validate()
    backupLoading.value = true
    await createBackup(backupForm)
    ElMessage.success('备份创建成功')
    backupDialogVisible.value = false
    getList()
  } catch (error) {
    ElMessage.error('备份创建失败')
  } finally {
    backupLoading.value = false
  }
}

// 下载备份
const handleDownload = async (row) => {
  try {
    const res = await downloadBackup(row.id)
    // 创建下载链接
    const url = window.URL.createObjectURL(new Blob([res]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', row.fileName)
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    ElMessage.success('下载成功')
  } catch (error) {
    ElMessage.error('下载失败')
  }
}

// 恢复数据库
const handleRestore = (row) => {
  restoreForm.id = row.id
  restoreForm.fileName = row.fileName
  restoreForm.password = ''
  restoreDialogVisible.value = true
}

// 提交恢复
const handleRestoreSubmit = async () => {
  try {
    await ElMessageBox.confirm(
      '确定要恢复数据库吗？此操作将覆盖当前数据！',
      '危险操作',
      {
        type: 'warning',
        confirmButtonText: '确定',
        cancelButtonText: '取消'
      }
    )
    
    restoreLoading.value = true
    await restoreBackup(restoreForm.id, restoreForm.password)
    ElMessage.success('数据库恢复成功，系统将重启')
    restoreDialogVisible.value = false
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('数据库恢复失败')
    }
  } finally {
    restoreLoading.value = false
  }
}

// 删除备份
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该备份文件吗？', '提示', {
      type: 'warning'
    })
    await deleteBackup(row.id)
    ElMessage.success('删除成功')
    getList()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

// 格式化文件大小
const formatFileSize = (bytes) => {
  if (!bytes) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return (bytes / Math.pow(k, i)).toFixed(2) + ' ' + sizes[i]
}

// 获取状态标签
const getStatusTag = (status) => {
  const tagMap = {
    success: 'success',
    failed: 'danger',
    processing: 'warning'
  }
  return tagMap[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const textMap = {
    success: '成功',
    failed: '失败',
    processing: '处理中'
  }
  return textMap[status] || '未知'
}

onMounted(() => {
  getList()
})
</script>

<style scoped>
.database-backup {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.el-pagination {
  margin-top: 20px;
  justify-content: flex-end;
}
</style>