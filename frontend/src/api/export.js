import request from '@/utils/request'

// 导出预约数据
export function exportReservations(params) {
  return request({
    url: '/api/export/reservations',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 导出使用记录
export function exportUsageRecords(params) {
  return request({
    url: '/api/export/usage-records',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 导出违规记录
export function exportViolations(params) {
  return request({
    url: '/api/export/violations',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 导出用户数据
export function exportUsers(params) {
  return request({
    url: '/api/export/users',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 导出设备数据
export function exportEquipments(params) {
  return request({
    url: '/api/export/equipments',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 导出耗材数据
export function exportConsumables(params) {
  return request({
    url: '/api/export/consumables',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 导出场地数据
export function exportVenues(params) {
  return request({
    url: '/api/export/venues',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 导出统计数据
export function exportStatistics(params) {
  return request({
    url: '/api/export/statistics',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 下载用户导入模板
export function downloadUserTemplate() {
  return request({
    url: '/api/export/template/users',
    method: 'get',
    responseType: 'blob'
  })
}