import api from './request'
import type { ApiResponse } from '@/types/auth'
import type { Doctor } from '@/types/doctor'

export const getAllDoctors = (): Promise<ApiResponse<Doctor[]>> => {
  return api.get('/doctor/list')
}

export const getDoctorsByDepartment = (departmentId: number): Promise<ApiResponse<Doctor[]>> => {
  return api.get(`/doctor/list/${departmentId}`)
}

export const getMyDoctorInfo = (): Promise<ApiResponse<Doctor>> => {
  return api.get('/doctor/my')
}

export const updateMyDoctorInfo = (doctor: Partial<Doctor>): Promise<ApiResponse<void>> => {
  return api.put('/doctor/my', doctor)
}

