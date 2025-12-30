import api from './request'
import type { ApiResponse } from '@/types/auth'
import type { Patient, Appointment } from '@/types/patient'

export const getPatientInfo = (): Promise<ApiResponse<Patient>> => {
  return api.get('/patient/info')
}

export const updatePatientInfo = (data: Partial<Patient>): Promise<ApiResponse<void>> => {
  return api.put('/patient/info', data)
}

export const deletePatient = (): Promise<ApiResponse<void>> => {
  return api.delete('/patient/delete')
}

export const getMyAppointments = (): Promise<ApiResponse<Appointment[]>> => {
  return api.get('/patient/appointments')
}

