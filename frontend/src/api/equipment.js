import request from '@/utils/request'

// 获取设备列表
export function getEquipmentList(params) {
  return request({
    url: '/api/equipment',
    method: 'get',
    params
  })
}

// 获取设备详情
export function getEquipmentById(id) {
  return request({
    url: `/api/equipment/${id}`,
    method: 'get'
  })
}

// 创建设备
export function createEquipment(data) {
  return request({
    url: '/api/equipment',
    method: 'post',
    data
  })
}

// 更新设备
export function updateEquipment(id, data) {
  return request({
    url: `/api/equipment/${id}`,
    method: 'put',
    data
  })
}

// 删除设备
export function deleteEquipment(id) {
  return request({
    url: `/api/equipment/${id}`,
    method: 'delete'
  })
}

// 更新设备状态
export function updateEquipmentStatus(id, status) {
  return request({
    url: `/api/equipment/${id}/status`,
    method: 'put',
    params: { status }
  })
}

// 获取设备状态统计
export function getEquipmentStatistics() {
  return request({
    url: '/api/equipment/statistics/status',
    method: 'get'
  })
}
