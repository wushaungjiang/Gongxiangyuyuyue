import request from '@/utils/request'

// 查询设备列表（分页）
export function listEquipment(params) {
  return request({
    url: '/api/equipment',
    method: 'get',
    params
  })
}

// 别名：兼容旧代码
export const getEquipmentList = listEquipment

// 获取可用设备列表（分页）
export function getAvailableEquipmentPage(params) {
  return request({
    url: '/api/equipment/available/paged',
    method: 'get',
    params
  })
}

// 获取单个设备信息
export function getEquipment(id) {
  return request({
    url: `/api/equipment/${id}`,
    method: 'get'
  })
}

// 新增设备
export function addEquipment(data) {
  return request({
    url: '/api/equipment',
    method: 'post',
    data
  })
}

// 新增设备（兼容别名）
export function createEquipment(data) {
  return request({
    url: '/api/equipment',
    method: 'post',
    data
  })
}

// 修改设备
export function updateEquipment(id, data) {
  return request({
    url: `/api/equipment/${id}`,
    method: 'put',
    data
  })
}

// 删除设备
export function deleteEquipment(id) {
  return request({
    url: `/api/equipment/${id}`,
    method: 'delete'
  })
}

// 更新设备状态
export function updateEquipmentStatus(id, status) {
  return request({
    url: `/api/equipment/${id}/status`,
    method: 'put',
    params: { status }
  })
}

// 导出 Excel
export function exportEquipmentExcel(params) {
  return request({
    url: '/api/equipment/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

/**
 * 上传设备图片
 * @param {number} id 设备ID
 * @param {File} file 图片文件
 * @returns {Promise}
 */
export function uploadImage(id, file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: `/api/equipment/${id}/image`,
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}