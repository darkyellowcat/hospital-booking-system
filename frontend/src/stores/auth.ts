import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login, register } from '@/api/auth'
import type { LoginRequest, RegisterRequest } from '@/types/auth'

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string | null>(localStorage.getItem('token'))
  const userId = ref<number | null>(localStorage.getItem('userId') ? Number(localStorage.getItem('userId')) : null)
  const username = ref<string | null>(localStorage.getItem('username'))
  const userType = ref<string | null>(localStorage.getItem('userType'))
  const name = ref<string | null>(localStorage.getItem('name'))

  const isAuthenticated = computed(() => !!token.value)

  const setAuth = (authData: { token: string; userId: number; username: string; userType: string; name?: string }) => {
    token.value = authData.token
    userId.value = authData.userId
    username.value = authData.username
    userType.value = authData.userType
    name.value = authData.name || null

    localStorage.setItem('token', authData.token)
    localStorage.setItem('userId', authData.userId.toString())
    localStorage.setItem('username', authData.username)
    localStorage.setItem('userType', authData.userType)
    if (authData.name) {
      localStorage.setItem('name', authData.name)
    } else {
      localStorage.removeItem('name')
    }
  }

  const logout = () => {
    token.value = null
    userId.value = null
    username.value = null
    userType.value = null
    name.value = null

    localStorage.removeItem('token')
    localStorage.removeItem('userId')
    localStorage.removeItem('username')
    localStorage.removeItem('userType')
    localStorage.removeItem('name')
  }

  const handleLogin = async (loginData: LoginRequest) => {
    const response = await login(loginData)
    setAuth({
      token: response.data.data.token,
      userId: response.data.data.userId,
      username: response.data.data.username,
      userType: response.data.data.userType,
      name: response.data.data.name
    })
    return response
  }

  const handleRegister = async (registerData: RegisterRequest) => {
    const response = await register(registerData)
    return response
  }

  return {
    token,
    userId,
    username,
    userType,
    name,
    isAuthenticated,
    setAuth,
    logout,
    handleLogin,
    handleRegister
  }
})

