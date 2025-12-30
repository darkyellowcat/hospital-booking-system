<template>
  <v-container>
    <v-row>
      <v-col cols="12">
        <v-card>
          <v-card-title>医生管理</v-card-title>
          <v-card-text>
            <v-tabs v-model="tab" class="mb-4">
              <v-tab value="list">医生列表</v-tab>
              <v-tab value="import">导入医生</v-tab>
            </v-tabs>
            
            <v-window v-model="tab">
              <!-- 医生列表 -->
              <v-window-item value="list">
                <v-card>
                  <v-card-title>
                    <v-text-field
                      v-model="search"
                      append-inner-icon="mdi-magnify"
                      label="搜索医生"
                      single-line
                      hide-details
                      class="mb-2"
                    ></v-text-field>
                  </v-card-title>
                  <v-card-text>
                    <v-data-table
                      :headers="headers"
                      :items="doctors"
                      :loading="loading"
                      :search="search"
                      item-key="id"
                    >
                      <template v-slot:item.doctorId="{ item }">
                        {{ item.doctorId }}
                      </template>
                      <template v-slot:item.name="{ item }">
                        {{ item.name }}
                      </template>
                      <template v-slot:item.departmentName="{ item }">
                        {{ item.departmentName }}
                      </template>
                      <template v-slot:item.specialty="{ item }">
                        {{ item.specialty || '-' }}
                      </template>
                    </v-data-table>
                  </v-card-text>
                </v-card>
              </v-window-item>
              
              <!-- 导入医生 -->
              <v-window-item value="import">
                <v-card>
                  <v-card-text>
                    <v-file-input
                      v-model="file"
                      label="选择Excel文件"
                      accept=".xls,.xlsx"
                      class="mb-4"
                    ></v-file-input>
                    <v-btn
                      color="primary"
                      @click="handleImport"
                      :loading="importLoading"
                      :disabled="!file"
                    >导入医生和排班</v-btn>
                    <div class="mt-4 text-caption text-grey">
                      Excel格式要求：医生ID、姓名、密码、科室、专长、排班日期、开始时间、结束时间、最大预约数
                    </div>
                  </v-card-text>
                </v-card>
              </v-window-item>
            </v-window>
          </v-card-text>
        </v-card>
      </v-col>
    </v-row>
  </v-container>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { importDoctorsAndSchedules } from '@/api/admin'
import { getAllDoctors } from '@/api/doctor'
import type { Doctor } from '@/types/doctor'

const tab = ref('list')
const file = ref<File | File[] | null>(null)
const loading = ref(false)
const importLoading = ref(false)
const doctors = ref<Doctor[]>([])
const search = ref('')

const headers = [
  { title: '医生ID', key: 'doctorId', align: 'start' },
  { title: '姓名', key: 'name', align: 'start' },
  { title: '科室', key: 'departmentName', align: 'start' },
  { title: '专长', key: 'specialty', align: 'start' }
]

const loadDoctors = async () => {
  loading.value = true
  try {
    const response = await getAllDoctors()
    doctors.value = response.data.data || []
  } catch (error) {
    console.error('加载医生列表失败', error)
  } finally {
    loading.value = false
  }
}

const handleImport = async () => {
  // 处理文件选择（v-file-input 可能返回 File 或 File[]）
  let selectedFile: File | null = null
  
  if (!file.value) {
    alert('请选择文件')
    return
  }
  
  if (file.value instanceof File) {
    selectedFile = file.value
  } else if (Array.isArray(file.value) && file.value.length > 0) {
    selectedFile = file.value[0]
  } else {
    alert('请选择文件')
    return
  }
  
  if (!selectedFile) {
    alert('文件选择失败，请重新选择')
    return
  }
  
  console.log('准备上传文件:', selectedFile.name, selectedFile.size)
  
  importLoading.value = true
  try {
    await importDoctorsAndSchedules(selectedFile)
    alert('导入成功')
    file.value = null
    // 导入成功后刷新医生列表
    await loadDoctors()
    // 切换到列表标签页
    tab.value = 'list'
  } catch (error: any) {
    console.error('导入失败:', error)
    const errorMessage = error.response?.data?.message || error.message || '导入失败'
    alert(errorMessage)
  } finally {
    importLoading.value = false
  }
}

onMounted(() => {
  loadDoctors()
})
</script>

