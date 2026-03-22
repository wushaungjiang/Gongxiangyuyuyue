<template>
  <div class="operation-log">
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>操作日志</span>
          <el-button type="primary" size="small" @click="exportLog">导出日志</el-button>
        </div>
      </template>

      <!-- 搜索区域 -->
      <el-form :model="searchForm" inline style="margin-bottom: 20px">
        <el-form-item label="操作用户">
          <el-input v-model="searchForm.userName" placeholder="请输入用户名" clearable />
        </el-form-item>
        <el-form-item label="操作类型">
          <el-select v-model="searchForm.operationType" placeholder="请选择" clearable>
            <el-option label="登录" value="LOGIN" />
            <el-option label="预约" value="RESERVATION" />
            <el-option label="审核" value="APPROVAL" />
            <el-option label="取消" value="CANCEL" />
            <el-option label="修改" value="UPDATE" />
            <el-option label="删除" value="DELETE" />
            <el-option label="导出" value="EXPORT" />
          </el-select>
        </el-form-item>
        <el-form-item label="操作时间">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 日志列表 -->
      <el-table :data="logList" v-loading="loading" border>
        <el-table-column prop="userName" label="操作用户" width="120" />
        <el-table-column prop="userType" label="用户类型" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.userType === 'STUDENT'" type="success" size="small">学生</el-tag>
            <el-tag v-else-if="row.userType === 'TEACHER'" type="warning" size="small">教师</el-tag>
            <el-tag v-else type="danger" size="small">管理员</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operationType" label="操作类型" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.operationType === 'LOGIN'" size="small">登录</el-tag>
            <el-tag v-else-if="row.operationType === 'RESERVATION'" type="success" size="small">预约</el-tag>
            <el-tag v-else-if="row.operationType === 'APPROVAL'" type="warning" size="small">审核</el-tag>
            <el-tag v-else-if="row.operationType === 'CANCEL'" type="danger" size="small">取消</el-tag>
            <el-tag v-else-if="row.operationType === 'UPDATE'" type="info" size="small">修改</el-tag>
            <el-tag v-else-if="row.operationType === 'DELETE'" type="danger" size="small">删除</el-tag>
            <el-tag v-else-if="row.operationType === 'EXPORT'" size="small">导出</el-tag>
            <el-tag v-else size="small">其他</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operationDesc" label="操作描述" show-overflow-tooltip />
        <el-table-column prop="ip" label="IP地址" width="140" />
        <el-table-column prop="location" label="操作地点" width="120" />
        <el-table-column prop="browser" label="浏览器" width="120" show-overflow-tooltip />
        <el-table-column prop="os" label="操作系统" width="100" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.status === 'SUCCESS'" type="success" size="small">成功</el-tag>
            <el-tag v-else type="danger" size="small">失败</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="操作时间" width="160" />
        <el-table-column label="操作" width="80">
          <template #default="{ row }">
            <el-button type="primary" size="small" link @click="handleViewDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
        style="margin-top: 20px"
      />
    </el-card>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailDialogVisible" title="操作详情" width="600px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="操作用户">{{ currentLog?.userName }}</el-descriptions-item>
        <el-descriptions-item label="用户类型">{{ currentLog?.userTypeName }}</el-descriptions-item>
        <el-descriptions-item label="操作类型">{{ currentLog?.operationTypeName }}</el-descriptions-item>
        <el-descriptions-item label="操作描述">{{ currentLog?.operationDesc }}</el-descriptions-item>
        <el-descriptions-item label="请求方法">{{ currentLog?.requestMethod }}</el-descriptions-item>
        <el-descriptions-item label="请求URL">{{ currentLog?.requestUrl }}</el-descriptions-item>
        <el-descriptions-item label="请求参数">
          <pre style="max-height: 200px; overflow: auto">{{ currentLog?.requestParams }}</pre>
        </el-descriptions-item>
        <el-descriptions-item label="响应结果">
          <pre style="max-height: 200px; overflow: auto">{{ currentLog?.responseResult }}</pre>
        </el-descriptions-item>
        <el-descriptions-item label="IP地址">{{ currentLog?.ip }}</el-descriptions-item>
        <el-descriptions-item label="操作地点">{{ currentLog?.location }}</el-descriptions-item>
        <el-descriptions-item label="浏览器">{{ currentLog?.browser }}</el-descriptions-item>
        <el-descriptions-item label="操作系统">{{ currentLog?.os }}</el-descriptions-item>
        <el-descriptions-item label="执行时长">{{ currentLog?.executionTime }}ms</el-descriptions-item>
        <el-descriptions-item label="操作时间">{{ currentLog?.createTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getOperationLogList, exportOperationLog } from '@/api/operation-log'

export default {
  name: 'OperationLog',
  setup() {
    const loading = ref(false)
    const logList = ref([])
    const detailDialogVisible = ref(false)
    const currentLog = ref(null)

    const searchForm = reactive({
      userName: '',
      operationType: '',
      dateRange: []
    })

    const pagination = reactive({
      page: 1,
      size: 10,
      total: 0
    })

    const loadData = async () => {
      loading.value = true
      try {
        const res = await getOperationLogList({
          page: pagination.page,
          size: pagination.size,
          ...searchForm
        })
        logList.value = res.data.content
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
      searchForm.userName = ''
      searchForm.operationType = ''
      searchForm.dateRange = []
      handleSearch()
    }

    const handleViewDetail = (row) => {
      currentLog.value = row
      detailDialogVisible.value = true
    }

    const exportLog = async () => {
      try {
        await exportOperationLog(searchForm)
        ElMessage.success('导出成功')
      } catch (error) {
        ElMessage.error('导出失败')
      }
    }

    onMounted(() => {
      loadData()
    })

    return {
      loading,
      logList,
      detailDialogVisible,
      currentLog,
      searchForm,
      pagination,
      loadData,
      handleSearch,
      handleReset,
      handleViewDetail,
      exportLog
    }
  }
}
</script>

<style scoped>
.operation-log {
  padding: 20px;
}

pre {
  background-color: #f5f7fa;
  padding: 10px;
  border-radius: 4px;
  font-size: 12px;
  white-space: pre-wrap;
  word-wrap: break-word;
}
</style>