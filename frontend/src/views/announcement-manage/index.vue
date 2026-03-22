<template>
  <div class="announcement-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>公告发布</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            发布公告
          </el-button>
        </div>
      </template>

      <!-- 搜索栏 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="公告标题">
          <el-input v-model="searchForm.title" placeholder="请输入公告标题" clearable />
        </el-form-item>
        <el-form-item label="公告状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="草稿" value="draft" />
            <el-option label="已发布" value="published" />
            <el-option label="已撤回" value="revoked" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 公告列表 -->
      <el-table :data="announcementList" v-loading="loading" border stripe>
        <el-table-column prop="title" label="公告标题" min-width="200" />
        <el-table-column prop="type" label="公告类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.type)">
              {{ getTypeName(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="priority" label="优先级" width="100">
          <template #default="{ row }">
            <el-rate v-model="row.priority" disabled />
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status)">
              {{ getStatusName(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="publishTime" label="发布时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.publishTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="expireTime" label="过期时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.expireTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="浏览次数" width="100" />
        <el-table-column prop="createTime" label="创建时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button
              v-if="row.status === 'draft'"
              type="success"
              size="small"
              @click="handlePublish(row)"
            >
              发布
            </el-button>
            <el-button
              v-if="row.status === 'published'"
              type="warning"
              size="small"
              @click="handleRevoke(row)"
            >
              撤回
            </el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :page-sizes="[10, 20, 50]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
        class="pagination"
      />
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="800px">
      <el-form :model="announcementForm" :rules="announcementRules" ref="announcementFormRef" label-width="100px">
        <el-form-item label="公告标题" prop="title">
          <el-input v-model="announcementForm.title" placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item label="公告类型" prop="type">
          <el-select v-model="announcementForm.type" placeholder="请选择公告类型" style="width: 100%">
            <el-option label="系统公告" value="system" />
            <el-option label="实验室通知" value="lab" />
            <el-option label="设备通知" value="equipment" />
            <el-option label="安全通知" value="safety" />
          </el-select>
        </el-form-item>
        <el-form-item label="优先级" prop="priority">
          <el-rate v-model="announcementForm.priority" show-text />
        </el-form-item>
        <el-form-item label="公告内容" prop="content">
          <el-input
            v-model="announcementForm.content"
            type="textarea"
            :rows="10"
            placeholder="请输入公告内容"
          />
        </el-form-item>
        <el-form-item label="附件">
          <el-upload
            class="upload-demo"
            action="/api/upload"
            :file-list="announcementForm.attachments"
            :on-success="handleUploadSuccess"
            multiple
          >
            <el-button size="small" type="primary">点击上传</el-button>
            <template #tip>
              <div class="el-upload__tip">支持上传多个附件</div>
            </template>
          </el-upload>
        </el-form-item>
        <el-form-item label="过期时间">
          <el-date-picker
            v-model="announcementForm.expireTime"
            type="datetime"
            placeholder="选择过期时间"
          />
        </el-form-item>
        <el-form-item label="置顶">
          <el-switch v-model="announcementForm.isTop" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button @click="handleSaveDraft">保存草稿</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
          {{ isEdit ? '更新' : '发布' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  getAnnouncementList,
  createAnnouncement,
  updateAnnouncement,
  deleteAnnouncement,
  publishAnnouncement,
  revokeAnnouncement
} from '@/api/announcement'

// 数据
const loading = ref(false)
const announcementList = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)

// 搜索表单
const searchForm = reactive({
  title: '',
  status: ''
})

// 分页
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 公告表单
const announcementFormRef = ref(null)
const announcementForm = reactive({
  id: null,
  title: '',
  type: '',
  priority: 3,
  content: '',
  attachments: [],
  expireTime: null,
  isTop: false
})

const announcementRules = {
  title: [{ required: true, message: '请输入公告标题', trigger: 'blur' }],
  type: [{ required: true, message: '请选择公告类型', trigger: 'change' }],
  content: [{ required: true, message: '请输入公告内容', trigger: 'blur' }]
}

const dialogTitle = ref('发布公告')

// 方法
const loadAnnouncements = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page - 1, // 后端分页从0开始
      size: pagination.size,
      keyword: searchForm.title,
      status: searchForm.status
    }
    const res = await getAnnouncementList(params)
    announcementList.value = res.data.content
    pagination.total = res.data.totalElements
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  loadAnnouncements()
}

const resetSearch = () => {
  searchForm.title = ''
  searchForm.status = ''
  handleSearch()
}

const handleSizeChange = () => {
  pagination.page = 1
  loadAnnouncements()
}

const handlePageChange = () => {
  loadAnnouncements()
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '发布公告'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑公告'
  Object.assign(announcementForm, row)
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await announcementFormRef.value.validate()
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateAnnouncement(announcementForm.id, announcementForm)
      ElMessage.success('更新成功')
    } else {
      await createAnnouncement(announcementForm)
      ElMessage.success('发布成功')
    }
    dialogVisible.value = false
    loadAnnouncements()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  } finally {
    submitLoading.value = false
  }
}

const handleSaveDraft = async () => {
  try {
    const data = { ...announcementForm, status: 'draft' }
    await createAnnouncement(data)
    ElMessage.success('保存草稿成功')
    dialogVisible.value = false
    loadAnnouncements()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const handlePublish = async (row) => {
  try {
    await publishAnnouncement(row.id)
    ElMessage.success('发布成功')
    loadAnnouncements()
  } catch (error) {
    ElMessage.error('发布失败')
  }
}

const handleRevoke = async (row) => {
  ElMessageBox.confirm('确定要撤回该公告吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      await revokeAnnouncement(row.id)
      ElMessage.success('撤回成功')
      loadAnnouncements()
    } catch (error) {
      ElMessage.error('撤回失败')
    }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该公告吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      await deleteAnnouncement(row.id)
      ElMessage.success('删除成功')
      loadAnnouncements()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

const handleUploadSuccess = (response, file, fileList) => {
  if (response.code === 200) {
    announcementForm.attachments = fileList
  }
}

const resetForm = () => {
  announcementForm.id = null
  announcementForm.title = ''
  announcementForm.type = ''
  announcementForm.priority = 3
  announcementForm.content = ''
  announcementForm.attachments = []
  announcementForm.expireTime = null
  announcementForm.isTop = false
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  return new Date(dateTime).toLocaleString('zh-CN')
}

const getTypeTag = (type) => {
  const map = {
    'system': 'danger',
    'lab': '',
    'equipment': 'success',
    'safety': 'warning'
  }
  return map[type] || ''
}

const getTypeName = (type) => {
  const map = {
    'system': '系统公告',
    'lab': '实验室通知',
    'equipment': '设备通知',
    'safety': '安全通知'
  }
  return map[type] || type
}

const getStatusTag = (status) => {
  const map = {
    'draft': 'info',
    'published': 'success',
    'revoked': 'warning'
  }
  return map[status] || ''
}

const getStatusName = (status) => {
  const map = {
    'draft': '草稿',
    'published': '已发布',
    'revoked': '已撤回'
  }
  return map[status] || status
}

// 生命周期
onMounted(() => {
  loadAnnouncements()
})
</script>

<style scoped>
.announcement-manage {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>