import request from '@/utils/request'

// 收藏/取消收藏资源
export function toggleFavorite(resourceType, resourceId) {
  return request({
    url: '/api/favorites/toggle',
    method: 'post',
    data: { resourceType, resourceId }
  })
}

// 获取用户的收藏列表
export function getUserFavorites(params) {
  return request({
    url: '/api/favorites',
    method: 'get',
    params
  })
}

// 获取收藏列表（分页）
export function listFavorites(resourceType, pageNum, pageSize) {
  return request({
    url: '/api/favorites/list',
    method: 'get',
    params: { resourceType, pageNum, pageSize }
  })
}

// 取消收藏
export function removeFavorite(resourceType, resourceId) {
  return request({
    url: `/api/favorites/${resourceType}/${resourceId}`,
    method: 'delete'
  })
}

// 检查是否已收藏
export function isFavorited(resourceType, resourceId) {
  return request({
    url: '/api/favorites/check',
    method: 'get',
    params: { resourceType, resourceId }
  })
}
