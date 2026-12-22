import request from './request'

export function getBookMessages(bookId, params) {
  return request.get(`/api/message/book/${bookId}`, { params })
}

export function addMessage(data) {
  return request.post('/api/message/add', data)
}

export function replyMessage(id, data) {
  return request.put(`/api/message/reply/${id}`, data)
}

export function getMyMessages(params) {
  return request.get('/api/message/my', { params })
}

export function getSellerPendingMessages() {
  return request.get('/api/message/seller/pending')
}

export function getSellerAllMessages(params) {
  return request.get('/api/message/seller/all', { params })
}

export function getUnreadCount() {
  return request.get('/api/message/unread-count')
}

export function markMessagesRead() {
  return request.put('/api/message/mark-read')
}

// 管理员
export function getAdminMessages(params) {
  return request.get('/api/message/admin/list', { params })
}

export function adminDeleteMessage(id) {
  return request.delete(`/api/message/admin/delete/${id}`)
}
