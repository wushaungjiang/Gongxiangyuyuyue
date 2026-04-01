import request from '@/utils/request'

// 获取超时提醒列表
export const getOvertimeReminders = (params) => {
  return request({
    url: '/api/overtime-reminder/list',
    method: 'get',
    params
  })
}

// 获取所有提醒（分页）
export const getAllReminders = (userId) => {
  return request({
    url: `/api/overtime-reminder/user/${userId}`,
    method: 'get'
  })
}

// 获取未读提醒
export const getUnreadReminders = (userId) => {
  return request({
    url: `/api/overtime-reminder/user/${userId}/unread`,
    method: 'get'
  })
}

// 获取未读提醒数量
export const getUnreadCount = (userId) => {
  return request({
    url: `/api/overtime-reminder/user/${userId}/unread-count`,
    method: 'get'
  })
}

// 标记提醒为已读
export const markAsRead = (id) => {
  return request({
    url: `/api/overtime-reminder/${id}/read`,
    method: 'put'
  })
}

// 批量标记为已读
export const markAllAsRead = (userId) => {
  return request({
    url: `/api/overtime-reminder/user/${userId}/read-all`,
    method: 'put'
  })
}

// 删除提醒
export const deleteReminder = (id) => {
  return request({
    url: `/api/overtime-reminder/${id}`,
    method: 'delete'
  })
}