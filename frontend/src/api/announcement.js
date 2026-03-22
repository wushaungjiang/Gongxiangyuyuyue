import request from '@/utils/request'

// 获取公告列表
export function getAnnouncementList(params) {
  return request({
    url: '/api/announcements/search',
    method: 'get',
    params
  })
}

// 获取公告详情
export function getAnnouncementDetail(id) {
  return request({
    url: `/api/announcements/${id}`,
    method: 'get'
  })
}

// 创建公告
export function createAnnouncement(data) {
  return request({
    url: '/api/announcements',
    method: 'post',
    data
  })
}

// 更新公告
export function updateAnnouncement(id, data) {
  return request({
    url: `/api/announcements/${id}`,
    method: 'put',
    data
  })
}

// 删除公告
export function deleteAnnouncement(id) {
  return request({
    url: `/api/announcements/${id}`,
    method: 'delete'
  })
}

// 发布公告
export function publishAnnouncement(id) {
  return request({
    url: `/api/announcements/${id}/publish`,
    method: 'post'
  })
}

// 撤回公告
export function revokeAnnouncement(id) {
  return request({
    url: `/api/announcements/${id}/unpublish`,
    method: 'post'
  })
}

// 取消发布公告
export function unpublishAnnouncement(id) {
  return request({
    url: `/api/announcements/${id}/unpublish`,
    method: 'post'
  })
}

// 置顶公告
export function pinAnnouncement(id) {
  return request({
    url: `/api/announcements/${id}/top`,
    method: 'post',
    params: { isTop: true }
  })
}

// 取消置顶
export function unpinAnnouncement(id) {
  return request({
    url: `/api/announcements/${id}/top`,
    method: 'post',
    params: { isTop: false }
  })
}

// 获取已发布公告列表（用户端）
export function getPublishedAnnouncements(params) {
  return request({
    url: '/api/announcements/published',
    method: 'get',
    params
  })
}

// 获取最新公告
export function getLatestAnnouncements(limit = 5) {
  return request({
    url: '/api/announcements/active',
    method: 'get'
  })
}