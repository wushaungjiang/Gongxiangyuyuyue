import request from '@/utils/request'

// 实验室使用登记
export function getLabUsageList(params) {
  return request({
    url: '/api/usage-manage/lab-usage',
    method: 'get',
    params
  })
}

export function createLabUsage(data) {
  return request({
    url: '/api/usage-manage/lab-usage',
    method: 'post',
    data
  })
}

export function updateLabUsage(id, data) {
  return request({
    url: `/api/usage-manage/lab-usage/${id}`,
    method: 'put',
    data
  })
}

export function deleteLabUsage(id) {
  return request({
    url: `/api/usage-manage/lab-usage/${id}`,
    method: 'delete'
  })
}

// 设备损耗上报
export function getEquipmentDamageList(params) {
  return request({
    url: '/api/usage-manage/equipment-damage',
    method: 'get',
    params
  })
}

export function createEquipmentDamage(data) {
  return request({
    url: '/api/usage-manage/equipment-damage',
    method: 'post',
    data
  })
}

export function updateEquipmentDamage(id, data) {
  return request({
    url: `/api/usage-manage/equipment-damage/${id}`,
    method: 'put',
    data
  })
}

export function deleteEquipmentDamage(id) {
  return request({
    url: `/api/usage-manage/equipment-damage/${id}`,
    method: 'delete'
  })
}

// 耗材领用登记
export function getConsumablePickupList(params) {
  return request({
    url: '/api/usage-manage/consumable-pickup',
    method: 'get',
    params
  })
}

export function createConsumablePickup(data) {
  return request({
    url: '/api/usage-manage/consumable-pickup',
    method: 'post',
    data
  })
}

export function approveConsumablePickup(data) {
  return request({
    url: '/api/usage-manage/consumable-pickup/approve',
    method: 'post',
    data
  })
}

export function collectConsumablePickup(id) {
  return request({
    url: `/api/usage-manage/consumable-pickup/${id}/collect`,
    method: 'post'
  })
}

export function deleteConsumablePickup(id) {
  return request({
    url: `/api/usage-manage/consumable-pickup/${id}`,
    method: 'delete'
  })
}

// 使用记录归档
export function getUsageArchiveList(params) {
  return request({
    url: '/api/usage-manage/usage-archive',
    method: 'get',
    params
  })
}

export function createUsageArchive(data) {
  return request({
    url: '/api/usage-manage/usage-archive',
    method: 'post',
    data
  })
}

export function exportUsageArchive(id) {
  return request({
    url: `/api/usage-manage/usage-archive/${id}/export`,
    method: 'get',
    responseType: 'blob'
  })
}