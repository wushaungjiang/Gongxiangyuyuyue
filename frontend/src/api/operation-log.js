import request from '@/utils/request'

// 获取操作日志列表
export function getOperationLogList(params) {
  return request({
    url: '/api/operation-logs',
    method: 'get',
    params
  })
}

// 导出操作日志
export function exportOperationLog(params) {
  return request({
    url: '/api/operation-logs/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 获取操作日志详情
export function getOperationLogDetail(id) {
  return request({
    url: `/api/operation-logs/${id}`,
    method: 'get'
  })
}