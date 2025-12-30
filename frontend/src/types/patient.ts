export interface Patient {
  id: number
  patientId: string
  name: string
  identityId: string
  phone: string
  gender: 'M' | 'F'
  birthDate: string
}

export interface Appointment {
  id: number
  appointmentNo: string
  patientName: string
  patientId: string
  doctorName: string
  doctorId: string
  departmentName: string
  appointmentTime: string
  status: '已预约' | '已取消' | '已完成'
  createTime: string
}

