<template>
  <v-container>
    <v-row>
      <v-col cols="12" md="8" offset-md="2">
        <v-card>
          <v-card-title>个人信息</v-card-title>
          <v-card-text>
            <v-form @submit.prevent="handleUpdate">
              <!-- 只读信息 -->
              <v-text-field
                :model-value="doctorInfo.doctorId"
                label="医生ID"
                readonly
                variant="outlined"
                class="mb-2 no-select"
              ></v-text-field>
              <v-text-field
                :model-value="doctorInfo.name"
                label="姓名"
                readonly
                variant="outlined"
                class="mb-2 no-select"
              ></v-text-field>
              <v-text-field
                :model-value="doctorInfo.departmentName"
                label="科室"
                readonly
                variant="outlined"
                class="mb-2 no-select"
              ></v-text-field>
              
              <!-- 可编辑信息 -->
              <v-textarea
                v-model="form.specialty"
                label="专长描述"
                rows="3"
                maxlength="200"
                class="mb-2"
              ></v-textarea>
              <v-text-field
                v-model="form.password"
                label="新密码（留空不修改）"
                type="password"
                hint="至少4位字符"
                persistent-hint
                class="mb-4"
              ></v-text-field>
              
              <div class="d-flex">
                <v-btn
                  type="submit"
                  color="primary"
                  :loading="loading"
                >保存</v-btn>
              </div>
            </v-form>
          </v-card-text>
        </v-card>
      </v-col>
    </v-row>
  </v-container>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getMyDoctorInfo, updateMyDoctorInfo } from '@/api/doctor'
import type { Doctor } from '@/types/doctor'

const form = ref<Partial<Doctor>>({
  specialty: '',
  password: ''
})

const doctorInfo = ref<Doctor>({
  id: 0,
  doctorId: '',
  name: '',
  departmentName: '',
  specialty: ''
})

const loading = ref(false)

const loadDoctorInfo = async () => {
  try {
    const response = await getMyDoctorInfo()
    const doctor = response.data.data
    doctorInfo.value = doctor
    form.value = {
      specialty: doctor.specialty || '',
      password: ''
    }
  } catch (error) {
    console.error('加载信息失败', error)
    alert('加载信息失败')
  }
}

const handleUpdate = async () => {
  if (form.value.password && form.value.password.length > 0 && form.value.password.length < 4) {
    alert('密码长度至少4位')
    return
  }
  
  loading.value = true
  try {
    await updateMyDoctorInfo(form.value)
    alert('更新成功')
    loadDoctorInfo()
  } catch (error: any) {
    alert(error.response?.data?.message || '更新失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadDoctorInfo()
})
</script>

<style scoped>
.no-select {
  cursor: not-allowed;
}

.no-select :deep(input) {
  user-select: none;
  -webkit-user-select: none;
  -moz-user-select: none;
  -ms-user-select: none;
  cursor: not-allowed;
  pointer-events: none;
}

.no-select :deep(.v-field__input) {
  user-select: none;
  -webkit-user-select: none;
  -moz-user-select: none;
  -ms-user-select: none;
  cursor: not-allowed;
}

.no-select :deep(.v-field) {
  cursor: not-allowed;
}
</style>

