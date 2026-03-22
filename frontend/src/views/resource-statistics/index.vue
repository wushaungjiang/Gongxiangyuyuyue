<template>
  <div class="resource-statistics">
    <el-row :gutter="20">
      <!-- 统计卡片 -->
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon venue">
              <el-icon><Location /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.venueReservationCount || 0 }}</div>
              <div class="stat-label">场地预约次数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon equipment">
              <el-icon><Monitor /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.equipmentReservationCount || 0 }}</div>
              <div class="stat-label">设备预约次数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon consumable">
              <el-icon><Box /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.consumableReservationCount || 0 }}</div>
              <div class="stat-label">耗材领用次数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon violation">
              <el-icon><Warning /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.violationCount || 0 }}</div>
              <div class="stat-label">违规记录数</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 筛选条件 -->
    <el-card class="filter-card">
      <el-form :inline="true" :model="filterForm">
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="filterForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="统计维度">
          <el-select v-model="filterForm.dimension" placeholder="请选择">
            <el-option label="按天" value="DAY" />
            <el-option label="按周" value="WEEK" />
            <el-option label="按月" value="MONTH" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchStatistics">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="success" @click="handleExport">导出报表</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 图表区域 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>预约趋势</span>
          </template>
          <div ref="lineChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>资源类型分布</span>
          </template>
          <div ref="pieChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>热门场地TOP10</span>
          </template>
          <div ref="venueBarChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>热门设备TOP10</span>
          </template>
          <div ref="equipmentBarChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 详细数据表格 -->
    <el-card>
      <template #header>
        <span>详细统计数据</span>
      </template>
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="date" label="日期" width="150" />
        <el-table-column prop="venueCount" label="场地预约" width="120" />
        <el-table-column prop="equipmentCount" label="设备预约" width="120" />
        <el-table-column prop="consumableCount" label="耗材领用" width="120" />
        <el-table-column prop="totalUsers" label="使用人数" width="120" />
        <el-table-column prop="avgDuration" label="平均使用时长(小时)" width="150" />
        <el-table-column prop="violationCount" label="违规次数" width="120" />
        <el-table-column prop="completionRate" label="完成率" width="120">
          <template #default="{ row }">
            {{ row.completionRate ? (row.completionRate * 100).toFixed(1) + '%' : '-' }}
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Location, Monitor, Box, Warning } from '@element-plus/icons-vue'
import { getStatistics } from '@/api/statistics'
import { exportData } from '@/api/export'
import * as echarts from 'echarts'

const loading = ref(false)
const statistics = ref({})
const tableData = ref([])
const lineChartRef = ref(null)
const pieChartRef = ref(null)
const venueBarChartRef = ref(null)
const equipmentBarChartRef = ref(null)

let lineChart = null
let pieChart = null
let venueBarChart = null
let equipmentBarChart = null

const filterForm = reactive({
  dateRange: [],
  dimension: 'DAY'
})

const initCharts = () => {
  // 折线图
  lineChart = echarts.init(lineChartRef.value)
  // 饼图
  pieChart = echarts.init(pieChartRef.value)
  // 柱状图
  venueBarChart = echarts.init(venueBarChartRef.value)
  equipmentBarChart = echarts.init(equipmentBarChartRef.value)
}

const updateCharts = (data) => {
  // 折线图配置
  const lineOption = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['场地预约', '设备预约', '耗材领用']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: data.trendDates || []
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '场地预约',
        type: 'line',
        data: data.venueTrend || [],
        smooth: true
      },
      {
        name: '设备预约',
        type: 'line',
        data: data.equipmentTrend || [],
        smooth: true
      },
      {
        name: '耗材领用',
        type: 'line',
        data: data.consumableTrend || [],
        smooth: true
      }
    ]
  }
  lineChart.setOption(lineOption)

  // 饼图配置
  const pieOption = {
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left'
    },
    series: [
      {
        name: '预约类型',
        type: 'pie',
        radius: '50%',
        data: [
          { value: statistics.value.venueReservationCount || 0, name: '场地预约' },
          { value: statistics.value.equipmentReservationCount || 0, name: '设备预约' },
          { value: statistics.value.consumableReservationCount || 0, name: '耗材领用' }
        ],
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }
    ]
  }
  pieChart.setOption(pieOption)

  // 场地柱状图
  const venueBarOption = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'value'
    },
    yAxis: {
      type: 'category',
      data: (data.popularVenues || []).map(item => item.name).reverse()
    },
    series: [
      {
        name: '预约次数',
        type: 'bar',
        data: (data.popularVenues || []).map(item => item.count).reverse(),
        itemStyle: {
          color: '#409EFF'
        }
      }
    ]
  }
  venueBarChart.setOption(venueBarOption)

  // 设备柱状图
  const equipmentBarOption = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'value'
    },
    yAxis: {
      type: 'category',
      data: (data.popularEquipments || []).map(item => item.name).reverse()
    },
    series: [
      {
        name: '预约次数',
        type: 'bar',
        data: (data.popularEquipments || []).map(item => item.count).reverse(),
        itemStyle: {
          color: '#67C23A'
        }
      }
    ]
  }
  equipmentBarChart.setOption(equipmentBarOption)
}

const fetchStatistics = async () => {
  loading.value = true
  try {
    const params = {
      dimension: filterForm.dimension
    }
    if (filterForm.dateRange && filterForm.dateRange.length === 2) {
      params.startDate = filterForm.dateRange[0]
      params.endDate = filterForm.dateRange[1]
    }
    
    const res = await getStatistics(params)
    if (res.code === 200) {
      statistics.value = res.data.summary || {}
      tableData.value = res.data.details || []
      updateCharts(res.data)
    }
  } catch (error) {
    ElMessage.error('获取统计数据失败')
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  filterForm.dateRange = []
  filterForm.dimension = 'DAY'
  fetchStatistics()
}

const handleExport = async () => {
  try {
    const params = {
      type: 'STATISTICS',
      dimension: filterForm.dimension
    }
    if (filterForm.dateRange && filterForm.dateRange.length === 2) {
      params.startDate = filterForm.dateRange[0]
      params.endDate = filterForm.dateRange[1]
    }
    
    const res = await exportData(params)
    const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `资源使用统计_${new Date().toISOString().slice(0, 10)}.xlsx`
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (error) {
    ElMessage.error('导出失败')
  }
}

const handleResize = () => {
  lineChart?.resize()
  pieChart?.resize()
  venueBarChart?.resize()
  equipmentBarChart?.resize()
}

onMounted(() => {
  initCharts()
  fetchStatistics()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  lineChart?.dispose()
  pieChart?.dispose()
  venueBarChart?.dispose()
  equipmentBarChart?.dispose()
})
</script>

<style scoped>
.resource-statistics {
  padding: 20px;
}

.stat-card {
  margin-bottom: 20px;
}

.stat-content {
  display: flex;
  align-items: center;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 15px;
  font-size: 28px;
  color: white;
}

.stat-icon.venue {
  background: linear-gradient(135deg, #409EFF, #66b1ff);
}

.stat-icon.equipment {
  background: linear-gradient(135deg, #67C23A, #85ce61);
}

.stat-icon.consumable {
  background: linear-gradient(135deg, #E6A23C, #ebb563);
}

.stat-icon.violation {
  background: linear-gradient(135deg, #F56C6C, #f78989);
}

.stat-info {
  flex: 1;
}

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

.filter-card {
  margin-bottom: 20px;
}

.chart-row {
  margin-bottom: 20px;
}

.chart-container {
  height: 350px;
}
</style>