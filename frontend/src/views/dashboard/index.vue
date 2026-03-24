<template>
  <div class="dashboard-container">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: #409eff;">
              <el-icon><OfficeBuilding /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.labRoomCount }}</div>
              <div class="stat-label">场地总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: #67c23a;">
              <el-icon><Monitor /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.equipmentCount }}</div>
              <div class="stat-label">设备总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: #e6a23c;">
              <el-icon><Calendar /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.pendingCount }}</div>
              <div class="stat-label">待审批</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: #f56c6c;">
              <el-icon><Warning /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.warningCount }}</div>
              <div class="stat-label">库存预警</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 快捷操作 -->
    <el-card class="quick-actions" shadow="never">
      <template #header>
        <span>快捷操作</span>
      </template>
      <el-row :gutter="20">
        <el-col :span="6">
          <el-button type="primary" size="large" @click="goToReservation">
            <el-icon><Calendar /></el-icon>
            预约资源
          </el-button>
        </el-col>
        <el-col :span="6">
          <el-button type="success" size="large" @click="goToMyReservations">
            <el-icon><Document /></el-icon>
            我的预约
          </el-button>
        </el-col>
        <el-col :span="6" v-if="canApprove">
          <el-button type="warning" size="large" @click="goToApproval">
            <el-icon><Stamp /></el-icon>
            审批管理
          </el-button>
        </el-col>
        <el-col :span="6">
          <el-button type="info" size="large" @click="goToUsageRecords">
            <el-icon><Tickets /></el-icon>
            使用记录
          </el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- 最近预约 -->
    <el-card class="recent-reservations" shadow="never">
      <template #header>
        <div class="card-header">
          <span>最近预约</span>
          <el-button type="primary" link @click="goToMyReservations">
            查看全部
          </el-button>
        </div>
      </template>
      <el-table :data="recentReservations" stripe>
        <el-table-column prop="resourceName" label="资源名称" />
        <el-table-column prop="resourceType" label="资源类型">
          <template #default="{ row }">
            <el-tag :type="getResourceTypeTag(row.resourceType)">
              {{ getResourceTypeName(row.resourceType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="180" />
        <el-table-column prop="endTime" label="结束时间" width="180" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status)">
              {{ getStatusName(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getMyReservations } from '@/api/reservation'
import { getLabRoomList } from '@/api/labRoom'
import { getEquipmentList } from '@/api/equipment'
import { getWarningList } from '@/api/consumable'
import { getPendingApprovals } from '@/api/approval'

const userStore = useUserStore()
const $router = useRouter()

const statistics = ref({
  labRoomCount: 0,
  equipmentCount: 0,
  pendingCount: 0,
  warningCount: 0
})

const recentReservations = ref([])

const canApprove = computed(() => {
  return userStore.isAdmin || userStore.isTeacher
})

// 根据角色获取路由前缀
const getRoutePrefix = () => {
  if (userStore.isAdmin) return '/admin'
  if (userStore.isTeacher) return '/teacher'
  return '/student'
}

// 快捷操作跳转方法
const goToReservation = () => {
  const prefix = getRoutePrefix()
  // 默认跳转到场地预约
  $router.push(`${prefix}/lab-room-reservation`)
}

const goToMyReservations = () => {
  const prefix = getRoutePrefix()
  $router.push(`${prefix}/my-reservation`)
}

const goToApproval = () => {
  const prefix = getRoutePrefix()
  $router.push(`${prefix}/approval`)
}

const goToUsageRecords = () => {
  const prefix = getRoutePrefix()
  $router.push(`${prefix}/usage-record`)
}

const getResourceTypeTag = (type) => {
  const map = { '1': 'info', '2': 'success', '3': 'warning' }
  return map[type] || 'info'
}

const getResourceTypeName = (type) => {
  const map = { '1': '场地', '2': '设备', '3': '耗材' }
  return map[type] || '未知'
}

const getStatusTag = (status) => {
  const map = { '0': 'warning', '1': 'success', '2': 'danger', '3': 'info', '4': 'primary' }
  return map[status] || 'info'
}

const getStatusName = (status) => {
  const map = { '0': '待审批', '1': '已通过', '2': '已驳回', '3': '已取消', '4': '已完成' }
  return map[status] || '未知'
}

const loadStatistics = async () => {
  try {
    const [labRoomRes, equipmentRes, pendingRes, warningRes] = await Promise.all([
      getLabRoomList({ pageNum: 1, pageSize: 1 }),
      getEquipmentList({ pageNum: 1, pageSize: 1 }),
      canApprove.value ? getPendingApprovals({ pageNum: 1, pageSize: 1 }) : Promise.resolve({ data: { total: 0 } }),
      getWarningList().catch(() => ({ data: [] }))
    ])

    statistics.value = {
      labRoomCount: labRoomRes.data?.total || 0,
      equipmentCount: equipmentRes.data?.total || 0,
      pendingCount: pendingRes.data?.total || 0,
      warningCount: warningRes.data?.length || 0
    }
  } catch (error) {
    console.error('加载统计数据失败', error)
  }
}

const loadRecentReservations = async () => {
  try {
    const res = await getMyReservations({ pageNum: 1, pageSize: 5 })
    recentReservations.value = res.data?.list || []
  } catch (error) {
    console.error('加载最近预约失败', error)
  }
}

onMounted(async () => {
  // 确保用户信息已加载
  const userStore = useUserStore()
  if (!userStore.userInfo) {
    try {
      await userStore.getUserInfoAction()
    } catch (error) {
      console.error('获取用户信息失败:', error)
      return
    }
  }
  
  // 加载数据
  loadStatistics()
  loadRecentReservations()
})
</script>

<style lang="scss" scoped>
.dashboard-container {
  .stat-cards {
    margin-bottom: 20px;

    .stat-card {
      .stat-content {
        display: flex;
        align-items: center;

        .stat-icon {
          width: 60px;
          height: 60px;
          border-radius: 8px;
          display: flex;
          justify-content: center;
          align-items: center;
          color: #fff;
          font-size: 28px;
          margin-right: 16px;
        }

        .stat-info {
          .stat-value {
            font-size: 28px;
            font-weight: bold;
            color: #303133;
          }

          .stat-label {
            font-size: 14px;
            color: #909399;
            margin-top: 4px;
          }
        }
      }
    }
  }

  .quick-actions {
    margin-bottom: 20px;

    .el-button {
      width: 100%;
      height: 60px;
      font-size: 16px;

      .el-icon {
        margin-right: 8px;
      }
    }
  }

  .recent-reservations {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }
}
</style>