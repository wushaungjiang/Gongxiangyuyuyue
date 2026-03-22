import request from '@/utils/request'

/**
 * 批量导入学生
 */
export function importStudents(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/api/users/import/students',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 批量导入教师
 */
export function importTeachers(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/api/users/import/teachers',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 下载导入模板
 */
export function downloadTemplate(type) {
  return request({
    url: `/api/users/import/template/${type}`,
    method: 'get',
    responseType: 'blob'
  })
}