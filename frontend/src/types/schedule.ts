export interface Schedule {
  id: number
  doctorId: number
  doctorName: string
  departmentName: string
  scheduleDate: string
  startTime: string
  endTime: string
  maxAppointments: number
  currentAppointments: number
  availableSlots: number
}

