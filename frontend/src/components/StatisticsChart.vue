<template>
  <div class="statistics-chart">
    <el-card shadow="never">
      <template #header>
        <div class="chart-header">
          <span>{{ title }}</span>
          <div class="header-actions">
            <el-radio-group v-model="chartType" size="small" @change="handleChartTypeChange">
              <el-radio-button label="bar">柱状图</el-radio-button>
              <el-radio-button label="line">折线图</el-radio-button>
              <el-radio-button label="pie">饼图</el-radio-button>
            </el-radio-group>
            <el-date-picker
              v-if="showDateRange"
              v-model="dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              size="small"
              style="margin-left: 10px;"
              @change="handleDateChange"
            />
          </div>
        </div>
      </template>

      <div ref="chartRef" class="chart-container" :style="{ height: height + 'px' }"></div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch, nextTick } from 'vue'
import * as echarts from 'echarts'

const props = defineProps({
  title: {
    type: String,
    default: '数据统计'
  },
  chartData: {
    type: Object,
    required: true
  },
  height: {
    type: Number,
    default: 400
  },
  showDateRange: {
    type: Boolean,
    default: true
  }
})

const emit = defineEmits(['date-change', 'chart-type-change'])

const chartRef = ref(null)
const chartType = ref('bar')
const dateRange = ref([])
let chartInstance = null

// 初始化图表
const initChart = () => {
  if (!chartRef.value) return
  
  chartInstance = echarts.init(chartRef.value)
  updateChart()
  
  // 监听窗口大小变化
  window.addEventListener('resize', handleResize)
}

// 更新图表
const updateChart = () => {
  if (!chartInstance || !props.chartData) return
  
  let option = {}
  
  switch (chartType.value) {
    case 'bar':
      option = getBarOption()
      break
    case 'line':
      option = getLineOption()
      break
    case 'pie':
      option = getPieOption()
      break
  }
  
  chartInstance.setOption(option, true)
}

// 柱状图配置
const getBarOption = () => {
  return {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    legend: {
      data: props.chartData.legend || [],
      bottom: 0
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: props.chartData.xAxis || [],
      axisLabel: {
        interval: 0,
        rotate: 30
      }
    },
    yAxis: {
      type: 'value',
      name: props.chartData.yAxisName || ''
    },
    series: (props.chartData.series || []).map((item, index) => ({
      name: item.name,
      type: 'bar',
      data: item.data,
      itemStyle: {
        color: getChartColor(index)
      },
      label: {
        show: true,
        position: 'top'
      }
    }))
  }
}

// 折线图配置
const getLineOption = () => {
  return {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: props.chartData.legend || [],
      bottom: 0
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: props.chartData.xAxis || [],
      axisLabel: {
        interval: 0,
        rotate: 30
      }
    },
    yAxis: {
      type: 'value',
      name: props.chartData.yAxisName || ''
    },
    series: (props.chartData.series || []).map((item, index) => ({
      name: item.name,
      type: 'line',
      data: item.data,
      smooth: true,
      itemStyle: {
        color: getChartColor(index)
      },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: getChartColor(index, 0.3) },
          { offset: 1, color: getChartColor(index, 0.05) }
        ])
      }
    }))
  }
}

// 饼图配置
const getPieOption = () => {
  const pieData = (props.chartData.xAxis || []).map((name, index) => ({
    name,
    value: props.chartData.series?.[0]?.data?.[index] || 0
  }))

  return {
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left',
      top: 'center'
    },
    series: [
      {
        name: props.chartData.series?.[0]?.name || '统计',
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['60%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: true,
          formatter: '{b}: {c}'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 16,
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: true
        },
        data: pieData
      }
    ]
  }
}

// 获取图表颜色
const getChartColor = (index, opacity = 1) => {
  const colors = [
    `rgba(64, 158, 255, ${opacity})`,
    `rgba(103, 194, 58, ${opacity})`,
    `rgba(230, 162, 60, ${opacity})`,
    `rgba(245, 108, 108, ${opacity})`,
    `rgba(144, 147, 153, ${opacity})`,
    `rgba(0, 206, 209, ${opacity})`,
    `rgba(255, 105, 180, ${opacity})`,
    `rgba(138, 43, 226, ${opacity})`
  ]
  return colors[index % colors.length]
}

// 处理窗口大小变化
const handleResize = () => {
  chartInstance?.resize()
}

// 处理图表类型变化
const handleChartTypeChange = (type) => {
  updateChart()
  emit('chart-type-change', type)
}

// 处理日期变化
const handleDateChange = (dates) => {
  emit('date-change', dates)
}

// 监听数据变化
watch(() => props.chartData, () => {
  nextTick(() => {
    updateChart()
  })
}, { deep: true })

// 监听图表类型变化
watch(chartType, () => {
  nextTick(() => {
    updateChart()
  })
})

onMounted(() => {
  nextTick(() => {
    initChart()
  })
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  chartInstance?.dispose()
})
</script>

<style lang="scss" scoped>
.statistics-chart {
  .chart-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    span {
      font-size: 16px;
      font-weight: 600;
    }
    
    .header-actions {
      display: flex;
      align-items: center;
    }
  }
  
  .chart-container {
    width: 100%;
  }
}
</style>