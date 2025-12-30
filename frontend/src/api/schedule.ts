import api from './request'
import type { ApiResponse } from '@/types/auth'
import type { Schedule } from '@/types/schedule'

export const getSchedulesByDoctor = (doctorId: number): Promise<ApiResponse<Schedule[]>> => {
  return api.get(`/schedule/doctor/${doctorId}`)
}

export const getAvailableSchedules = (doctorId: number): Promise<ApiResponse<Schedule[]>> => {
  return api.get(`/schedule/available/${doctorId}`)
}

