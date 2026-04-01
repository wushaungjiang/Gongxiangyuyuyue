import request from '@/utils/request'

/**
 * 通知相关 API
 */

// 发送测试通知
export function sendTest() {
  return request({
    url: '/api/notification/test',
    method: 'post'
  })
}

// 获取用户的通知偏好设置
export function getUserNotificationPreference() {
  return request({
    url: '/api/notification/preference',
    method: 'get'
  })
}

// 更新用户的通知偏好设置
export function updateUserNotificationPreference(data) {
  return request({
    url: '/api/notification/preference',
    method: 'put',
    data
  })
}

// 获取通知日志列表
export function getNotificationLogs(params) {
  return request({
    url: '/api/notification/logs',
    method: 'get',
    params
  })
}

// 标记通知为已读
export function markNotificationAsRead(id) {
  return request({
    url: `/api/notification/${id}/read`,
    method: 'put'
  })
}

// 批量标记通知为已读
export function markNotificationsAsRead(ids) {
  return request({
    url: '/api/notification/read-batch',
    method: 'put',
    data: { ids }
  })
}

// 获取未读通知数量
export function getUnreadCount() {
  return request({
    url: '/api/notification/unread-count',
    method: 'get'
  })
}

// 获取我的通知列表
export function getMyNotifications(params) {
  return request({
    url: '/api/notification/my-notifications',
    method: 'get',
    params
  })
}
