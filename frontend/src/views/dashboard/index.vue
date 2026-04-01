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

    <!-- 预约申请入口 -->
    <el-card class="reservation-entrance" shadow="never">
      <template #header>
        <div class="card-header">
          <el-icon><Calendar /></el-icon>
          <span>预约申请</span>
        </div>
      </template>
      <el-row :gutter="20">
        <el-col :span="8">
          <div class="reservation-card" @click="goToReservation('lab_room')">
            <div class="reservation-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
              <el-icon><OfficeBuilding /></el-icon>
            </div>
            <h3>场地预约</h3>
            <p>实验室、机房等场地资源</p>
            <el-button type="primary" plain size="small">立即预约</el-button>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="reservation-card" @click="goToReservation('equipment')">
            <div class="reservation-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);">
              <el-icon><Monitor /></el-icon>
            </div>
            <h3>设备预约</h3>
            <p>实验设备、仪器设备等</p>
            <el-button type="success" plain size="small">立即预约</el-button>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="reservation-card" @click="goToReservation('consumable')">
            <div class="reservation-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);">
              <el-icon><Box /></el-icon>
            </div>
            <h3>耗材预约</h3>
            <p>实验耗材、办公用品等</p>
            <el-button type="warning" plain size="small">立即预约</el-button>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 快捷操作 -->
    <el-card class="quick-actions" shadow="never">
      <template #header>
        <span>快捷操作</span>
      </template>
      <el-row :gutter="20">
        <el-col :span="6">
          <el-dropdown trigger="click" @command="handleReservationCommand">
            <el-button type="primary" size="large">
              <el-icon><Calendar /></el-icon>
              预约资源
              <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="lab_room">
                  <el-icon><OfficeBuilding /></el-icon>场地预约
                </el-dropdown-item>
                <el-dropdown-item command="equipment">
                  <el-icon><Monitor /></el-icon>设备预约
                </el-dropdown-item>
                <el-dropdown-item command="consumable">
                  <el-icon><Box /></el-icon>耗材预约
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </el-col>
        <el-col :span="6">
          <el-button type="success" size="large" @click="goToMyReservations">
            <el-icon><Document /></el-icon>
            我的预约
          </el-button>
        </el-col>
        <el-col :span="6">
          <el-button type="warning" size="large" @click="goToMyFavorites">
            <el-icon><Star /></el-icon>
            我的收藏
          </el-button>
        </el-col>
        <el-col :span="6">
          <el-button type="info" size="large" @click="goToEquipmentRepair">
            <el-icon><Tools /></el-icon>
            设备报修
          </el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- 管理功能（仅管理员/教师可见） -->
    <el-card class="admin-actions" shadow="never" v-if="canApprove">
      <template #header>
        <span>管理功能</span>
      </template>
      <el-row :gutter="20">
        <el-col :span="6" v-if="canApprove">
          <el-button type="warning" size="large" @click="goToApproval">
            <el-icon><Stamp /></el-icon>
            审批管理
          </el-button>
        </el-col>
        <el-col :span="6" v-if="canApprove">
          <el-button type="danger" size="large" @click="goToOvertimeReminder">
            <el-icon><Clock /></el-icon>
            超时提醒
          </el-button>
        </el-col>
        <el-col :span="6" v-if="canApprove">
          <el-button type="info" size="large" @click="goToRepairRecord">
            <el-icon><Document /></el-icon>
            维修记录
          </el-button>
        </el-col>
        <el-col :span="6" v-if="isAdmin">
          <el-button type="primary" size="large" @click="goToCategoryManage">
            <el-icon><Grid /></el-icon>
            分类管理
          </el-button>
        </el-col>
      </el-row>
      <el-row :gutter="20" style="margin-top: 15px">
        <el-col :span="6" v-if="isAdmin">
          <el-button type="success" size="large" @click="goToDatabaseBackup">
            <el-icon><Coin /></el-icon>
            数据库备份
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
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Calendar,
  OfficeBuilding,
  Monitor,
  Box,
  Document,
  Star,
  Tickets,
  Warning,
  ArrowDown,
  Clock,
  Grid,
  Coin,
  Tools,
  DataAnalysis,
  List,
  Stamp
} from '@element-plus/icons-vue'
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

const isAdmin = computed(() => {
  return userStore.isAdmin
})

// 根据角色获取路由前缀
const getRoutePrefix = () => {
  if (userStore.isAdmin) return '/admin'
  if (userStore.isTeacher) return '/teacher'
  return '/student'
}

// 跳转到预约页面
const goToReservation = (type) => {
  const prefix = getRoutePrefix()
  const routeMap = {
    'lab_room': '/lab-room-reservation',
    'equipment': '/equipment-reservation',
    'consumable': '/consumable-reservation'
  }
  $router.push(`${prefix}${routeMap[type]}`)
}

// 预约资源下拉选择（保留兼容性）
const handleReservationCommand = (command) => {
  goToReservation(command)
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
  $router.push('/usage-records')
}

const goToEquipmentRepair = () => {
  const prefix = getRoutePrefix()
  $router.push(`${prefix}/equipment-repair`)
}

const goToMyFavorites = () => {
  const prefix = getRoutePrefix()
  $router.push(`${prefix}/my-favorites`)
}

const goToOvertimeReminder = () => {
  const prefix = getRoutePrefix()
  $router.push(`${prefix}/overtime-reminder`)
}

const goToCategoryManage = () => {
  $router.push('/admin/category-manage')
}

const goToDatabaseBackup = () => {
  $router.push('/admin/database-backup')
}

const goToRepairRecord = () => {
  $router.push('/admin/repair-record')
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
      getWarningList({ pageNum: 1, pageSize: 1 }).catch(() => ({ data: { total: 0 } }))
    ])

    statistics.value = {
      labRoomCount: labRoomRes.data?.total || 0,
      equipmentCount: equipmentRes.data?.total || 0,
      pendingCount: pendingRes.data?.total || 0,
      warningCount: warningRes.data?.total || 0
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

  .reservation-entrance {
    margin-bottom: 20px;

    .card-header {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 16px;
      font-weight: bold;
      color: #303133;

      .el-icon {
        font-size: 20px;
        color: #409eff;
      }
    }

    .reservation-card {
      background: #f5f7fa;
      border-radius: 8px;
      padding: 30px 20px;
      text-align: center;
      cursor: pointer;
      transition: all 0.3s ease;
      border: 2px solid transparent;
      height: 220px;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: space-between;

      &:hover {
        transform: translateY(-5px);
        box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
        border-color: #409eff;
        background: #fff;
      }

      .reservation-icon {
        width: 70px;
        height: 70px;
        border-radius: 50%;
        display: flex;
        justify-content: center;
        align-items: center;
        color: #fff;
        font-size: 32px;
        margin: 0 auto 15px;
      }

      h3 {
        font-size: 18px;
        font-weight: bold;
        color: #303133;
        margin: 0 0 8px 0;
      }

      p {
        font-size: 13px;
        color: #909399;
        margin: 0 0 15px 0;
        line-height: 1.5;
        flex-grow: 1;
        display: flex;
        align-items: center;
      }

      .el-button {
        width: 120px;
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

  .admin-actions {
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
}
</style>