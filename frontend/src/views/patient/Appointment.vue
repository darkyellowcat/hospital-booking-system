<template>
  <v-container>
    <v-row>
      <v-col cols="12">
        <v-card>
          <v-card-title class="text-h5">预约挂号</v-card-title>
          <v-card-text>
            <!-- 步骤指示器 -->
            <v-stepper v-model="currentStep" class="mb-6" elevation="0">
              <v-stepper-header>
                <v-stepper-item
                  :complete="currentStep > 1"
                  step="1"
                  title="选择科室"
                ></v-stepper-item>
                <v-divider></v-divider>
                <v-stepper-item
                  :complete="currentStep > 2"
                  :disabled="currentStep < 2"
                  step="2"
                  title="选择医生"
                ></v-stepper-item>
                <v-divider></v-divider>
                <v-stepper-item
                  :disabled="currentStep < 3"
                  step="3"
                  title="选择时间段"
                ></v-stepper-item>
              </v-stepper-header>
            </v-stepper>

            <!-- 步骤1: 选择科室 -->
            <div v-if="currentStep === 1">
              <v-card-title class="text-h6 mb-4">请选择科室</v-card-title>
              <v-row>
                <v-col
                  v-for="dept in departments"
                  :key="dept.id"
                  cols="12"
                  sm="6"
                  md="4"
                  lg="3"
                >
                  <v-card
                    @click="selectDepartment(dept.id)"
                    :class="{ 'border-primary': selectedDepartmentId === dept.id }"
                    class="cursor-pointer"
                    hover
                    elevation="2"
                  >
                    <v-card-text class="text-center pa-4">
                      <v-icon size="48" color="primary" class="mb-2">mdi-hospital-building</v-icon>
                      <div class="text-h6">{{ dept.departmentName }}</div>
                      <div class="text-caption text-grey mt-1">{{ dept.description }}</div>
                    </v-card-text>
                  </v-card>
                </v-col>
              </v-row>
            </div>

            <!-- 步骤2: 选择医生 -->
            <div v-if="currentStep === 2">
              <v-card-title class="text-h6 mb-4">
                <v-btn icon @click="currentStep = 1" class="mr-2">
                  <v-icon>mdi-arrow-left</v-icon>
                </v-btn>
                选择医生 - {{ selectedDepartmentName }}
              </v-card-title>
              <v-row v-if="doctors.length > 0">
                <v-col
                  v-for="doctor in doctors"
                  :key="doctor.id"
                  cols="12"
                  sm="6"
                  md="4"
                >
                  <v-card
                    @click="selectDoctor(doctor.id)"
                    :class="{ 'border-primary': selectedDoctorId === doctor.id }"
                    class="cursor-pointer"
                    hover
                    elevation="2"
                  >
                    <v-card-text>
                      <div class="d-flex align-center">
                        <v-avatar color="primary" size="56" class="mr-4">
                          <v-icon color="white" size="32">mdi-account-doctor</v-icon>
                        </v-avatar>
                        <div>
                          <div class="text-h6">{{ doctor.name }}</div>
                          <div class="text-caption text-grey mt-1">{{ doctor.specialty || '暂无专长' }}</div>
                        </div>
                      </div>
                    </v-card-text>
                  </v-card>
                </v-col>
              </v-row>
              <div v-else class="text-center pa-8">
                <v-icon size="64" color="grey">mdi-account-off</v-icon>
                <div class="text-h6 mt-4 text-grey">该科室暂无医生</div>
              </div>
            </div>

            <!-- 步骤3: 选择时间段 -->
            <div v-if="currentStep === 3">
              <v-card-title class="text-h6 mb-4">
                <v-btn icon @click="currentStep = 2" class="mr-2">
                  <v-icon>mdi-arrow-left</v-icon>
                </v-btn>
                选择时间段 - {{ selectedDoctorName }}
              </v-card-title>
              <v-row v-if="schedules.length > 0">
                <v-col
                  v-for="schedule in schedules"
                  :key="schedule.id"
                  cols="12"
                  sm="6"
                  md="4"
                >
                  <v-card
                    @click="selectSchedule(schedule)"
                    :class="{ 'border-primary': selectedSchedule?.id === schedule.id }"
                    :disabled="schedule.availableSlots === 0"
                    class="cursor-pointer"
                    hover
                    elevation="2"
                  >
                    <v-card-text>
                      <div class="text-h6 mb-2">{{ formatSchedule(schedule) }}</div>
                      <div class="d-flex align-center justify-space-between">
                        <v-chip
                          :color="schedule.availableSlots > 0 ? 'success' : 'error'"
                          size="small"
                        >
                          {{ schedule.availableSlots > 0 ? `剩余 ${schedule.availableSlots} 个号源` : '已满' }}
                        </v-chip>
                      </div>
                    </v-card-text>
                  </v-card>
                </v-col>
              </v-row>
              <div v-else class="text-center pa-8">
                <v-icon size="64" color="grey">mdi-calendar-remove</v-icon>
                <div class="text-h6 mt-4 text-grey">该医生暂无可用时间段</div>
              </div>
            </div>

            <!-- 确认预约按钮 -->
            <div v-if="currentStep === 3 && selectedSchedule" class="mt-6 text-center">
              <v-btn
                color="primary"
                size="large"
                @click="createAppointment"
                :loading="loading"
                :disabled="!selectedSchedule || selectedSchedule.availableSlots === 0"
              >
                确认预约
              </v-btn>
            </div>
          </v-card-text>
        </v-card>
      </v-col>
    </v-row>
  </v-container>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { getAllDepartments } from '@/api/department'
import { getDoctorsByDepartment } from '@/api/doctor'
import { getAvailableSchedules } from '@/api/schedule'
import { createAppointment as createAppointmentApi } from '@/api/appointment'
import type { Department } from '@/types/department'
import type { Doctor } from '@/types/doctor'
import type { Schedule } from '@/types/schedule'
import dayjs from 'dayjs'

const currentStep = ref(1)
const departments = ref<Department[]>([])
const doctors = ref<Doctor[]>([])
const schedules = ref<Schedule[]>([])

const selectedDepartmentId = ref<number | null>(null)
const selectedDoctorId = ref<number | null>(null)
const selectedSchedule = ref<Schedule | null>(null)
const selectedDoctor = ref<Doctor | null>(null)

const loading = ref(false)

const selectedDepartmentName = computed(() => {
  const dept = departments.value.find(d => d.id === selectedDepartmentId.value)
  return dept?.departmentName || ''
})

const selectedDoctorName = computed(() => {
  return selectedDoctor.value?.name || ''
})

const loadDepartments = async () => {
  try {
    const response = await getAllDepartments()
    departments.value = response.data.data || []
  } catch (error) {
    console.error('加载科室失败', error)
  }
}

const selectDepartment = async (departmentId: number) => {
  selectedDepartmentId.value = departmentId
  selectedDoctorId.value = null
  selectedSchedule.value = null
  selectedDoctor.value = null
  doctors.value = []
  schedules.value = []
  currentStep.value = 2
  
  try {
    const response = await getDoctorsByDepartment(departmentId)
    doctors.value = response.data.data || []
  } catch (error) {
    console.error('加载医生失败', error)
    alert('加载医生失败，请稍后重试')
  }
}

const selectDoctor = async (doctorId: number) => {
  selectedDoctorId.value = doctorId
  selectedSchedule.value = null
  schedules.value = []
  currentStep.value = 3
  
  selectedDoctor.value = doctors.value.find(d => d.id === doctorId) || null
  
  try {
    console.log('开始加载医生ID ' + doctorId + ' 的可用排班...')
    const response = await getAvailableSchedules(doctorId)
    console.log('排班API响应:', response)
    console.log('排班数据:', response.data)
    
    if (response.data && response.data.data) {
      schedules.value = Array.isArray(response.data.data) ? response.data.data : []
      console.log('加载排班成功，共 ' + schedules.value.length + ' 条可用时间段')
      
      if (schedules.value.length === 0) {
        console.warn('该医生没有可用的时间段')
        alert('该医生暂无可用时间段，可能是：\n1. 排班日期已过期\n2. 所有时间段已满\n3. 尚未设置排班')
      }
    } else if (response.data && Array.isArray(response.data)) {
      schedules.value = response.data
      console.log('加载排班成功（直接数组），共 ' + schedules.value.length + ' 条')
    } else {
      console.warn('排班数据格式异常:', response.data)
      schedules.value = []
    }
  } catch (error: any) {
    console.error('加载排班失败', error)
    console.error('错误详情:', error.response)
    alert('加载排班失败: ' + (error.response?.data?.message || error.message || '未知错误'))
    schedules.value = []
  }
}

const selectSchedule = (schedule: Schedule) => {
  if (schedule.availableSlots > 0) {
    selectedSchedule.value = schedule
  }
}

const formatSchedule = (schedule: Schedule) => {
  const date = dayjs(schedule.scheduleDate).format('YYYY-MM-DD')
  return `${date} ${schedule.startTime} - ${schedule.endTime}`
}

const createAppointment = async () => {
  if (!selectedSchedule.value || !selectedDoctorId.value) {
    alert('请选择完整信息')
    return
  }
  
  loading.value = true
  try {
    // 格式化为 ISO 8601 格式：YYYY-MM-DDTHH:mm:ss
    // 后端需要 LocalDateTime 格式，使用 T 分隔符
    const scheduleDate = dayjs(selectedSchedule.value.scheduleDate).format('YYYY-MM-DD')
    const startTime = selectedSchedule.value.startTime
    // 确保时间格式是 HH:mm:ss，如果只有 HH:mm 则补充 :00
    const timeStr = startTime.length === 5 ? `${startTime}:00` : startTime
    const appointmentTime = `${scheduleDate}T${timeStr}`
    
    console.log('创建预约:', {
      doctorId: selectedDoctorId.value,
      scheduleId: selectedSchedule.value.id,
      appointmentTime: appointmentTime
    })
    
    await createAppointmentApi({
      doctorId: selectedDoctorId.value,
      scheduleId: selectedSchedule.value.id,
      appointmentTime
    })
    alert('预约成功！')
    // 重置状态，返回第一步
    currentStep.value = 1
    selectedDepartmentId.value = null
    selectedDoctorId.value = null
    selectedSchedule.value = null
    selectedDoctor.value = null
    doctors.value = []
    schedules.value = []
  } catch (error: any) {
    console.error('预约失败:', error)
    console.error('错误详情:', error.response)
    alert(error.response?.data?.message || error.message || '预约失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadDepartments()
})
</script>

<style scoped>
.cursor-pointer {
  cursor: pointer;
}

.border-primary {
  border: 2px solid rgb(var(--v-theme-primary));
}
</style>
