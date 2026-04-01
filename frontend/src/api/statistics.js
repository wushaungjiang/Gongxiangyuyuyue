import request from '@/utils/request'

// 获取概览统计数据
export function getOverviewStatistics() {
  return request({
    url: '/api/statistics/overview',
    method: 'get'
  })
}

// 获取预约统计数据
export function getReservationStatistics(params) {
  return request({
    url: '/api/statistics/reservations',
    method: 'get',
    params
  })
}

// 获取资源统计数据
export function getResourceStatistics() {
  return request({
    url: '/api/statistics/resources',
    method: 'get'
  })
}

// 获取用户统计数据
export function getUserStatistics() {
  return request({
    url: '/api/statistics/users',
    method: 'get'
  })
}

// 获取预约趋势
export function getReservationTrend(params) {
  return request({
    url: '/api/statistics/trend',
    method: 'get',
    params
  })
}

// 获取资源使用排行
export function getResourceUsageRanking(params) {
  return request({
    url: '/api/statistics/resource-ranking',
    method: 'get',
    params
  })
}

// 获取用户活跃度排行
export function getUserActivityRanking(params) {
  return request({
    url: '/api/statistics/user-ranking',
    method: 'get',
    params
  })
}

// 获取院系使用统计
export function getDepartmentUsage(params) {
  return request({
    url: '/api/statistics/department-usage',
    method: 'get',
    params
  })
}

// 获取统计数据
export const getStatistics = (params) => {
  return request({
    url: '/api/statistics',
    method: 'get',
    params
  })
}

// 导出统计数据
export function exportStatistics(params) {
  return request({
    url: '/api/statistics/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 获取时段分布统计
export function getTimeDistribution(params) {
  return request({
    url: '/api/statistics/time-distribution',
    method: 'get',
    params
  })
}

// 获取预约成功率统计
export function getReservationSuccessRate(params) {
  return request({
    url: '/api/statistics/reservation-success-rate',
    method: 'get',
    params
  })
}

// 获取设备损耗数据统计
export function getEquipmentDamageStats(params) {
  return request({
    url: '/api/statistics/equipment-damage-stats',
    method: 'get',
    params
  })
}

// 获取资源使用率深度分析
export function getResourceUsageAnalysis(params) {
  return request({
    url: '/api/statistics/resource-usage-analysis',
    method: 'get',
    params
  })
}

// 获取资源使用率列表
export function getResourceUsageRate(params) {
  return request({
    url: '/api/statistics/usage-rate',
    method: 'get',
    params
  })
}