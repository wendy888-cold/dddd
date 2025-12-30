import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import router from '@/router'

const service = axios.create({
  baseURL: '/api',
  timeout: 30000
})

service.interceptors.request.use(
  config => {
    const userStore = useUserStore()
    if (userStore.token) {
      config.headers.Authorization = `Bearer ${userStore.token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

service.interceptors.response.use(
  async response => {
    // 如果是blob类型（文件下载），需要检查是否是错误响应
    if (response.config.responseType === 'blob') {
      // 检查响应类型，如果是JSON格式，说明是错误响应
      const contentType = response.headers['content-type'] || ''
      if (contentType.includes('application/json')) {
        // 将blob转换为文本，然后解析JSON
        try {
          const text = await response.data.text()
          const errorData = JSON.parse(text)
          ElMessage.error(errorData.message || '下载失败')
          return Promise.reject(new Error(errorData.message || '下载失败'))
        } catch (e) {
          ElMessage.error('下载失败')
          return Promise.reject(new Error('下载失败'))
        }
      }
      // 检查响应大小，如果太小可能是错误信息
      if (response.data.size < 100) {
        try {
          const text = await response.data.text()
          // 尝试解析JSON
          const errorData = JSON.parse(text)
          ElMessage.error(errorData.message || '下载失败')
          return Promise.reject(new Error(errorData.message || '下载失败'))
        } catch (e) {
          // 不是JSON，继续返回blob
        }
      }
      // 正常返回blob数据
      return response.data
    }
    
    const res = response.data
    if (res.code === 200) {
      return res
    } else {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
  },
  error => {
    if (error.response) {
      // 处理blob类型的错误响应
      if (error.config?.responseType === 'blob' && error.response.data instanceof Blob) {
        error.response.data.text().then(text => {
          try {
            const errorData = JSON.parse(text)
            ElMessage.error(errorData.message || '请求失败')
          } catch (e) {
            ElMessage.error('请求失败')
          }
        })
        return Promise.reject(error)
      }
      
      if (error.response.status === 401) {
        const userStore = useUserStore()
        userStore.logout()
        ElMessage.error('登录已过期，请重新登录')
        router.push('/login')
      } else {
        const errorMessage = error.response.data?.message || 
                           (typeof error.response.data === 'string' ? error.response.data : '请求失败')
        ElMessage.error(errorMessage)
      }
    } else {
      ElMessage.error('网络错误')
    }
    return Promise.reject(error)
  }
)

export default service


