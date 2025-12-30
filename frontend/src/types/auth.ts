export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

export interface LoginRequest {
  username: string
  password: string
  userType: 'patient' | 'doctor'
}

export interface RegisterRequest {
  patientId: string
  name: string
  password: string
  identityId: string
  phone: string
  gender: 'M' | 'F'
  birthDate: string
}

