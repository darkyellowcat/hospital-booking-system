import api from './request'
import type { LoginRequest, RegisterRequest, ApiResponse } from '@/types/auth'

export const login = (data: LoginRequest): Promise<ApiResponse<LoginResponse>> => {
  return api.post('/auth/login', data)
}

export const register = (data: RegisterRequest): Promise<ApiResponse<void>> => {
  return api.post('/auth/register', data)
}

interface LoginResponse {
  token: string
  userId: number
  username: string
  userType: string
  name?: string
}

