import request from './request'

// 前台
export function getBookList(params) {
  return request.get('/api/book/list', { params })
}

export function getBookDetail(id) {
  return request.get(`/api/book/detail/${id}`)
}

// 卖家
export function publishBook(data) {
  return request.post('/api/book/publish', data)
}

export function getMyBooks(params) {
  return request.get('/api/book/my', { params })
}

export function updateBook(id, data) {
  return request.put(`/api/book/update/${id}`, data)
}

export function toggleBook(id) {
  return request.put(`/api/book/toggle/${id}`)
}

export function deleteBook(id) {
  return request.delete(`/api/book/delete/${id}`)
}

// 管理员
export function getAdminBooks(params) {
  return request.get('/api/book/admin/list', { params })
}

export function auditBook(id, action) {
  return request.put(`/api/book/admin/audit/${id}`, { action })
}

export function adminDeleteBook(id) {
  return request.delete(`/api/book/admin/delete/${id}`)
}

export function getBookStats() {
  return request.get('/api/book/admin/stats')
}
