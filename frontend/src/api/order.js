import request from './request'

export function createOrder(data) {
  return request.post('/api/order/create', data)
}

export function getMyBuyOrders(params) {
  return request.get('/api/order/my-buy', { params })
}

export function getMySellOrders(params) {
  return request.get('/api/order/my-sell', { params })
}

export function getMyAllOrders(params) {
  return request.get('/api/order/my-all', { params })
}

export function confirmOrder(id) {
  return request.put(`/api/order/confirm/${id}`)
}

export function completeOrder(id) {
  return request.put(`/api/order/complete/${id}`)
}

export function cancelOrder(id) {
  return request.put(`/api/order/cancel/${id}`)
}

export function getOrderUnreadCount() {
  return request.get('/api/order/unread-count')
}

// 管理员
export function getAdminOrders(params) {
  return request.get('/api/order/admin/list', { params })
}
