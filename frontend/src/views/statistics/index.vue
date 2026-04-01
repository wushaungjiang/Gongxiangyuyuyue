<template>
  <div class="statistics-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>数据统计</span>
          <div>
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD"
              style="width: 260px"
              @change="loadStatistics"
            />
            <el-button type="success" style="margin-left: 10px" @click="handleExport">导出报表</el-button>
          </div>
        </div>
      </template>

      <!-- 概览数据 -->
      <el-row :gutter="20" class="overview">
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
              <el-icon size="30"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ overview.totalUsers }}</div>
              <div class="stat-label">用户总数</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">
              <el-icon size="30"><Calendar /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ overview.totalReservations }}</div>
              <div class="stat-label">预约总数</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)">
              <el-icon size="30"><Location /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ overview.totalVenues }}</div>
              <div class="stat-label">场地总数</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon" style="background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)">
              <el-icon size="30"><Monitor /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ overview.totalEquipment }}</div>
              <div class="stat-label">设备数量</div>
            </div>
          </div>
        </el-col>
      </el-row>

      <!-- 图表区域 -->
      <el-row :gutter="20" style="margin-top: 20px">
        <el-col :span="12">
          <el-card shadow="never">
            <template #header>
              <span>预约趋势</span>
            </template>
            <div ref="reservationChartRef" style="height: 300px"></div>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card shadow="never">
            <template #header>
              <span>资源类型分布</span>
            </template>
            <div ref="resourceTypeChartRef" style="height: 300px"></div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" style="margin-top: 20px">
        <el-col :span="12">
          <el-card shadow="never">
            <template #header>
              <span>热门资源TOP10</span>
            </template>
            <el-table :data="hotResources" stripe>
              <el-table-column type="index" label="排名" width="60" />
              <el-table-column prop="name" label="资源名称" />
              <el-table-column prop="type" label="类型" width="100">
                <template #default="{ row }">
                  <el-tag :type="getResourceTypeTag(row.type)">{{ getResourceTypeName(row.type) }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="count" label="预约次数" width="100" />
            </el-table>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card shadow="never">
            <template #header>
              <span>活跃用户TOP10</span>
            </template>
            <el-table :data="activeUsers" stripe>
              <el-table-column type="index" label="排名" width="60" />
              <el-table-column prop="userName" label="用户名" />
              <el-table-column prop="realName" label="姓名" width="100" />
              <el-table-column prop="role" label="角色" width="100">
                <template #default="{ row }">
                  <el-tag>{{ getRoleName(row.role) }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="count" label="预约次数" width="100" />
            </el-table>
          </el-card>
        </el-col>
      </el-row>

      <!-- 使用率统计 -->
      <el-row :gutter="20" style="margin-top: 20px">
        <el-col :span="24">
          <el-card shadow="never">
            <template #header>
              <span>资源使用率</span>
            </template>
            <el-table :data="usageRateList" stripe>
              <el-table-column prop="name" label="资源名称" min-width="150" />
              <el-table-column prop="type" label="类型" width="100">
                <template #default="{ row }">
                  <el-tag :type="getResourceTypeTag(row.type)">{{ getResourceTypeName(row.type) }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="使用率" width="200">
                <template #default="{ row }">
                  <el-progress :percentage="row.usageRate" :color="getProgressColor(row.usageRate)" />
                </template>
              </el-table-column>
              <el-table-column prop="totalHours" label="总可用时长" width="120" />
              <el-table-column prop="usedHours" label="已使用时长" width="120" />
              <el-table-column prop="reservationCount" label="预约次数" width="100" />
            </el-table>
          </el-card>
        </el-col>
      </el-row>

      <!-- 预约成功率统计 -->
      <el-row :gutter="20" style="margin-top: 20px">
        <el-col :span="12">
          <el-card shadow="never">
            <template #header>
              <span>预约成功率统计</span>
            </template>
            <div ref="successRateChartRef" style="height: 300px"></div>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card shadow="never">
            <template #header>
              <span>预约状态分布</span>
            </template>
            <el-descriptions :column="1" border>
              <el-descriptions-item label="总预约数">{{ successRateStats.totalReservations }}</el-descriptions-item>
              <el-descriptions-item label="成功预约">{{ successRateStats.successfulReservations }}</el-descriptions-item>
              <el-descriptions-item label="失败预约">{{ successRateStats.failedReservations }}</el-descriptions-item>
              <el-descriptions-item label="成功率">
                <el-tag type="success">{{ successRateStats.successRate }}%</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="失败率">
                <el-tag type="danger">{{ successRateStats.failureRate }}%</el-tag>
              </el-descriptions-item>
            </el-descriptions>
          </el-card>
        </el-col>
      </el-row>

      <!-- 设备损耗统计 -->
      <el-row :gutter="20" style="margin-top: 20px">
        <el-col :span="24">
          <el-card shadow="never">
            <template #header>
              <span>设备损耗数据统计</span>
            </template>
            <el-row :gutter="20">
              <el-col :span="8">
                <div class="damage-stat-card">
                  <div class="damage-stat-value" style="color: #f56c6c">{{ equipmentDamageStats.totalDamageCount }}</div>
                  <div class="damage-stat-label">总损耗次数</div>
                </div>
              </el-col>
              <el-col :span="8">
                <div class="damage-stat-card">
                  <div class="damage-stat-value" style="color: #e6a23c">{{ equipmentDamageStats.averageDamageRate }}%</div>
                  <div class="damage-stat-label">平均损耗率</div>
                </div>
              </el-col>
              <el-col :span="8">
                <div class="damage-stat-card">
                  <div class="damage-stat-value" style="color: #409eff">{{ equipmentDamageStats.highRiskEquipmentCount }}</div>
                  <div class="damage-stat-label">高风险设备数</div>
                </div>
              </el-col>
            </el-row>
            <div ref="equipmentDamageChartRef" style="height: 350px; margin-top: 20px"></div>
          </el-card>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { User, Calendar, Location, Monitor, Box, Warning, DataAnalysis, TrendCharts } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { getStatistics, exportStatistics, getReservationSuccessRate, getEquipmentDamageStats, getResourceUsageRate } from '@/api/statistics'

const dateRange = ref([])
const reservationChartRef = ref(null)
const resourceTypeChartRef = ref(null)
const successRateChartRef = ref(null)
const equipmentDamageChartRef = ref(null)
let reservationChart = null
let resourceTypeChart = null
let successRateChart = null
let equipmentDamageChart = null

const overview = reactive({
  totalUsers: 0,
  totalReservations: 0,
  totalVenues: 0,
  totalEquipment: 0,
  pendingReservations: 0,
  approvedReservations: 0,
  rejectedReservations: 0,
  completedReservations: 0,
  cancelledReservations: 0,
  studentUsers: 0,
  teacherUsers: 0,
  availableVenues: 0,
  availableEquipment: 0,
  totalConsumables: 0,
  warningConsumables: 0,
  violationRecords: 0,
  pendingRepairs: 0,
  todayReservations: 0,
  weekReservations: 0,
  monthReservations: 0
})

const hotResources = ref([])
const activeUsers = ref([])
const usageRateList = ref([])
const successRateStats = reactive({
  totalReservations: 0,
  successfulReservations: 0,
  failedReservations: 0,
  successRate: 0,
  failureRate: 0,
  trendData: []
})
const equipmentDamageStats = reactive({
  totalDamageCount: 0,
  averageDamageRate: 0,
  highRiskEquipmentCount: 0,
  damageTrend: [],
  equipmentDamageList: []
})

const getResourceTypeTag = (type) => {
  const map = { 'lab_room': '', 'equipment': 'success', 'consumable': 'warning' }
  return map[type] || 'info'
}

const getResourceTypeName = (type) => {
  const map = { 'lab_room': '场地', 'equipment': '设备', 'consumable': '耗材' }
  return map[type] || '未知'
}

const getRoleName = (role) => {
  const map = { 'admin': '管理员', 'teacher': '教师', 'student': '学生' }
  return map[role] || '未知'
}

const getProgressColor = (percentage) => {
  if (percentage < 50) return '#67c23a'
  if (percentage < 80) return '#e6a23c'
  return '#f56c6c'
}

const loadStatistics = async () => {
  try {
    const params = {
      startDate: dateRange.value?.[0] || '',
      endDate: dateRange.value?.[1] || ''
    }
    const res = await getStatistics(params)
    
    // 更新概览数据 - 直接使用返回的数据
    Object.assign(overview, res.data || {})
    
    // 更新列表数据
    hotResources.value = res.data.resourceUsageRanking || []
    activeUsers.value = res.data.userActivityRanking || []
    usageRateList.value = res.data.departmentUsage || []
    
    // 更新图表
    updateCharts(res.data)
    
    // 加载预约成功率统计
    await loadSuccessRateStats(params)
    
    // 加载设备损耗统计
    await loadEquipmentDamageStats(params)
  } catch (error) {
    console.error(error)
  }
}

const loadSuccessRateStats = async (params) => {
  try {
    const res = await getReservationSuccessRate(params)
    if (res.data) {
      Object.assign(successRateStats, res.data)
      updateSuccessRateChart(res.data)
    }
  } catch (error) {
    console.error('加载预约成功率统计失败:', error)
  }
}

const loadEquipmentDamageStats = async (params) => {
  try {
    const res = await getEquipmentDamageStats(params)
    if (res.data) {
      Object.assign(equipmentDamageStats, res.data)
      updateEquipmentDamageChart(res.data)
    }
  } catch (error) {
    console.error('加载设备损耗统计失败:', error)
  }
}

const updateCharts = (data) => {
  // 预约趋势图
  const trendData = data.reservationTrend || []
  const dates = trendData.map(item => item.date || item.day || '')
  const counts = trendData.map(item => item.count || item.total || 0)
  
  const reservationOption = {
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: dates
    },
    yAxis: { type: 'value' },
    series: [{
      name: '预约数量',
      type: 'line',
      smooth: true,
      data: counts,
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(64, 158, 255, 0.5)' },
          { offset: 1, color: 'rgba(64, 158, 255, 0.1)' }
        ])
      }
    }]
  }
  reservationChart.setOption(reservationOption)
  
  // 资源类型分布图
  const resourceTypeData = [
    { value: data.venueReservations || 0, name: '场地' },
    { value: data.equipmentReservations || 0, name: '设备' },
    { value: data.consumableReservations || 0, name: '耗材' }
  ]
  const resourceTypeOption = {
    tooltip: { trigger: 'item' },
    legend: { orient: 'vertical', left: 'left' },
    series: [{
      name: '资源类型',
      type: 'pie',
      radius: '50%',
      data: resourceTypeData
    }]
  }
  resourceTypeChart.setOption(resourceTypeOption)
}

const updateSuccessRateChart = (data) => {
  const trendData = data.trendData || []
  const dates = trendData.map(item => item.date || item.day || '')
  const successRates = trendData.map(item => item.successRate || 0)
  const failureRates = trendData.map(item => item.failureRate || 0)
  
  const option = {
    tooltip: { trigger: 'axis' },
    legend: { data: ['成功率', '失败率'] },
    xAxis: {
      type: 'category',
      data: dates
    },
    yAxis: {
      type: 'value',
      axisLabel: {
        formatter: '{value}%'
      }
    },
    series: [
      {
        name: '成功率',
        type: 'line',
        smooth: true,
        data: successRates,
        itemStyle: { color: '#67c23a' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(103, 194, 58, 0.5)' },
            { offset: 1, color: 'rgba(103, 194, 58, 0.1)' }
          ])
        }
      },
      {
        name: '失败率',
        type: 'line',
        smooth: true,
        data: failureRates,
        itemStyle: { color: '#f56c6c' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(245, 108, 108, 0.5)' },
            { offset: 1, color: 'rgba(245, 108, 108, 0.1)' }
          ])
        }
      }
    ]
  }
  successRateChart.setOption(option)
}

const updateEquipmentDamageChart = (data) => {
  const damageTrend = data.damageTrend || []
  const dates = damageTrend.map(item => item.date || item.day || '')
  const damageCounts = damageTrend.map(item => item.damageCount || 0)
  
  const equipmentList = data.equipmentDamageList || []
  const equipmentNames = equipmentList.slice(0, 10).map(item => item.equipmentName || '未知设备')
  const damageRates = equipmentList.slice(0, 10).map(item => item.damageRate || 0)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: [
      {
        type: 'category',
        data: equipmentNames,
        axisLabel: {
          interval: 0,
          rotate: 30
        }
      }
    ],
    yAxis: [
      {
        type: 'value',
        name: '损耗率',
        axisLabel: {
          formatter: '{value}%'
        }
      }
    ],
    series: [
      {
        name: '设备损耗率',
        type: 'bar',
        barWidth: '50%',
        data: damageRates,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#83bff6' },
            { offset: 0.5, color: '#188df0' },
            { offset: 1, color: '#188df0' }
          ])
        },
        label: {
          show: true,
          position: 'top',
          formatter: '{c}%'
        }
      }
    ]
  }
  equipmentDamageChart.setOption(option)
}

const handleExport = async () => {
  try {
    const params = {
      startDate: dateRange.value?.[0] || '',
      endDate: dateRange.value?.[1] || ''
    }
    const res = await exportStatistics(params)
    const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `统计报表_${new Date().toISOString().slice(0, 10)}.xlsx`
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (error) {
    console.error(error)
  }
}

const initCharts = () => {
  reservationChart = echarts.init(reservationChartRef.value)
  resourceTypeChart = echarts.init(resourceTypeChartRef.value)
  successRateChart = echarts.init(successRateChartRef.value)
  equipmentDamageChart = echarts.init(equipmentDamageChartRef.value)
}

const handleResize = () => {
  reservationChart?.resize()
  resourceTypeChart?.resize()
  successRateChart?.resize()
  equipmentDamageChart?.resize()
}

onMounted(() => {
  initCharts()
  loadStatistics()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  reservationChart?.dispose()
  resourceTypeChart?.dispose()
  successRateChart?.dispose()
  equipmentDamageChart?.dispose()
})
</script>

<style lang="scss" scoped>
.statistics-container {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .overview {
    .stat-card {
      display: flex;
      align-items: center;
      padding: 20px;
      background: #fff;
      border-radius: 8px;
      box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);

      .stat-icon {
        width: 60px;
        height: 60px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
      }

      .stat-info {
        margin-left: 15px;

        .stat-value {
          font-size: 28px;
          font-weight: bold;
          color: #303133;
        }

        .stat-label {
          font-size: 14px;
          color: #909399;
          margin-top: 5px;
        }
      }
    }
  }

  .damage-stat-card {
    padding: 20px;
    background: #fff;
    border-radius: 8px;
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
    text-align: center;

    .damage-stat-value {
      font-size: 32px;
      font-weight: bold;
      margin-bottom: 10px;
    }

    .damage-stat-label {
      font-size: 14px;
      color: #909399;
    }
  }
}
</style>