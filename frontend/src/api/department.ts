import api from './request'
import type { ApiResponse } from '@/types/auth'
import type { Department } from '@/types/department'

export const getAllDepartments = (): Promise<ApiResponse<Department[]>> => {
  return api.get('/department/list')
}

