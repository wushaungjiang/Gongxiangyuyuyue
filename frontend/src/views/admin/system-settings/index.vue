<template>
  <div class="system-settings">
    <el-card>
      <el-tabs v-model="activeTab">
        <!-- 基础设置 -->
        <el-tab-pane label="基础设置" name="basic">
          <el-form :model="basicForm" label-width="150px" style="max-width: 600px">
            <el-form-item label="系统名称">
              <el-input v-model="basicForm.systemName" />
            </el-form-item>
            <el-form-item label="系统Logo">
              <el-upload
                class="logo-uploader"
                action="/api/upload"
                :show-file-list="false"
                :on-success="handleLogoSuccess"
              >
                <img v-if="basicForm.logo" :src="basicForm.logo" class="logo" />
                <el-icon v-else class="logo-uploader-icon"><plus /></el-icon>
              </el-upload>
            </el-form-item>
            <el-form-item label="联系邮箱">
              <el-input v-model="basicForm.contactEmail" />
            </el-form-item>
            <el-form-item label="联系电话">
              <el-input v-model="basicForm.contactPhone" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveBasicSettings">保存设置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 预约设置 -->
        <el-tab-pane label="预约设置" name="reservation">
          <el-form :model="reservationForm" label-width="180px" style="max-width: 700px">
            <el-form-item label="最大提前预约天数">
              <el-input-number v-model="reservationForm.maxAdvanceDays" :min="1" :max="30" />
            </el-form-item>
            <el-form-item label="最大预约时长（小时）">
              <el-input-number v-model="reservationForm.maxReservationHours" :min="1" :max="24" />
            </el-form-item>
            <el-form-item label="取消预约提前时间（小时）">
              <el-input-number v-model="reservationForm.cancelAdvanceHours" :min="1" :max="48" />
            </el-form-item>
            <el-form-item label="超时提醒时间（分钟）">
              <el-input-number v-model="reservationForm.overtimeReminderMinutes" :min="5" :max="60" />
            </el-form-item>
            <el-form-item label="是否需要审核">
              <el-switch v-model="reservationForm.needApproval" />
            </el-form-item>
            <el-form-item label="是否需要安全确认">
              <el-switch v-model="reservationForm.needSafetyConfirm" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveReservationSettings">保存设置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 安全须知设置 -->
        <el-tab-pane label="安全须知" name="safety">
          <div style="margin-bottom: 15px">
            <el-button type="primary" @click="addSafetyKnowledge">添加安全须知</el-button>
          </div>
          <el-table :data="safetyKnowledgeList" border>
            <el-table-column prop="title" label="标题" />
            <el-table-column prop="content" label="内容" show-overflow-tooltip />
            <el-table-column prop="type" label="类型" width="100">
              <template #default="{ row }">
                <el-tag v-if="row.type === 'GENERAL'" size="small">通用</el-tag>
                <el-tag v-else-if="row.type === 'LAB'" type="success" size="small">实验室</el-tag>
                <el-tag v-else-if="row.type === 'EQUIPMENT'" type="warning" size="small">设备</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{ row }">
                <el-switch v-model="row.status" active-value="ACTIVE" inactive-value="INACTIVE" @change="updateSafetyKnowledgeStatus(row)" />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150">
              <template #default="{ row }">
                <el-button type="primary" size="small" @click="editSafetyKnowledge(row)">编辑</el-button>
                <el-button type="danger" size="small" @click="deleteSafetyKnowledge(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- 通知设置 -->
        <el-tab-pane label="通知设置" name="notification">
          <el-form :model="notificationForm" label-width="150px" style="max-width: 600px">
            <el-form-item label="预约成功通知">
              <el-switch v-model="notificationForm.reservationSuccess" />
            </el-form-item>
            <el-form-item label="预约取消通知">
              <el-switch v-model="notificationForm.reservationCancel" />
            </el-form-item>
            <el-form-item label="审核结果通知">
              <el-switch v-model="notificationForm.approvalResult" />
            </el-form-item>
            <el-form-item label="超时提醒通知">
              <el-switch v-model="notificationForm.overtimeReminder" />
            </el-form-item>
            <el-form-item label="库存预警通知">
              <el-switch v-model="notificationForm.stockWarning" />
            </el-form-item>
            <el-form-item label="通知方式">
              <el-checkbox-group v-model="notificationForm.methods">
                <el-checkbox label="SYSTEM">系统消息</el-checkbox>
                <el-checkbox label="EMAIL">邮件</el-checkbox>
                <el-checkbox label="SMS">短信</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveNotificationSettings">保存设置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 数据导出设置 -->
        <el-tab-pane label="数据导出" name="export">
          <el-form :model="exportForm" label-width="150px" style="max-width: 600px">
            <el-form-item label="导出格式">
              <el-checkbox-group v-model="exportForm.formats">
                <el-checkbox label="EXCEL">Excel</el-checkbox>
                <el-checkbox label="PDF">PDF</el-checkbox>
                <el-checkbox label="CSV">CSV</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
            <el-form-item label="导出数据范围">
              <el-checkbox-group v-model="exportForm.dataRange">
                <el-checkbox label="RESERVATION">预约记录</el-checkbox>
                <el-checkbox label="USAGE">使用记录</el-checkbox>
                <el-checkbox label="VIOLATION">违规记录</el-checkbox>
                <el-checkbox label="USER">用户信息</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveExportSettings">保存设置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 安全须知编辑弹窗 -->
    <el-dialog v-model="safetyDialogVisible" :title="isEditSafety ? '编辑安全须知' : '添加安全须知'" width="600px">
      <el-form :model="safetyForm" :rules="safetyRules" ref="safetyFormRef" label-width="100px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="safetyForm.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-select v-model="safetyForm.type" placeholder="请选择" style="width: 100%">
            <el-option label="通用" value="GENERAL" />
            <el-option label="实验室" value="LAB" />
            <el-option label="设备" value="EQUIPMENT" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="safetyForm.content" type="textarea" :rows="5" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="safetyForm.sortOrder" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="safetyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitSafetyKnowledge" :loading="submittingSafety">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { 
  getSystemSettings, 
  saveSystemSettings,
  getSafetyKnowledgeList,
  createSafetyKnowledge,
  updateSafetyKnowledge,
  deleteSafetyKnowledge
} from '@/api/systemSettings'

export default {
  name: 'SystemSettings',
  components: {
    Plus
  },
  setup() {
    const activeTab = ref('basic')
    const safetyDialogVisible = ref(false)
    const isEditSafety = ref(false)
    const submittingSafety = ref(false)
    const safetyFormRef = ref(null)
    const currentSafetyId = ref(null)

    const basicForm = reactive({
      systemName: '实验室资源预约管理系统',
      logo: '',
      contactEmail: '',
      contactPhone: ''
    })

    const reservationForm = reactive({
      maxAdvanceDays: 7,
      maxReservationHours: 4,
      cancelAdvanceHours: 2,
      overtimeReminderMinutes: 15,
      needApproval: true,
      needSafetyConfirm: true
    })

    const notificationForm = reactive({
      reservationSuccess: true,
      reservationCancel: true,
      approvalResult: true,
      overtimeReminder: true,
      stockWarning: true,
      methods: ['SYSTEM']
    })

    const exportForm = reactive({
      formats: ['EXCEL'],
      dataRange: ['RESERVATION', 'USAGE']
    })

    const safetyKnowledgeList = ref([])

    const safetyForm = reactive({
      title: '',
      type: 'GENERAL',
      content: '',
      sortOrder: 0
    })

    const safetyRules = {
      title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
      type: [{ required: true, message: '请选择类型', trigger: 'change' }],
      content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
    }

    const loadSettings = async () => {
      try {
        const res = await getSystemSettings()
        if (res.data) {
          Object.assign(basicForm, res.data.basic || {})
          Object.assign(reservationForm, res.data.reservation || {})
          Object.assign(notificationForm, res.data.notification || {})
          Object.assign(exportForm, res.data.export || {})
        }
      } catch (error) {
        console.error('加载设置失败', error)
      }
    }

    const loadSafetyKnowledgeList = async () => {
      try {
        const res = await getSafetyKnowledgeList()
        safetyKnowledgeList.value = res.data
      } catch (error) {
        console.error('加载安全须知失败', error)
      }
    }

    const handleLogoSuccess = (response) => {
      basicForm.logo = response.data.url
    }

    const saveBasicSettings = async () => {
      try {
        await saveSystemSettings({ basic: basicForm })
        ElMessage.success('保存成功')
      } catch (error) {
        ElMessage.error('保存失败')
      }
    }

    const saveReservationSettings = async () => {
      try {
        await saveSystemSettings({ reservation: reservationForm })
        ElMessage.success('保存成功')
      } catch (error) {
        ElMessage.error('保存失败')
      }
    }

    const saveNotificationSettings = async () => {
      try {
        await saveSystemSettings({ notification: notificationForm })
        ElMessage.success('保存成功')
      } catch (error) {
        ElMessage.error('保存失败')
      }
    }

    const saveExportSettings = async () => {
      try {
        await saveSystemSettings({ export: exportForm })
        ElMessage.success('保存成功')
      } catch (error) {
        ElMessage.error('保存失败')
      }
    }

    const addSafetyKnowledge = () => {
      isEditSafety.value = false
      Object.assign(safetyForm, {
        title: '',
        type: 'GENERAL',
        content: '',
        sortOrder: 0
      })
      safetyDialogVisible.value = true
    }

    const editSafetyKnowledge = (row) => {
      isEditSafety.value = true
      currentSafetyId.value = row.id
      Object.assign(safetyForm, row)
      safetyDialogVisible.value = true
    }

    const submitSafetyKnowledge = async () => {
      await safetyFormRef.value.validate()
      
      submittingSafety.value = true
      try {
        if (isEditSafety.value) {
          await updateSafetyKnowledge(currentSafetyId.value, safetyForm)
          ElMessage.success('更新成功')
        } else {
          await createSafetyKnowledge(safetyForm)
          ElMessage.success('添加成功')
        }
        safetyDialogVisible.value = false
        loadSafetyKnowledgeList()
      } catch (error) {
        ElMessage.error(error.message || '操作失败')
      } finally {
        submittingSafety.value = false
      }
    }

    const updateSafetyKnowledgeStatus = async (row) => {
      try {
        await updateSafetyKnowledge(row.id, { status: row.status })
        ElMessage.success('更新成功')
      } catch (error) {
        row.status = row.status === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE'
        ElMessage.error('更新失败')
      }
    }

    const deleteSafetyKnowledge = async (row) => {
      await ElMessageBox.confirm('确定要删除该安全须知吗？', '提示', {
        type: 'warning'
      })
      
      try {
        await deleteSafetyKnowledge(row.id)
        ElMessage.success('删除成功')
        loadSafetyKnowledgeList()
      } catch (error) {
        ElMessage.error('删除失败')
      }
    }

    onMounted(() => {
      loadSettings()
      loadSafetyKnowledgeList()
    })

    return {
      activeTab,
      safetyDialogVisible,
      isEditSafety,
      submittingSafety,
      safetyFormRef,
      currentSafetyId,
      basicForm,
      reservationForm,
      notificationForm,
      exportForm,
      safetyKnowledgeList,
      safetyForm,
      safetyRules,
      handleLogoSuccess,
      saveBasicSettings,
      saveReservationSettings,
      saveNotificationSettings,
      saveExportSettings,
      addSafetyKnowledge,
      editSafetyKnowledge,
      submitSafetyKnowledge,
      updateSafetyKnowledgeStatus,
      deleteSafetyKnowledge
    }
  }
}
</script>

<style scoped>
.system-settings {
  padding: 20px;
}

.logo-uploader {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  width: 178px;
  height: 178px;
}

.logo-uploader:hover {
  border-color: #409eff;
}

.logo-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  text-align: center;
  line-height: 178px;
}

.logo {
  width: 178px;
  height: 178px;
  display: block;
}
</style>