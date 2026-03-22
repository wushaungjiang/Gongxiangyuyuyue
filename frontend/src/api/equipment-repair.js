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
    method: 'post',
    data
  })
}

// 获取设备的报修历史
export function getEquipmentRepairHistory(equipmentId) {
  return request({
    url: `/api/equipment-repair/equipment/${equipmentId}`,
    method: 'get'
  })
}