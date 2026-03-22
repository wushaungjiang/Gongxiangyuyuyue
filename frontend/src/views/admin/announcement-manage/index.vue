<template>
  <div class="announcement-manage">
    <el-card>
      <div style="margin-bottom: 20px">
        <el-button type="primary" @click="handleAdd">发布公告</el-button>
      </div>

      <!-- 搜索区域 -->
      <el-form :model="searchForm" inline style="margin-bottom: 20px">
        <el-form-item label="公告标题">
          <el-input v-model="searchForm.title" placeholder="请输入公告标题" clearable />
        </el-form-item>
        <el-form-item label="公告类型">
          <el-select v-model="searchForm.type" placeholder="请选择" clearable>
            <el-option label="通知公告" value="NOTICE" />
            <el-option label="系统公告" value="SYSTEM" />
            <el-option label="紧急公告" value="URGENT" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择" clearable>
            <el-option label="已发布" value="PUBLISHED" />
            <el-option label="草稿" value="DRAFT" />
            <el-option label="已下架" value="OFFLINE" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 公告列表 -->
      <el-table :data="announcementList" v-loading="loading" border>
        <el-table-column prop="title" label="公告标题" />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.type === 'NOTICE'" size="small">通知公告</el-tag>
            <el-tag v-else-if="row.type === 'SYSTEM'" type="info" size="small">系统公告</el-tag>
            <el-tag v-else-if="row.type === 'URGENT'" type="danger" size="small">紧急公告</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 'PUBLISHED'" type="success" size="small">已发布</el-tag>
            <el-tag v-else-if="row.status === 'DRAFT'" type="info" size="small">草稿</el-tag>
            <el-tag v-else type="warning" size="small">已下架</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="publisherName" label="发布人" width="100" />
        <el-table-column prop="publishTime" label="发布时间" width="160" />
        <el-table-column prop="viewCount" label="浏览量" width="80" />
        <el-table-column prop="isTop" label="置顶" width="80">
          <template #default="{ row }">
            <el-switch v-model="row.isTop" @change="handleTopChange(row)" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button v-if="row.status === 'PUBLISHED'" type="warning" size="small" @click="handleOffline(row)">下架</el-button>
            <el-button v-else-if="row.status === 'DRAFT'" type="success" size="small" @click="handlePublish(row)">发布</el-button>
            <el-button v-else type="success" size="small" @click="handleRePublish(row)">重新发布</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
        style="margin-top: 20px"
      />
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑公告' : '发布公告'" width="800px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="公告标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入公告标题" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="公告类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择" style="width: 100%">
            <el-option label="通知公告" value="NOTICE" />
            <el-option label="系统公告" value="SYSTEM" />
            <el-option label="紧急公告" value="URGENT" />
          </el-select>
        </el-form-item>
        <el-form-item label="公告内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="10" placeholder="请输入公告内容" />
        </el-form-item>
        <el-form-item label="附件">
          <el-upload
            v-model:file-list="form.attachments"
            action="/api/upload"
            multiple
          >
            <el-button type="primary">上传附件</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item label="目标用户">
          <el-checkbox-group v-model="form.targetUsers">
            <el-checkbox label="STUDENT">学生</el-checkbox>
            <el-checkbox label="TEACHER">教师</el-checkbox>
            <el-checkbox label="ADMIN">管理员</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="置顶">
          <el-switch v-model="form.isTop" />
        </el-form-item>
        <el-form-item label="保存为">
          <el-radio-group v-model="form.status">
            <el-radio value="DRAFT">草稿</el-radio>
            <el-radio value="PUBLISHED">立即发布</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  getAnnouncementList, 
  createAnnouncement, 
  updateAnnouncement, 
  deleteAnnouncement,
  publishAnnouncement,
  offlineAnnouncement,
  setAnnouncementTop
} from '@/api/announcement'

export default {
  name: 'AnnouncementManage',
  setup() {
    const loading = ref(false)
    const submitting = ref(false)
    const announcementList = ref([])
    const dialogVisible = ref(false)
    const isEdit = ref(false)
    const formRef = ref(null)
    const currentId = ref(null)

    const searchForm = reactive({
      title: '',
      type: '',
      status: ''
    })

    const pagination = reactive({
      page: 1,
      size: 10,
      total: 0
    })

    const form = reactive({
      title: '',
      type: 'NOTICE',
      content: '',
      attachments: [],
      targetUsers: ['STUDENT', 'TEACHER'],
      isTop: false,
      status: 'DRAFT'
    })

    const rules = {
      title: [{ required: true, message: '请输入公告标题', trigger: 'blur' }],
      type: [{ required: true, message: '请选择公告类型', trigger: 'change' }],
      content: [{ required: true, message: '请输入公告内容', trigger: 'blur' }]
    }

    const loadData = async () => {
      loading.value = true
      try {
        const res = await getAnnouncementList({
          page: pagination.page,
          size: pagination.size,
          ...searchForm
        })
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
      loadData()
    }

    const handleReset = () => {
      searchForm.title = ''
      searchForm.type = ''
      searchForm.status = ''
      handleSearch()
    }

    const handleAdd = () => {
      isEdit.value = false
      Object.assign(form, {
        title: '',
        type: 'NOTICE',
        content: '',
        attachments: [],
        targetUsers: ['STUDENT', 'TEACHER'],
        isTop: false,
        status: 'DRAFT'
      })
      dialogVisible.value = true
    }

    const handleEdit = (row) => {
      isEdit.value = true
      currentId.value = row.id
      Object.assign(form, row)
      dialogVisible.value = true
    }

    const submitForm = async () => {
      await formRef.value.validate()
      
      submitting.value = true
      try {
        if (isEdit.value) {
          await updateAnnouncement(currentId.value, form)
          ElMessage.success('更新成功')
        } else {
          await createAnnouncement(form)
          ElMessage.success('创建成功')
        }
        dialogVisible.value = false
        loadData()
      } catch (error) {
        ElMessage.error(error.message || '操作失败')
      } finally {
        submitting.value = false
      }
    }

    const handleDelete = async (row) => {
      await ElMessageBox.confirm('确定要删除该公告吗？', '提示', {
        type: 'warning'
      })
      
      try {
        await deleteAnnouncement(row.id)
        ElMessage.success('删除成功')
        loadData()
      } catch (error) {
        ElMessage.error('删除失败')
      }
    }

    const handlePublish = async (row) => {
      try {
        await publishAnnouncement(row.id)
        ElMessage.success('发布成功')
        loadData()
      } catch (error) {
        ElMessage.error('发布失败')
      }
    }

    const handleOffline = async (row) => {
      try {
        await offlineAnnouncement(row.id)
        ElMessage.success('已下架')
        loadData()
      } catch (error) {
        ElMessage.error('下架失败')
      }
    }

    const handleRePublish = async (row) => {
      try {
        await publishAnnouncement(row.id)
        ElMessage.success('重新发布成功')
        loadData()
      } catch (error) {
        ElMessage.error('发布失败')
      }
    }

    const handleTopChange = async (row) => {
      try {
        await setAnnouncementTop(row.id, row.isTop)
        ElMessage.success(row.isTop ? '已置顶' : '已取消置顶')
      } catch (error) {
        row.isTop = !row.isTop
        ElMessage.error('操作失败')
      }
    }

    onMounted(() => {
      loadData()
    })

    return {
      loading,
      submitting,
      announcementList,
      dialogVisible,
      isEdit,
      formRef,
      currentId,
      searchForm,
      pagination,
      form,
      rules,
      loadData,
      handleSearch,
      handleReset,
      handleAdd,
      handleEdit,
      submitForm,
      handleDelete,
      handlePublish,
      handleOffline,
      handleRePublish,
      handleTopChange
    }
  }
}
</script>

<style scoped>
.announcement-manage {
  padding: 20px;
}
</style>