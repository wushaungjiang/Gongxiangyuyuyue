import request from '@/utils/request'

// 获取操作日志列表
export function getOperationLogList(params) {
  return request({
    url: '/api/operation-logs',
    method: 'get',
    params
  })
}

// 获取操作日志详情
export function getOperationLogById(id) {
  return request({
    url: `/api/operation-logs/${id}`,
    method: 'get'
  })
}

// 获取用户的操作日志
export function getUserOperationLogs(userId, params) {
  return request({
    url: `/api/operation-logs/user/${userId}`,
    method: 'get',
    params
  })
}

// 获取模块操作统计
export function getModuleStatistics(params) {
  return request({
    url: '/api/operation-logs/module-statistics',
    method: 'get',
    params
  })
}

// 导出操作日志
export function exportOperationLogs(params) {
  return request({
    url: '/api/operation-logs/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}