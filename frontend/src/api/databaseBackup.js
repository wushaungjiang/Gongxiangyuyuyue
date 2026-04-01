import request from '@/utils/request'

// 获取备份列表
export const getBackupList = (params) => {
  return request({
    url: '/api/database-backup/list',
    method: 'get',
    params
  })
}

// 创建备份
export const createBackup = (description) => {
  return request({
    url: '/api/database-backup/create',
    method: 'post',
    data: { description }
  })
}

// 下载备份文件
export const downloadBackup = (id) => {
  return request({
    url: `/api/database-backup/download/${id}`,
    method: 'get',
    responseType: 'blob'
  })
}

// 删除备份
export const deleteBackup = (id) => {
  return request({
    url: `/api/database-backup/${id}`,
    method: 'delete'
  })
}

// 恢复数据库
export const restoreDatabase = (id) => {
  return request({
    url: `/api/database-backup/restore/${id}`,
    method: 'post'
  })
}

// 获取备份设置
export const getBackupSettings = () => {
  return request({
    url: '/api/database-backup/settings',
    method: 'get'
  })
}

// 更新备份设置
export const updateBackupSettings = (data) => {
  return request({
    url: '/api/database-backup/settings',
    method: 'put',
    data
  })
}
