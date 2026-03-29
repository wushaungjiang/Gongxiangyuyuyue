import request from '@/utils/request'

// 获取耗材预约列表
export function getConsumableReservationList(params) {
  return request({
    url: '/api/consumable-reservation',
    method: 'get',
    params
  })
}

// 创建耗材预约
export function createConsumableReservation(data) {
  return request({
    url: '/api/consumable-reservation',
    method: 'post',
    data
  })
}

// 获取耗材预约详情
export function getConsumableReservationById(id) {
  return request({
    url: `/api/consumable-reservation/${id}`,
    method: 'get'
  })
}

// 取消耗材预约
export function cancelConsumableReservation(id, data) {
  return request({
    url: `/api/consumable-reservation/${id}/cancel`,
    method: 'put',
    data
  })
}

// 审批通过耗材预约
export function approveConsumableReservation(id) {
  return request({
    url: `/api/consumable-reservation/${id}/approve`,
    method: 'put'
  })
}

// 驳回耗材预约
export function rejectConsumableReservation(id, data) {
  return request({
    url: `/api/consumable-reservation/${id}/reject`,
    method: 'put',
    data
  })
}

// 获取我的耗材预约
export function getMyConsumableReservations(params) {
  return request({
    url: '/api/consumable-reservation/my',
    method: 'get',
    params
  })
}

// 确认领用
export function confirmPickup(id) {
  return request({
    url: `/consumable-reservation/${id}/pickup`,
    method: 'put'
  })
}