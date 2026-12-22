import request from './request'

export function getCategoryList() {
  return request.get('/api/category/list')
}

export function addCategory(data) {
  return request.post('/api/category/add', data)
}

export function updateCategory(id, data) {
  return request.put(`/api/category/update/${id}`, data)
}

export function deleteCategory(id) {
  return request.delete(`/api/category/delete/${id}`)
}
