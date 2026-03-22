import request from '@/utils/request'

// 获取超时提醒列表
export const getOvertimeReminders = (params) => {
  return request({
    url: '/api/overtime-reminder/list',
    method: 'get',
    params
  })
}

// 获取未读提醒数量
export const getUnreadReminderCount = () => {
  return request({
    url: '/api/overtime-reminder/unread-count',
    method: 'get'
  })
}

// 标记提醒为已读
export const markReminderAsRead = (id) => {
  return request({
    url: `/api/overtime-reminder/${id}/read`,
    method: 'put'
  })
}

// 批量标记为已读
export const markAllRemindersAsRead = () => {
  return request({
    url: '/api/overtime-reminder/read-all',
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