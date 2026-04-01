import request from '@/utils/request'

// 设备报修相关API

// 获取报修列表
export function getRepairList(params) {
  return request({
    url: '/api/equipment-repair/list',
    method: 'get',
    params
  })
}

// 获取报修详情
export function getRepairDetail(id) {
  return request({
    url: `/api/equipment-repair/${id}`,
    method: 'get'
  })
}

// 提交报修申请
export function createRepair(data) {
  return request({
    url: '/api/equipment-repair',
    method: 'post',
    data
  })
}

// 更新报修信息
export function updateRepair(id, data) {
  return request({
    url: `/api/equipment-repair/${id}`,
    method: 'put',
    data
  })
}

// 删除报修记录
export function deleteRepair(id) {
  return request({
    url: `/api/equipment-repair/${id}`,
    method: 'delete'
  })
}

// 处理报修（接单/完成）
export function handleRepair(id, data) {
  return request({
    url: `/api/equipment-repair/${id}/handle`,
    method: 'put',
    data
  })
}

// 审核报修申请 - 通过
export function approveRepair(id, data) {
  return request({
    url: `/api/equipment-repair/${id}/approve`,
    method: 'post',
    data
  })
}

// 审核报修申请 - 驳回
export function rejectRepair(id, data) {
  return request({
    url: `/api/equipment-repair/${id}/reject`,
    method: 'post',
    data
  })
}

// 录入维修记录
export function recordRepairDetail(id, data) {
  return request({
    url: `/api/equipment-repair/${id}/record`,
    method: 'post',
    data
  })
}

// 获取报修工单详情（包含维修记录）
export function getRepairDetailWithRecords(id) {
  return request({
    url: `/api/equipment-repair/${id}/detail-with-records`,
    method: 'get'
  })
}

// 获取设备的报修历史
export function getEquipmentRepairHistory(equipmentId) {
  return request({
    url: `/api/equipment-repair/equipment/${equipmentId}`,
    method: 'get'
  })
}

// 完成维修
export function completeRepair(id, data) {
  return request({
    url: `/api/equipment-repair/${id}/complete`,
    method: 'post',
    data
  })
}