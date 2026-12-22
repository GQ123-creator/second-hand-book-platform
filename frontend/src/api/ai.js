import axios from 'axios'

// Python AI服务地址
const AI_SERVICE_URL = 'http://localhost:8000/api'

// AI健康检查
export function checkAIHealth() {
  return axios.get(`${AI_SERVICE_URL}/health`)
    .then(res => ({ code: 200, data: res.data }))
    .catch(() => ({ code: 503, msg: 'AI服务未启动' }))
}

// 智能估价
export function estimatePrice(params) {
  return axios.post(`${AI_SERVICE_URL}/estimate_price`, params)
    .then(res => ({ code: 200, data: res.data }))
    .catch(err => ({ code: 500, msg: err.message || '估价失败' }))
}

// 获取AI分类类别
export function getAICategories() {
  return axios.get(`${AI_SERVICE_URL}/categories`)
    .then(res => ({ code: 200, data: res.data }))
    .catch(() => ({ code: 200, data: { categories: [] } }))
}
