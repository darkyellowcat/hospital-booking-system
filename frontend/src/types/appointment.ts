import type { Appointment } from './patient'

export interface CreateAppointmentRequest {
  doctorId: number
  scheduleId: number
  appointmentTime: string
}

export type { Appointment }

