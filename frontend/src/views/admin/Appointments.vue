<template>
  <v-container>
    <v-row>
      <v-col cols="12">
        <v-card>
          <v-card-title>
            <span>预约管理</span>
            <v-spacer></v-spacer>
            <v-tooltip text="刷新数据" location="bottom">
              <template v-slot:activator="{ props }">
                <v-btn
                  v-bind="props"
                  icon
                  variant="text"
                  color="primary"
                  @click="loadAppointments"
                  :loading="loading"
                  class="refresh-btn"
                >
                  <v-icon :class="{ 'rotate-animation': loading }">mdi-refresh</v-icon>
                </v-btn>
              </template>
            </v-tooltip>
          </v-card-title>
          <v-card-text>
            <!-- 查询条件 -->
            <v-row class="mb-4">
              <v-col cols="12" md="3">
                <v-text-field
                  v-model="searchQuery.appointmentNo"
                  label="预约号"
                  clearable
                  dense
                  prepend-inner-icon="mdi-magnify"
                ></v-text-field>
              </v-col>
              <v-col cols="12" md="3">
                <v-text-field
                  v-model="searchQuery.patientName"
                  label="患者姓名"
                  clearable
                  dense
                  prepend-inner-icon="mdi-magnify"
                ></v-text-field>
              </v-col>
              <v-col cols="12" md="3">
                <v-text-field
                  v-model="searchQuery.doctorName"
                  label="医生姓名"
                  clearable
                  dense
                  prepend-inner-icon="mdi-magnify"
                ></v-text-field>
              </v-col>
              <v-col cols="12" md="3">
                <v-select
                  v-model="searchQuery.status"
                  :items="statusOptions"
                  label="状态"
                  clearable
                  dense
                ></v-select>
              </v-col>
            </v-row>
            
            <v-row class="mb-4">
              <v-col cols="12" md="3">
                <v-text-field
                  v-model="searchQuery.startDate"
                  label="开始日期"
                  type="date"
                  dense
                  clearable
                ></v-text-field>
              </v-col>
              <v-col cols="12" md="3">
                <v-text-field
                  v-model="searchQuery.endDate"
                  label="结束日期"
                  type="date"
                  dense
                  clearable
                ></v-text-field>
              </v-col>
              <v-col cols="12" md="6" class="d-flex align-center">
                <v-btn color="primary" @click="handleSearch" class="mr-2">查询</v-btn>
                <v-btn color="grey" @click="handleReset" class="mr-2">重置</v-btn>
                <v-btn color="success" @click="handleExportAppointments" class="mr-2">导出Excel</v-btn>
              </v-col>
            </v-row>
            
            <!-- 月度报告生成（仅管理员可见） -->
            <v-row v-if="isAdmin" class="mb-4">
              <v-col cols="12" md="3">
                <v-text-field
                  v-model="reportYear"
                  label="年份"
                  type="number"
                  dense
                ></v-text-field>
              </v-col>
              <v-col cols="12" md="3">
                <v-text-field
                  v-model="reportMonth"
                  label="月份"
                  type="number"
                  dense
                ></v-text-field>
              </v-col>
              <v-col cols="12" md="6" class="d-flex align-center">
                <v-btn color="primary" @click="generateReport">生成月度报告PDF</v-btn>
              </v-col>
            </v-row>
            
            <!-- 预约记录表格 -->
            <div v-if="!loading && appointments.length === 0" class="text-center pa-8">
              <v-icon size="64" color="grey">mdi-calendar-remove</v-icon>
              <div class="text-h6 mt-4 text-grey">暂无预约记录</div>
              <div class="text-body-2 mt-2 text-grey">请先创建预约或检查数据库是否有数据</div>
            </div>
            <v-data-table
              v-else
              :headers="headers"
              :items="filteredAppointments"
              :loading="loading"
              :items-per-page="20"
              :items-per-page-options="[10, 20, 50, 100]"
              class="elevation-1"
            >
              <template v-slot:top>
                <div class="pa-2">
                  <span class="text-subtitle-1">共 {{ filteredAppointments.length }} 条预约记录</span>
                  <span v-if="appointments.length !== filteredAppointments.length" class="text-caption text-grey ml-2">
                    (已筛选，原始数据 {{ appointments.length }} 条)
                  </span>
                </div>
              </template>
              
              <template v-slot:item.appointmentNo="{ item }">
                <span class="font-weight-bold">{{ item.appointmentNo }}</span>
              </template>
              
              <template v-slot:item.patientName="{ item }">
                <div>
                  <div>{{ item.patientName }}</div>
                  <div class="text-caption text-grey">{{ item.patientId }}</div>
                </div>
              </template>
              
              <template v-slot:item.doctorName="{ item }">
                <div>
                  <div>{{ item.doctorName }}</div>
                  <div class="text-caption text-grey">{{ item.doctorId }}</div>
                </div>
              </template>
              
              <template v-slot:item.status="{ item }">
                <v-chip
                  :color="getStatusColor(item.status)"
                  size="small"
                  variant="flat"
                >{{ item.status }}</v-chip>
              </template>
              
              <template v-slot:item.appointmentTime="{ item }">
                {{ formatDateTime(item.appointmentTime) }}
              </template>
              
              <template v-slot:item.createTime="{ item }">
                {{ formatDateTime(item.createTime) }}
              </template>
              
              <template v-slot:item.actions="{ item }">
                <div class="d-flex justify-center">
                  <v-btn
                    v-if="item.status === '已预约' && (isAdmin || isDoctor)"
                    color="error"
                    size="small"
                    variant="text"
                    @click="handleCancelAppointment(item)"
                    class="mr-2"
                  >
                    取消
                  </v-btn>
                  <v-btn
                    v-if="item.status === '已预约' && (isAdmin || isDoctor)"
                    color="success"
                    size="small"
                    variant="text"
                    @click="handleCompleteAppointment(item)"
                  >
                    完成
                  </v-btn>
                  <span v-if="item.status !== '已预约' || (!isAdmin && !isDoctor)" class="text-caption text-grey">-</span>
                </div>
              </template>
            </v-data-table>
          </v-card-text>
        </v-card>
      </v-col>
    </v-row>
  </v-container>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { getAllAppointments, generateMonthlyReport } from '@/api/admin'
import { exportAppointments as exportAppointmentsApi } from '@/api/admin'
import { cancelAppointment, completeAppointment } from '@/api/appointment'
import type { Appointment } from '@/types/appointment'
import { useAuthStore } from '@/stores/auth'
import dayjs from 'dayjs'
import isSameOrAfter from 'dayjs/plugin/isSameOrAfter'
import isSameOrBefore from 'dayjs/plugin/isSameOrBefore'

dayjs.extend(isSameOrAfter)
dayjs.extend(isSameOrBefore)

const authStore = useAuthStore()
const isAdmin = computed(() => authStore.userType === 'admin')
const isDoctor = computed(() => authStore.userType === 'doctor')

const appointments = ref<Appointment[]>([])
const loading = ref(false)
const reportYear = ref(new Date().getFullYear())
const reportMonth = ref(new Date().getMonth() + 1)

const searchQuery = ref({
  appointmentNo: '',
  patientName: '',
  doctorName: '',
  status: '',
  startDate: '',
  endDate: ''
})

const statusOptions = [
  { title: '已预约', value: '已预约' },
  { title: '已取消', value: '已取消' },
  { title: '已完成', value: '已完成' }
]

const headers = [
  { title: '预约号', key: 'appointmentNo', align: 'start', width: '150px' },
  { title: '患者信息', key: 'patientName', align: 'start', width: '150px' },
  { title: '医生信息', key: 'doctorName', align: 'start', width: '150px' },
  { title: '科室', key: 'departmentName', align: 'start', width: '120px' },
  { title: '预约时间', key: 'appointmentTime', align: 'start', width: '180px' },
  { title: '状态', key: 'status', align: 'center', width: '100px' },
  { title: '创建时间', key: 'createTime', align: 'start', width: '180px' },
  { title: '操作', key: 'actions', align: 'center', width: '150px', sortable: false }
]

const formatDateTime = (dateTime: string | null | undefined) => {
  if (!dateTime) return '-'
  return dayjs(dateTime).format('YYYY-MM-DD HH:mm')
}

const getStatusColor = (status: string) => {
  switch (status) {
    case '已预约':
      return 'primary'
    case '已取消':
      return 'error'
    case '已完成':
      return 'success'
    default:
      return 'grey'
  }
}

// 过滤后的预约列表
const filteredAppointments = computed(() => {
  let result = [...appointments.value]
  
  // 按预约号过滤
  if (searchQuery.value.appointmentNo) {
    result = result.filter(item => 
      item.appointmentNo?.includes(searchQuery.value.appointmentNo)
    )
  }
  
  // 按患者姓名过滤
  if (searchQuery.value.patientName) {
    result = result.filter(item => 
      item.patientName?.includes(searchQuery.value.patientName)
    )
  }
  
  // 按医生姓名过滤
  if (searchQuery.value.doctorName) {
    result = result.filter(item => 
      item.doctorName?.includes(searchQuery.value.doctorName)
    )
  }
  
  // 按状态过滤
  if (searchQuery.value.status) {
    result = result.filter(item => item.status === searchQuery.value.status)
  }
  
  // 按日期范围过滤
  if (searchQuery.value.startDate) {
    const startDate = dayjs(searchQuery.value.startDate).startOf('day')
    result = result.filter(item => {
      if (!item.appointmentTime) return false
      const appointmentDate = dayjs(item.appointmentTime)
      if (!appointmentDate.isValid()) return false
      return appointmentDate.isSameOrAfter(startDate)
    })
  }
  
  if (searchQuery.value.endDate) {
    const endDate = dayjs(searchQuery.value.endDate).endOf('day')
    result = result.filter(item => {
      if (!item.appointmentTime) return false
      const appointmentDate = dayjs(item.appointmentTime)
      if (!appointmentDate.isValid()) return false
      return appointmentDate.isSameOrBefore(endDate)
    })
  }
  
  return result
})

const loadAppointments = async () => {
  loading.value = true
  try {
    console.log('开始加载预约记录...')
    const response = await getAllAppointments()
    console.log('API响应:', response)
    console.log('响应数据:', response.data)
    
    // 检查响应结构
    if (response.data && response.data.data) {
      appointments.value = Array.isArray(response.data.data) ? response.data.data : []
      console.log('加载预约记录成功:', appointments.value.length, '条')
      console.log('预约记录数据:', appointments.value)
    } else if (response.data && Array.isArray(response.data)) {
      // 如果响应直接是数组
      appointments.value = response.data
      console.log('加载预约记录成功（直接数组）:', appointments.value.length, '条')
    } else {
      console.warn('响应数据格式异常:', response.data)
      appointments.value = []
    }
    
    if (appointments.value.length === 0) {
      console.warn('没有预约记录')
    }
  } catch (error: any) {
    console.error('加载预约失败', error)
    console.error('错误详情:', error.response)
    alert('加载预约记录失败: ' + (error.response?.data?.message || error.message || '未知错误'))
    appointments.value = []
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  // 查询逻辑已在 computed 中实现
  console.log('执行查询:', searchQuery.value)
}

const handleReset = () => {
  searchQuery.value = {
    appointmentNo: '',
    patientName: '',
    doctorName: '',
    status: '',
    startDate: '',
    endDate: ''
  }
}

const handleExportAppointments = async () => {
  try {
    loading.value = true
    // 传递当前的查询条件
    const exportParams: {
      appointmentNo?: string
      patientName?: string
      doctorName?: string
      status?: string
      startDate?: string
      endDate?: string
    } = {}
    
    if (searchQuery.value.appointmentNo) {
      exportParams.appointmentNo = searchQuery.value.appointmentNo
    }
    if (searchQuery.value.patientName) {
      exportParams.patientName = searchQuery.value.patientName
    }
    if (searchQuery.value.doctorName) {
      exportParams.doctorName = searchQuery.value.doctorName
    }
    if (searchQuery.value.status) {
      exportParams.status = searchQuery.value.status
    }
    if (searchQuery.value.startDate) {
      exportParams.startDate = searchQuery.value.startDate
    }
    if (searchQuery.value.endDate) {
      exportParams.endDate = searchQuery.value.endDate
    }
    
    const blob = await exportAppointmentsApi(exportParams)
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    // 生成文件名，包含日期范围信息（如果有）
    let fileName = '预约记录'
    if (searchQuery.value.startDate && searchQuery.value.endDate) {
      fileName += `_${searchQuery.value.startDate}_${searchQuery.value.endDate}`
    } else if (searchQuery.value.startDate) {
      fileName += `_从${searchQuery.value.startDate}`
    } else if (searchQuery.value.endDate) {
      fileName += `_至${searchQuery.value.endDate}`
    }
    fileName += `_${dayjs().format('YYYYMMDD_HHmmss')}.xlsx`
    a.download = fileName
    a.click()
    window.URL.revokeObjectURL(url)
    alert('导出成功')
  } catch (error) {
    console.error('导出失败', error)
    alert('导出失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const generateReport = async () => {
  if (!reportYear.value || !reportMonth.value) {
    alert('请选择年份和月份')
    return
  }
  
  if (reportMonth.value < 1 || reportMonth.value > 12) {
    alert('月份必须在1-12之间')
    return
  }
  
  try {
    loading.value = true
    const blob = await generateMonthlyReport(reportYear.value, reportMonth.value)
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `月度统计报告_${reportYear.value}年${reportMonth.value}月.pdf`
    a.click()
    window.URL.revokeObjectURL(url)
    alert('报告生成成功')
  } catch (error) {
    console.error('生成报告失败', error)
    alert('生成报告失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const handleCancelAppointment = async (item: Appointment) => {
  if (!confirm(`确定要取消预约号 ${item.appointmentNo} 的预约吗？`)) {
    return
  }
  
  try {
    loading.value = true
    await cancelAppointment(item.id)
    alert('取消成功')
    await loadAppointments()
  } catch (error: any) {
    alert(error.response?.data?.message || '取消失败')
  } finally {
    loading.value = false
  }
}

const handleCompleteAppointment = async (item: Appointment) => {
  if (!confirm(`确定要完成预约号 ${item.appointmentNo} 的预约吗？`)) {
    return
  }
  
  try {
    loading.value = true
    await completeAppointment(item.id)
    alert('完成成功')
    await loadAppointments()
  } catch (error: any) {
    alert(error.response?.data?.message || '完成失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadAppointments()
})
</script>

<style scoped>
.refresh-btn {
  transition: transform 0.3s ease;
}

.refresh-btn:hover {
  transform: scale(1.1);
}

.refresh-btn:hover .v-icon {
  color: rgb(var(--v-theme-primary)) !important;
}

.rotate-animation {
  animation: rotate 1s linear infinite;
}

@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}
</style>

