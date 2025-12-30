import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login } from '@/api/auth'
import { ElMessage } from 'element-plus'
import router from '@/router'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(null)
  const menus = ref([])

  const setToken = (newToken) => {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  const setUserInfo = (info) => {
    userInfo.value = info
  }

  const setMenus = (menuList) => {
    menus.value = menuList
  }

  const loginAction = async (loginForm) => {
    try {
      const res = await login(loginForm)
      setToken(res.data.token)
      setUserInfo(res.data.userInfo)
      setMenus(res.data.menus)
      ElMessage.success('登录成功')
      router.push('/')
    } catch (error) {
      ElMessage.error(error.message || '登录失败')
      throw error
    }
  }

  const logout = () => {
    token.value = ''
    userInfo.value = null
    menus.value = []
    localStorage.removeItem('token')
    router.push('/login')
  }

  return {
    token,
    userInfo,
    menus,
    setToken,
    setUserInfo,
    setMenus,
    loginAction,
    logout
  }
})


