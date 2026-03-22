<template>
  <div class="approval-list">
    <!-- 批量操作 -->
    <div v-if="status === 'PENDING'" style="margin-bottom: 15px">
      <el-button type="primary" :disabled="selectedIds.length === 0" @click="handleBatchApprove">
        批量通过 ({{ selectedIds.length }})
      </el-button>
    </div>

    <!-- 搜索区域 -->
    <el-form :model="searchForm" inline style="margin-bottom: 20px">
      <el-form-item label="资源类型">
        <el-select v-model="searchForm.resourceType" placeholder="请选择" clearable>
          <el-option label="场地" value="LAB_ROOM" />
          <el-option label="设备" value="EQUIPMENT" />
          <el-option label="耗材" value="CONSUMABLE" />
        </el-select>
      </el-form-item>
      <el-form-item label="申请人">
        <el-input v-model="searchForm.userName" placeholder="请输入申请人姓名" clearable />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 列表 -->
    <el-table 
      :data="reservationList" 
      v-loading="loading" 
      border
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="55" v-if="status === 'PENDING'" />
      <el-table-column prop="resourceType" label="类型" width="80">
        <template #default="{ row }">
          <el-tag v-if="row.resourceType === 'LAB_ROOM'" type="success" size="small">场地</el-tag>
          <el-tag v-else-if="row.resourceType === 'EQUIPMENT'" type="warning" size="small">设备</el-tag>
          <el-tag v-else-if="row.resourceType === 'CONSUMABLE'" type="info" size="small">耗材</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="resourceName" label="资源名称" />
      <el-table-column prop="userName" label="申请人" width="100" />
      <el-table-column prop="reserveDate" label="预约日期" width="120" />
      <el-table-column label="预约时间" width="120">
        <template #default="{ row }">
          {{ row.startTime }} - {{ row.endTime }}
        </template>
      </el-table-column>
      <el-table-column prop="quantity" label="数量" width="80" />
      <el-table-column prop="purpose" label="用途" show-overflow-tooltip />
      <el-table-column prop="createTime" label="申请时间" width="160" />
      <el-table-column label="操作" width="180" v-if="status === 'PENDING'">
        <template #default="{ row }">
          <el-button type="success" size="small" @click="$emit('approve', row)">通过</el-button>
          <el-button type="danger" size="small" @click="$emit('reject', row)">驳回</el-button>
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
  </div>
</template>

<script>
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { getReservationList } from '@/api/reservation'

export default {
  name: 'ApprovalList',
  props: {
    status: {
      type: String,
      default: 'PENDING'
    }
  },
  emits: ['approve', 'reject', 'batch-approve'],
  setup(props) {
    const loading = ref(false)
    const reservationList = ref([])
    const selectedIds = ref([])

    const searchForm = reactive({
      resourceType: '',
      userName: ''
    })

    const pagination = reactive({
      page: 1,
      size: 10,
      total: 0
    })

    const loadData = async () => {
      loading.value = true
      try {
        const res = await getReservationList({
          page: pagination.page,
          size: pagination.size,
          status: props.status,
          ...searchForm
        })
        reservationList.value = res.data.content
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
      searchForm.resourceType = ''
      searchForm.userName = ''
      handleSearch()
    }

    const handleSelectionChange = (selection) => {
      selectedIds.value = selection.map(item => item.id)
    }

    const handleBatchApprove = () => {
      if (selectedIds.value.length === 0) {
        ElMessage.warning('请选择要审核的预约')
        return
      }
      emit('batch-approve', selectedIds.value)
    }

    watch(() => props.status, () => {
      pagination.page = 1
      loadData()
    })

    onMounted(() => {
      loadData()
    })

    return {
      loading,
      reservationList,
      selectedIds,
      searchForm,
      pagination,
      loadData,
      handleSearch,
      handleReset,
      handleSelectionChange,
      handleBatchApprove
    }
  }
}
</script>

<style scoped>
.approval-list {
  margin-top: 15px;
}
</style>