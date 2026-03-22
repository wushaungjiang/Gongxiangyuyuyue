import request from '@/utils/request'

// 获取提醒列表
export function getReminderList(params) {
  return request({
    url: '/api/overtime-reminder',
    method: 'get',
    params
  })
}

// 获取未读提醒数量
export function getUnreadCount() {
  return request({
    url: '/api/overtime-reminder/unread-count',
    method: 'get'
  })
}

// 标记提醒为已读
export function markAsRead(id) {
  return request({
    url: `/api/overtime-reminder/${id}/read`,
    method: 'put'
  })
}

// 批量标记为已读
export function batchMarkAsRead(ids) {
  return request({
    url: '/api/overtime-reminder/batch-read',
    method: 'put',
    data: ids
  })
}

// 标记所有为已读
export function markAllAsRead() {
  return request({
    url: '/api/overtime-reminder/all-read',
    method: 'put'
  })
}

// 删除提醒
export function deleteReminder(id) {
  return request({
    url: `/api/overtime-reminder/${id}`,
    method: 'delete'
  })
}

// 清空所有提醒
export function clearAllReminders() {
  return request({
    url: '/api/overtime-reminder/clear',
    method: 'delete'
  })
}