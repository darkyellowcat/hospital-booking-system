import api from './request'
import type { ApiResponse } from '@/types/auth'
import type { Appointment } from '@/types/appointment'

export const importDoctorsAndSchedules = (file: File): Promise<ApiResponse<void>> => {
  const formData = new FormData()
  formData.append('file', file)
  
  console.log('FormData 内容:', {
    hasFile: formData.has('file'),
    fileName: file.name,
    fileSize: file.size,
    fileType: file.type
  })
  
  // 不设置 Content-Type，让拦截器自动处理（删除默认的 application/json，让浏览器设置 multipart/form-data）
  return api.post('/admin/import', formData)
}

export const exportAppointments = async (params?: {
  appointmentNo?: string
  patientName?: string
  doctorName?: string
  status?: string
  startDate?: string
  endDate?: string
}): Promise<Blob> => {
  const response = await api.get('/admin/export/appointments', {
    params: params || {},
    responseType: 'blob'
  })
  return response.data
}

export const generateMonthlyReport = async (year: number, month: number): Promise<Blob> => {
  const response = await api.get(`/admin/report/monthly?year=${year}&month=${month}`, {
    responseType: 'blob'
  })
  return response.data
}

export const getAllAppointments = (): Promise<ApiResponse<Appointment[]>> => {
  return api.get('/admin/appointments')
}

