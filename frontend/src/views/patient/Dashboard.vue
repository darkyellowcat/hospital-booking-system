<template>
  <v-container>
    <v-row>
      <v-col cols="12">
        <v-card>
          <v-card-title>
            <span>我的预约</span>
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
            <div v-if="!loading && appointments.length === 0" class="text-center pa-8">
              <v-icon size="64" color="grey">mdi-calendar-remove</v-icon>
              <div class="text-h6 mt-4 text-grey">暂无预约记录</div>
            </div>
            <v-data-table
              v-else
              :headers="headers"
              :items="appointments"
              :loading="loading"
              :items-per-page="10"
              class="elevation-1"
            >
              <template v-slot:top>
                <div class="pa-2">
                  <span class="text-subtitle-1">共 {{ appointments.length }} 条预约记录</span>
                </div>
              </template>
              
              <template v-slot:item.appointmentNo="{ item }">
                <span class="font-weight-bold">{{ item.appointmentNo }}</span>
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
              
              <template v-slot:item.actions="{ item }">
                <v-btn
                  v-if="item.status === '已预约'"
                  color="error"
                  size="small"
                  variant="outlined"
                  @click="cancelAppointment(item.id)"
                >取消</v-btn>
                <span v-else class="text-caption text-grey">-</span>
              </template>
            </v-data-table>
          </v-card-text>
        </v-card>
      </v-col>
    </v-row>
  </v-container>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getMyAppointments, cancelAppointment as cancelAppointmentApi } from '@/api/appointment'
import type { Appointment } from '@/types/appointment'
import dayjs from 'dayjs'

const appointments = ref<Appointment[]>([])
const loading = ref(false)

const headers = [
  { title: '预约号', key: 'appointmentNo' },
  { title: '医生', key: 'doctorName' },
  { title: '科室', key: 'departmentName' },
  { title: '预约时间', key: 'appointmentTime' },
  { title: '状态', key: 'status' },
  { title: '操作', key: 'actions' }
]

const formatDateTime = (dateTime: string) => {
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

const loadAppointments = async () => {
  loading.value = true
  try {
    console.log('开始加载我的预约...')
    const response = await getMyAppointments()
    console.log('预约API响应:', response)
    console.log('预约数据:', response.data)
    
    if (response.data && response.data.data) {
      appointments.value = Array.isArray(response.data.data) ? response.data.data : []
      console.log('加载预约成功，共 ' + appointments.value.length + ' 条')
      console.log('预约列表:', appointments.value)
    } else if (response.data && Array.isArray(response.data)) {
      appointments.value = response.data
      console.log('加载预约成功（直接数组），共 ' + appointments.value.length + ' 条')
    } else {
      console.warn('预约数据格式异常:', response.data)
      appointments.value = []
    }
  } catch (error: any) {
    console.error('加载预约失败', error)
    console.error('错误详情:', error.response)
    alert('加载预约失败: ' + (error.response?.data?.message || error.message || '未知错误'))
    appointments.value = []
  } finally {
    loading.value = false
  }
}

const cancelAppointment = async (id: number) => {
  if (!confirm('确定要取消这个预约吗？')) {
    return
  }
  
  try {
    console.log('开始取消预约，ID:', id)
    const response = await cancelAppointmentApi(id)
    console.log('取消预约响应:', response)
    alert('取消成功')
    // 重新加载预约列表
    await loadAppointments()
  } catch (error: any) {
    console.error('取消预约失败', error)
    console.error('错误详情:', error.response)
    alert(error.response?.data?.message || error.message || '取消失败')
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

