<template>
  <div class="reservation-list">
    <el-table :data="reservationList" v-loading="loading" border>
      <el-table-column prop="resourceType" label="类型" width="80">
        <template #default="{ row }">
          <el-tag v-if="row.resourceType === 'LAB_ROOM'" type="success" size="small">场地</el-tag>
          <el-tag v-else-if="row.resourceType === 'EQUIPMENT'" type="warning" size="small">设备</el-tag>
          <el-tag v-else-if="row.resourceType === 'CONSUMABLE'" type="info" size="small">耗材</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="resourceName" label="资源名称" />
      <el-table-column prop="reserveDate" label="预约日期" width="120" />
      <el-table-column label="预约时间" width="120">
        <template #default="{ row }">
          {{ row.startTime }} - {{ row.endTime }}
        </template>
      </el-table-column>
      <el-table-column prop="quantity" label="数量" width="80" v-if="status === 'CONSUMABLE'" />
      <el-table-column prop="purpose" label="使用目的" show-overflow-tooltip />
      <el-table-column prop="createTime" label="申请时间" width="160" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" size="small" @click="$emit('view', row)">查看</el-button>
          <el-button 
            v-if="status === 'PENDING' || status === 'APPROVED'" 
            type="danger" 
            size="small" 
            @click="$emit('cancel', row)"
          >取消</el-button>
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
import { getMyReservations } from '@/api/reservation'

export default {
  name: 'ReservationList',
  props: {
    status: {
      type: String,
      required: true
    }
  },
  emits: ['view', 'cancel'],
  setup(props) {
    const loading = ref(false)
    const reservationList = ref([])

    const pagination = reactive({
      page: 1,
      size: 10,
      total: 0
    })

    const loadData = async () => {
      loading.value = true
      try {
        const res = await getMyReservations({
          pageNum: pagination.page,
          pageSize: pagination.size,
          status: props.status
        })
        reservationList.value = res.data.list || []
        pagination.total = res.data.total || 0
      } catch (error) {
        ElMessage.error('加载数据失败')
      } finally {
        loading.value = false
      }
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
      pagination,
      loadData
    }
  }
}
</script>

<style scoped>
</style>