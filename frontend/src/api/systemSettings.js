import request from '@/utils/request'

// 获取系统设置
export function getSystemSettings() {
  return request({
    url: '/api/system-settings',
    method: 'get'
  })
}

// 更新系统设置
export function updateSystemSettings(data) {
  return request({
    url: '/api/system-settings',
    method: 'put',
    data
  })
}

// 获取指定配置项
export function getSettingByKey(key) {
  return request({
    url: `/api/system-settings/key/${key}`,
    method: 'get'
  })
}

// 更新指定配置项
export function updateSettingByKey(key, value) {
  return request({
    url: `/api/system-settings/key/${key}`,
    method: 'put',
    data: { value }
  })
}

// 重置系统设置
export function resetSystemSettings() {
  return request({
    url: '/api/system-settings/reset',
    method: 'post'
  })
}

// 获取预约规则设置
export function getReservationRules() {
  return request({
    url: '/api/system-settings/reservation-rules',
    method: 'get'
  })
}

// 更新预约规则设置
export function updateReservationRules(data) {
  return request({
    url: '/system-settings/reservation-rules',
    method: 'put',
    data
  })
}

// 获取安全须知设置
export function getSafetyGuidelines() {
  return request({
    url: '/system-settings/safety-guidelines',
    method: 'get'
  })
}

// 更新安全须知设置
export function updateSafetyGuidelines(data) {
  return request({
    url: '/system-settings/safety-guidelines',
    method: 'put',
    data
  })
}