import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useUserStore = defineStore('user', () => {
  // 从本地恢复登录状态，刷新页面后仍可保持会话
  const savedUser = localStorage.getItem('userInfo')
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(savedUser ? JSON.parse(savedUser) : null)

  const isVip = computed(() => userInfo.value?.isMember || userInfo.value?.isVip || false)
  const isLoggedIn = computed(() => Boolean(token.value && userInfo.value))
  const isAdmin = computed(() => userInfo.value?.role === 'ADMIN')

  function setAuth(auth) {
    token.value = auth.token
    userInfo.value = auth.user
    localStorage.setItem('token', auth.token)
    localStorage.setItem('userInfo', JSON.stringify(auth.user))
  }

  function login(user) {
    userInfo.value = { ...userInfo.value, ...user }
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
  }

  function register(user) {
    userInfo.value = { ...userInfo.value, ...user }
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  // 更新个人信息（比如在个人资料页调用）
  function updateProfile(profile) {
    userInfo.value = { ...userInfo.value, ...profile }
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
  }

  return { token, userInfo, isVip, isLoggedIn, isAdmin, setAuth, login, register, logout, updateProfile }
})
