export interface Doctor {
  id: number
  doctorId: string
  name: string
  departmentId?: number
  departmentName?: string
  specialty: string
  password?: string
  isAdmin?: number
  createTime?: string
  updateTime?: string
  deleted?: number
}

