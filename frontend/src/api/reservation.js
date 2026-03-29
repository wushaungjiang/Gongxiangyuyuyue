import request from '@/utils/request'

// 获取预约列表
export function getReservationList(params) {
  return request({
    url: '/api/reservations',
    method: 'get',
    params
  })
}

// 取消预约
export function cancelReservation(id, reason) {
  return request({
    url: `/api/reservations/${id}`,
    method: 'delete',
    params: { reason }
  })
}

// 获取我的预约列表
export function getMyReservations(params) {
  return request({
    url: '/api/reservations/my',
    method: 'get',
    params
  })
}

// 获取待审核预约列表
export function getPendingReservations(params) {
  return request({
    url: '/api/reservations/pending',
    method: 'get',
    params
  })
}

// 审核预约
export function approveReservation(id, data) {
  return request({
    url: `/api/reservations/${id}/approve`,
    method: 'put',
    data
  })
}

// 驳回预约
export function rejectReservation(id, data) {
  return request({
    url: `/api/reservations/${id}/reject`,
    method: 'put',
    data
  })
}

// 修改预约时间
export function modifyReservationTime(id, data) {
  return request({
    url: `/api/reservations/${id}/modify-time`,
    method: 'put',
    data
  })
}

// 强制取消预约（管理员）
export function forceCancelReservation(id, data) {
  return request({
    url: `/api/reservations/${id}/force-cancel`,
    method: 'put',
    data
  })
}

// 获取预约详情
export function getReservationById(id) {
  return request({
    url: `/api/reservations/${id}`,
    method: 'get'
  })
}

// 提交预约
export function submitReservation(data) {
  return request({
    url: '/api/reservations',
    method: 'post',
    data
  })
}

// 创建预约（别名）
export function createReservation(data) {
  return submitReservation(data)
}

// 获取可用资源列表
export function getAvailableResources(resourceType, startTime, endTime) {
  return request({
    url: '/api/reservations/available',
    method: 'get',
    params: { resourceType, startTime, endTime }
  })
}

// 获取可用场地列表
export function getAvailableLabRooms() {
  return request({
    url: '/api/lab-rooms/available',
    method: 'get'
  })
}

// 获取可用设备列表
export function getAvailableEquipment() {
  return request({
    url: '/api/equipment/available',
    method: 'get'
  })
}

// 获取可用耗材列表
export function getAvailableConsumables() {
  return request({
    url: '/api/consumables/available',
    method: 'get'
  })
}