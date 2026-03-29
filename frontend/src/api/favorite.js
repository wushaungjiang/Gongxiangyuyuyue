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

// 取消收藏
export function removeFavorite(id) {
  return request({
    url: `/api/favorites/${id}`,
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
