import request from '@/utils/request'

// 获取个人资料
export function getProfile() {
  return request({
    url: '/api/users/info',
    method: 'get'
  })
}

// 更新个人资料
export function updateProfile(data) {
  return request({
    url: '/api/users/info',
    method: 'put',
    data
  })
}

// 修改密码
export function updatePassword(data) {
  return request({
    url: '/api/users/password/change',
    method: 'put',
    data
  })
}

// 提交实名认证
export function submitVerify(data) {
  return request({
    url: '/api/users/real-name-auth',
    method: 'post',
    data
  })
}

// 上传头像
export function uploadAvatar(data) {
  return request({
    url: '/api/users/avatar',
    method: 'post',
    data
  })
}