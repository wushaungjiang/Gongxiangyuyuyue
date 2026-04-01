import request from '@/utils/request'

// 维修记录相关API

// 获取维修记录列表
export function getRepairRecordList(params) {
  return request({
    url: '/api/repair-record/list',
    method: 'get',
    params
  })
}

// 获取维修记录详情
export function getRepairRecordDetail(id) {
  return request({
    url: `/api/repair-record/${id}`,
    method: 'get'
  })
}

// 创建维修记录
export function createRepairRecord(data) {
  return request({
    url: '/api/repair-record',
    method: 'post',
    data
  })
}

// 更新维修记录
export function updateRepairRecord(id, data) {
  return request({
    url: `/api/repair-record/${id}`,
    method: 'put',
    data
  })
}

// 删除维修记录
export function deleteRepairRecord(id) {
  return request({
    url: `/api/repair-record/${id}`,
    method: 'delete'
  })
}

// 获取待维修的工单列表
export function getPendingRepairList() {
  return request({
    url: '/api/repair-record/pending-repairs',
    method: 'get'
  })
}

// 根据设备ID获取维修历史
export function getRepairHistoryByEquipment(equipmentId) {
  return request({
    url: `/api/repair-record/equipment/${equipmentId}`,
    method: 'get'
  })
}

// 根据维修人员获取维修记录
export function getRepairRecordsByMaintainer(maintainerId, params) {
  return request({
    url: `/api/repair-record/maintainer/${maintainerId}`,
    method: 'get',
    params
  })
}

// 获取维修统计数据
export function getRepairStatistics(params) {
  return request({
    url: '/api/repair-record/statistics',
    method: 'get',
    params
  })
}

// 导出维修记录
export function exportRepairRecords(params) {
  return request({
    url: '/api/repair-record/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}