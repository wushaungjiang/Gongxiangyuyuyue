<template>
  <div class="resource-calendar">
    <el-card shadow="never">
      <template #header>
        <div class="calendar-header">
          <span>{{ title }}</span>
          <div class="header-actions">
            <el-button-group>
              <el-button size="small" @click="changeWeek(-1)">
                <el-icon><ArrowLeft /></el-icon>
                上一周
              </el-button>
              <el-button size="small" @click="goToToday">今天</el-button>
              <el-button size="small" @click="changeWeek(1)">
                下一周
                <el-icon><ArrowRight /></el-icon>
              </el-button>
            </el-button-group>
          </div>
        </div>
      </template>

      <div class="calendar-body">
        <!-- 时间轴 -->
        <div class="time-axis">
          <div class="time-label"></div>
          <div 
            v-for="day in weekDays" 
            :key="day.date"
            class="day-header"
            :class="{ 'is-today': day.isToday }"
          >
            <div class="day-name">{{ day.dayName }}</div>
            <div class="day-date">{{ day.dateStr }}</div>
          </div>
        </div>

        <!-- 时间格子 -->
        <div class="time-slots">
          <div 
            v-for="hour in timeSlots" 
            :key="hour"
            class="time-row"
          >
            <div class="time-label">{{ hour }}:00</div>
            <div 
              v-for="day in weekDays" 
              :key="day.date"
              class="time-cell"
              :class="getCellClass(day.date, hour)"
              @click="handleCellClick(day.date, hour)"
            >
              <!-- 预约记录 -->
              <div
                v-for="reservation in getReservations(day.date, hour)"
                :key="reservation.id"
                class="reservation-block"
                :class="getStatusClass(reservation.status)"
                @click.stop="handleReservationClick(reservation)"
              >
                <div class="reservation-title">{{ reservation.title }}</div>
                <div class="reservation-user">{{ reservation.userName }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 图例 -->
      <div class="calendar-legend">
        <div class="legend-item">
          <span class="legend-color available"></span>
          <span>可预约</span>
        </div>
        <div class="legend-item">
          <span class="legend-color pending"></span>
          <span>待审批</span>
        </div>
        <div class="legend-item">
          <span class="legend-color approved"></span>
          <span>已批准</span>
        </div>
        <div class="legend-item">
          <span class="legend-color unavailable"></span>
          <span>不可用</span>
        </div>
      </div>
    </el-card>

    <!-- 预约详情弹窗 -->
    <el-dialog
      v-model="showDetail"
      title="预约详情"
      width="500px"
    >
      <el-descriptions v-if="currentReservation" :column="1" border>
        <el-descriptions-item label="预约人">
          {{ currentReservation.userName }}
        </el-descriptions-item>
        <el-descriptions-item label="预约时间">
          {{ currentReservation.startTime }} 至 {{ currentReservation.endTime }}
        </el-descriptions-item>
        <el-descriptions-item label="使用目的">
          {{ currentReservation.purpose }}
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusTagType(currentReservation.status)">
            {{ getStatusText(currentReservation.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="备注">
          {{ currentReservation.description || '无' }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { ArrowLeft, ArrowRight } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const props = defineProps({
  resourceId: {
    type: [String, Number],
    required: true
  },
  resourceType: {
    type: String,
    default: 'lab_room'
  },
  title: {
    type: String,
    default: '资源预约日历'
  },
  reservations: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['cell-click', 'reservation-click'])

const currentWeek = ref(new Date())
const showDetail = ref(false)
const currentReservation = ref(null)

// 时间段（8:00 - 22:00）
const timeSlots = Array.from({ length: 15 }, (_, i) => i + 8)

// 一周的日期
const weekDays = computed(() => {
  const days = []
  const startOfWeek = new Date(currentWeek.value)
  startOfWeek.setDate(startOfWeek.getDate() - startOfWeek.getDay() + 1) // 周一

  const dayNames = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
  const today = new Date()
  today.setHours(0, 0, 0, 0)

  for (let i = 0; i < 7; i++) {
    const date = new Date(startOfWeek)
    date.setDate(date.getDate() + i)
    
    days.push({
      date: date.toISOString().split('T')[0],
      dayName: dayNames[i],
      dateStr: `${date.getMonth() + 1}/${date.getDate()}`,
      isToday: date.getTime() === today.getTime()
    })
  }

  return days
})

// 切换周
const changeWeek = (direction) => {
  const newDate = new Date(currentWeek.value)
  newDate.setDate(newDate.getDate() + direction * 7)
  currentWeek.value = newDate
}

// 回到今天
const goToToday = () => {
  currentWeek.value = new Date()
}

// 获取单元格样式
const getCellClass = (date, hour) => {
  const now = new Date()
  const cellDate = new Date(date)
  cellDate.setHours(hour, 0, 0, 0)

  // 过去的时间不可用
  if (cellDate < now) {
    return 'past'
  }

  // 检查是否有预约
  const reservations = getReservations(date, hour)
  if (reservations.length > 0) {
    return 'has-reservation'
  }

  return 'available'
}

// 获取指定时间段的预约
const getReservations = (date, hour) => {
  return props.reservations.filter(r => {
    const startDate = new Date(r.startTime)
    const endDate = new Date(r.endTime)
    const cellDate = new Date(date)
    cellDate.setHours(hour, 0, 0, 0)

    return cellDate >= startDate && cellDate < endDate
  })
}

// 获取预约状态样式
const getStatusClass = (status) => {
  const statusMap = {
    0: 'pending',      // 待审批
    1: 'approved',     // 已批准
    2: 'rejected',     // 已拒绝
    3: 'cancelled',    // 已取消
    4: 'completed'     // 已完成
  }
  return statusMap[status] || 'pending'
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  const typeMap = {
    0: 'warning',
    1: 'success',
    2: 'danger',
    3: 'info',
    4: ''
  }
  return typeMap[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const textMap = {
    0: '待审批',
    1: '已批准',
    2: '已拒绝',
    3: '已取消',
    4: '已完成'
  }
  return textMap[status] || '未知'
}

// 单元格点击
const handleCellClick = (date, hour) => {
  const now = new Date()
  const cellDate = new Date(date)
  cellDate.setHours(hour, 0, 0, 0)

  if (cellDate < now) {
    ElMessage.warning('不能预约过去的时间')
    return
  }

  // 检查是否已有预约
  const reservations = getReservations(date, hour)
  if (reservations.length > 0) {
    ElMessage.warning('该时间段已被预约')
    return
  }

  emit('cell-click', { date, hour })
}

// 预约点击
const handleReservationClick = (reservation) => {
  currentReservation.value = reservation
  showDetail.value = true
  emit('reservation-click', reservation)
}

onMounted(() => {
  // 可以在这里加载预约数据
})
</script>

<style lang="scss" scoped>
.resource-calendar {
  .calendar-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    span {
      font-size: 16px;
      font-weight: 600;
    }
  }

  .calendar-body {
    .time-axis {
      display: flex;
      border-bottom: 1px solid #EBEEF5;
      margin-bottom: 10px;
      
      .time-label {
        width: 80px;
        flex-shrink: 0;
      }
      
      .day-header {
        flex: 1;
        text-align: center;
        padding: 10px;
        
        &.is-today {
          background: #ECF5FF;
          border-radius: 4px;
          
          .day-date {
            color: #409EFF;
            font-weight: 600;
          }
        }
        
        .day-name {
          font-size: 14px;
          color: #606266;
          margin-bottom: 5px;
        }
        
        .day-date {
          font-size: 16px;
          font-weight: 600;
          color: #303133;
        }
      }
    }

    .time-slots {
      .time-row {
        display: flex;
        min-height: 60px;
        border-bottom: 1px solid #EBEEF5;
        
        &:last-child {
          border-bottom: none;
        }
        
        .time-label {
          width: 80px;
          flex-shrink: 0;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 12px;
          color: #909399;
          background: #F5F7FA;
        }
        
        .time-cell {
          flex: 1;
          border-right: 1px solid #EBEEF5;
          padding: 2px;
          cursor: pointer;
          transition: all 0.3s;
          position: relative;
          
          &:last-child {
            border-right: none;
          }
          
          &.available {
            background: #F0F9FF;
            
            &:hover {
              background: #D9ECFF;
            }
          }
          
          &.past {
            background: #F5F7FA;
            cursor: not-allowed;
          }
          
          &.has-reservation {
            background: #FFF;
          }
          
          .reservation-block {
            background: #409EFF;
            color: #FFF;
            padding: 4px 8px;
            border-radius: 4px;
            font-size: 12px;
            margin-bottom: 2px;
            cursor: pointer;
            transition: all 0.3s;
            
            &:hover {
              opacity: 0.8;
            }
            
            &.pending {
              background: #E6A23C;
            }
            
            &.approved {
              background: #67C23A;
            }
            
            &.unavailable {
              background: #909399;
            }
            
            .reservation-title {
              font-weight: 600;
              white-space: nowrap;
              overflow: hidden;
              text-overflow: ellipsis;
            }
            
            .reservation-user {
              font-size: 11px;
              opacity: 0.9;
            }
          }
        }
      }
    }
  }

  .calendar-legend {
    display: flex;
    gap: 20px;
    margin-top: 20px;
    padding-top: 20px;
    border-top: 1px solid #EBEEF5;
    
    .legend-item {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 14px;
      color: #606266;
      
      .legend-color {
        width: 20px;
        height: 20px;
        border-radius: 4px;
        
        &.available {
          background: #F0F9FF;
          border: 1px solid #409EFF;
        }
        
        &.pending {
          background: #E6A23C;
        }
        
        &.approved {
          background: #67C23A;
        }
        
        &.unavailable {
          background: #909399;
        }
      }
    }
  }
}
</style>