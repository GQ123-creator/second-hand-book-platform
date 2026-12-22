import request from './request'

export function getProfile() {
  return request.get('/api/user/profile')
}

export function updateProfile(data) {
  return request.put('/api/user/profile', data)
}

export function changePassword(data) {
  return request.put('/api/user/password', data)
}

// 管理员接口
export function getUserList(params) {
  return request.get('/api/user/list', { params })
}

export function auditUser(userId, action) {
  return request.put(`/api/user/audit/${userId}`, { action })
}

export function toggleUser(userId) {
  return request.put(`/api/user/toggle/${userId}`)
}

export function resetPassword(userId) {
  return request.put(`/api/user/reset-password/${userId}`)
}
