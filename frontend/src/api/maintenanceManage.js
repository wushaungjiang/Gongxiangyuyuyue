import request from '@/utils/request'

// 设备维护计划
export function getMaintenancePlanList(params) {
  return request({
    url: '/api/maintenance-manage/plan',
    method: 'get',
    params
  })
}

export function createMaintenancePlan(data) {
  return request({
    url: '/api/maintenance-manage/plan',
    method: 'post',
    data
  })
}

export function updateMaintenancePlan(id, data) {
  return request({
    url: `/api/maintenance-manage/plan/${id}`,
    method: 'put',
    data
  })
}

export function deleteMaintenancePlan(id) {
  return request({
    url: `/api/maintenance-manage/plan/${id}`,
    method: 'delete'
  })
}

// 维护记录录入
export function getMaintenanceRecordList(params) {
  return request({
    url: '/api/maintenance-manage/record',
    method: 'get',
    params
  })
}

export function createMaintenanceRecord(data) {
  return request({
    url: '/api/maintenance-manage/record',
    method: 'post',
    data
  })
}

export function updateMaintenanceRecord(id, data) {
  return request({
    url: `/api/maintenance-manage/record/${id}`,
    method: 'put',
    data
  })
}

export function deleteMaintenanceRecord(id) {
  return request({
    url: `/api/maintenance-manage/record/${id}`,
    method: 'delete'
  })
}

// 维护提醒推送
export function getMaintenanceReminderList(params) {
  return request({
    url: '/api/maintenance-manage/reminder',
    method: 'get',
    params
  })
}

export function sendMaintenanceReminder(id) {
  return request({
    url: `/api/maintenance-manage/reminder/${id}/send`,
    method: 'post'
  })
}

export function sendMaintenanceReminderBatch(ids) {
  return request({
    url: '/api/maintenance-manage/reminder/batch-send',
    method: 'post',
    data: { ids }
  })
}

export function confirmMaintenanceReminder(id) {
  return request({
    url: `/api/maintenance-manage/reminder/${id}/confirm`,
    method: 'post'
  })
}

// 耗材库存预警
export function getStockWarningList(params) {
  return request({
    url: '/api/maintenance-manage/stock-warning',
    method: 'get',
    params
  })
}

export function getStockWarningStatistics() {
  return request({
    url: '/api/maintenance-manage/stock-warning/statistics',
    method: 'get'
  })
}

export function restockConsumable(data) {
  return request({
    url: '/api/maintenance-manage/stock-warning/restock',
    method: 'post',
    data
  })
}

export function ignoreStockWarning(id) {
  return request({
    url: `/api/maintenance-manage/stock-warning/${id}/ignore`,
    method: 'post'
  })
}

export function getStockWarningHistory(consumableId) {
  return request({
    url: `/api/maintenance-manage/stock-warning/history/${consumableId}`,
    method: 'get'
  })
}