import axios from 'axios'
import type { AxiosResponse } from 'axios'
import { ElMessage } from 'element-plus'
import type { Result } from '@/types'

const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

request.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers['token'] = token
  }
  return config
})

request.interceptors.response.use(
  (res: AxiosResponse) => {
    const data = res.data as Result<any>
    if (data.code === 0) {
      ElMessage.error(data.msg || '请求失败')
      if (res.status === 401 || (data.msg && data.msg.includes('token'))) {
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        window.location.href = '/#/login'
      }
      return Promise.reject(new Error(data.msg || '请求失败'))
    }
    return res.data as any
  },
  err => {
    ElMessage.error(err.message || '网络错误')
    return Promise.reject(err)
  }
)

export default request