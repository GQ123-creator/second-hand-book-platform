import axios from 'axios'

const request = axios.create({
  baseURL: '',
  timeout: 10000
})

// 登录态失效：清除本地会话并跳转登录页
function clearSession() {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
  window.location.href = '/login'
}

// 请求拦截器：自动添加 Token
request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

// 响应拦截器：统一处理错误
request.interceptors.response.use(
  (response) => {
    const res = response.data

    // 后端统一返回 HTTP 200，通过 code 字段区分业务成功/失败
    if (res.code !== 200) {
      if (res.code === 401) clearSession()
      return Promise.reject(res)
    }

    return res
  },
  (error) => {
    // HTTP 非 200 的错误（如网络断开、CORS 等）
    if (error.response) {
      if (error.response.status === 401) clearSession()
      return Promise.reject(error.response.data || { msg: '请求失败' })
    }
    return Promise.reject({ msg: '网络连接失败' })
  }
)

export default request
