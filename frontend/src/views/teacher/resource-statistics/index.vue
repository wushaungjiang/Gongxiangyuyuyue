<template>
  <div class="resource-statistics">
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>资源使用统计</span>
          <el-button type="primary" size="small" @click="exportData">导出报表</el-button>
        </div>
      </template>

      <!-- 时间筛选 -->
      <el-form :model="searchForm" inline style="margin-bottom: 20px">
        <el-form-item label="统计周期">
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
          <el-button type="primary" @click="loadData">查询</el-button>
        </el-form-item>
      </el-form>

      <!-- 统计卡片 -->
      <el-row :gutter="20" style="margin-bottom: 20px">
        <el-col :span="6">
          <el-card shadow="hover">
            <el-statistic title="场地预约总数" :value="statistics.labRoomReservationCount" />
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover">
            <el-statistic title="设备预约总数" :value="statistics.equipmentReservationCount" />
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover">
            <el-statistic title="耗材领用总数" :value="statistics.consumableReservationCount" />
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover">
            <el-statistic title="违规记录数" :value="statistics.violationCount" />
          </el-card>
        </el-col>
      </el-row>

      <!-- 图表区域 -->
      <el-row :gutter="20">
        <el-col :span="12">
          <el-card>
            <template #header>
              <span>场地使用率排行</span>
            </template>
            <div ref="labRoomChartRef" style="height: 300px"></div>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card>
            <template #header>
              <span>设备使用率排行</span>
            </template>
            <div ref="equipmentChartRef" style="height: 300px"></div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" style="margin-top: 20px">
        <el-col :span="12">
          <el-card>
            <template #header>
              <span>耗材消耗排行</span>
            </template>
            <div ref="consumableChartRef" style="height: 300px"></div>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card>
            <template #header>
              <span>预约趋势</span>
            </template>
            <div ref="trendChartRef" style="height: 300px"></div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 详细数据表格 -->
      <el-card style="margin-top: 20px">
        <template #header>
          <span>详细数据</span>
        </template>
        <el-table :data="detailList" v-loading="loading" border>
          <el-table-column prop="resourceType" label="资源类型" width="100">
            <template #default="{ row }">
              <el-tag v-if="row.resourceType === 'LAB_ROOM'" type="success" size="small">场地</el-tag>
              <el-tag v-else-if="row.resourceType === 'EQUIPMENT'" type="warning" size="small">设备</el-tag>
              <el-tag v-else type="info" size="small">耗材</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="resourceName" label="资源名称" />
          <el-table-column prop="reservationCount" label="预约次数" width="100" />
          <el-table-column prop="useHours" label="使用时长（小时）" width="140" />
          <el-table-column prop="userCount" label="使用人数" width="100" />
          <el-table-column prop="utilizationRate" label="使用率" width="100">
            <template #default="{ row }">
              {{ row.utilizationRate }}%
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { getResourceStatistics, getReservationTrend } from '@/api/statistics'

export default {
  name: 'ResourceStatistics',
  setup() {
    const loading = ref(false)
    const labRoomChartRef = ref(null)
    const equipmentChartRef = ref(null)
    const consumableChartRef = ref(null)
    const trendChartRef = ref(null)
    
    let labRoomChart = null
    let equipmentChart = null
    let consumableChart = null
    let trendChart = null

    const searchForm = reactive({
      dateRange: []
    })

    const statistics = reactive({
      labRoomReservationCount: 0,
      equipmentReservationCount: 0,
      consumableReservationCount: 0,
      violationCount: 0
    })

    const detailList = ref([])

    const initCharts = () => {
      labRoomChart = echarts.init(labRoomChartRef.value)
      equipmentChart = echarts.init(equipmentChartRef.value)
      consumableChart = echarts.init(consumableChartRef.value)
      trendChart = echarts.init(trendChartRef.value)
    }

    const loadData = async () => {
      loading.value = true
      try {
        const res = await getResourceStatistics(searchForm.dateRange)
        
        // 更新统计数据
        Object.assign(statistics, res.data.statistics)
        detailList.value = res.data.detailList

        // 更新图表
        updateLabRoomChart(res.data.labRoomRanking)
        updateEquipmentChart(res.data.equipmentRanking)
        updateConsumableChart(res.data.consumableRanking)
        
        // 加载趋势数据
        const trendRes = await getReservationTrend(searchForm.dateRange)
        updateTrendChart(trendRes.data)
      } catch (error) {
        ElMessage.error('加载数据失败')
      } finally {
        loading.value = false
      }
    }

    const updateLabRoomChart = (data) => {
      labRoomChart.setOption({
        tooltip: { trigger: 'axis' },
        xAxis: { type: 'category', data: data.map(item => item.name) },
        yAxis: { type: 'value' },
        series: [{
          type: 'bar',
          data: data.map(item => item.count),
          itemStyle: { color: '#67c23a' }
        }]
      })
    }

    const updateEquipmentChart = (data) => {
      equipmentChart.setOption({
        tooltip: { trigger: 'axis' },
        xAxis: { type: 'category', data: data.map(item => item.name) },
        yAxis: { type: 'value' },
        series: [{
          type: 'bar',
          data: data.map(item => item.count),
          itemStyle: { color: '#e6a23c' }
        }]
      })
    }

    const updateConsumableChart = (data) => {
      consumableChart.setOption({
        tooltip: { trigger: 'item' },
        series: [{
          type: 'pie',
          radius: '60%',
          data: data.map(item => ({ name: item.name, value: item.count }))
        }]
      })
    }

    const updateTrendChart = (data) => {
      trendChart.setOption({
        tooltip: { trigger: 'axis' },
        legend: { data: ['场地', '设备', '耗材'] },
        xAxis: { type: 'category', data: data.dates },
        yAxis: { type: 'value' },
        series: [
          {
            name: '场地',
            type: 'line',
            data: data.labRoomData
          },
          {
            name: '设备',
            type: 'line',
            data: data.equipmentData
          },
          {
            name: '耗材',
            type: 'line',
            data: data.consumableData
          }
        ]
      })
    }

    const exportData = () => {
      ElMessage.success('导出功能开发中')
    }

    const handleResize = () => {
      labRoomChart?.resize()
      equipmentChart?.resize()
      consumableChart?.resize()
      trendChart?.resize()
    }

    onMounted(() => {
      initCharts()
      loadData()
      window.addEventListener('resize', handleResize)
    })

    onUnmounted(() => {
      window.removeEventListener('resize', handleResize)
      labRoomChart?.dispose()
      equipmentChart?.dispose()
      consumableChart?.dispose()
      trendChart?.dispose()
    })

    return {
      loading,
      labRoomChartRef,
      equipmentChartRef,
      consumableChartRef,
      trendChartRef,
      searchForm,
      statistics,
      detailList,
      loadData,
      exportData
    }
  }
}
</script>

<style scoped>
.resource-statistics {
  padding: 20px;
}
</style>