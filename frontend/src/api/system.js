import request from '@/utils/request'

// 获取系统配置
export function getSystemConfig() {
  return request({
    url: '/api/system/config',
    method: 'get'
  })
}

// 获取院系列表
export function getDepartmentList() {
  return request({
    url: '/api/system/departments',
    method: 'get'
  })
}

// 保存系统配置
export function saveSystemConfig(data) {
  return request({
    url: '/api/system/config',
    method: 'post',
    data
  })
}

// 更新系统配置
export function updateSystemConfig(data) {
  return request({
    url: '/api/system/config',
    method: 'put',
    data
  })
}

// 获取安全须知配置
export function getSafetyConfig() {
  return request({
    url: '/api/system/safety-config',
    method: 'get'
  })
}

// 保存安全须知配置
export function saveSafetyConfig(data) {
  return request({
    url: '/api/system/safety-config',
    method: 'post',
    data
  })
}

// 导出数据
export function exportData(data) {
  return request({
    url: '/api/export',
    method: 'post',
    data,
    responseType: 'blob'
  })
}

// 获取导出记录
export function getExportRecords(params) {
  return request({
    url: '/api/export/records',
    method: 'get',
    params
  })
}