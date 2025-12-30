import api from './request'
import type { ApiResponse } from '@/types/auth'
import type { Appointment, CreateAppointmentRequest } from '@/types/appointment'

export const createAppointment = (data: CreateAppointmentRequest): Promise<ApiResponse<void>> => {
  return api.post('/appointment/create', data)
}

export const cancelAppointment = (appointmentId: number): Promise<ApiResponse<void>> => {
  return api.post(`/appointment/cancel/${appointmentId}`)
}

export const getMyAppointments = (): Promise<ApiResponse<Appointment[]>> => {
  return api.get('/appointment/my')
}

export const completeAppointment = (appointmentId: number): Promise<ApiResponse<void>> => {
  return api.post(`/appointment/complete/${appointmentId}`)
}

