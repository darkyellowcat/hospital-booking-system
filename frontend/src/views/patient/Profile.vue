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
                :model-value="patientInfo.patientId"
                label="患者ID"
                readonly
                variant="outlined"
                class="mb-2 no-select"
              ></v-text-field>
              <v-text-field
                :model-value="patientInfo.identityId"
                label="身份证号"
                readonly
                variant="outlined"
                class="mb-2 no-select"
              ></v-text-field>
              <v-text-field
                :model-value="patientInfo.birthDate"
                label="出生日期"
                readonly
                variant="outlined"
                class="mb-2 no-select"
              ></v-text-field>
              
              <!-- 可编辑信息 -->
              <v-text-field
                v-model="form.name"
                label="姓名"
                required
                maxlength="20"
                class="mb-2"
              ></v-text-field>
              <v-text-field
                v-model="form.phone"
                label="手机号"
                required
                :rules="[rules.phone]"
                class="mb-2"
              ></v-text-field>
              <v-radio-group v-model="form.gender" label="性别" required class="mb-2">
                <v-radio label="男" value="M"></v-radio>
                <v-radio label="女" value="F"></v-radio>
              </v-radio-group>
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
                <v-btn
                  color="error"
                  class="ml-4"
                  @click="handleDelete"
                >注销账号</v-btn>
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
import { useRouter } from 'vue-router'
import { getPatientInfo, updatePatientInfo, deletePatient } from '@/api/patient'
import type { Patient } from '@/types/patient'

const router = useRouter()

const form = ref<Partial<Patient>>({
  name: '',
  phone: '',
  gender: 'M',
  password: ''
})

const patientInfo = ref<Patient>({
  id: 0,
  patientId: '',
  name: '',
  identityId: '',
  phone: '',
  gender: 'M',
  birthDate: '',
  createTime: '',
  updateTime: '',
  deleted: 0
})

const loading = ref(false)

const rules = {
  phone: (v: string) => /^1[3-9]\d{9}$/.test(v) || '手机号格式不正确'
}

const loadPatientInfo = async () => {
  try {
    const response = await getPatientInfo()
    const patient = response.data.data
    patientInfo.value = patient
    form.value = {
      name: patient.name,
      phone: patient.phone,
      gender: patient.gender,
      password: ''
    }
  } catch (error) {
    console.error('加载信息失败', error)
    alert('加载信息失败')
  }
}

const handleUpdate = async () => {
  loading.value = true
  try {
    await updatePatientInfo(form.value)
    alert('更新成功')
    loadPatientInfo()
  } catch (error: any) {
    alert(error.response?.data?.message || '更新失败')
  } finally {
    loading.value = false
  }
}

const handleDelete = async () => {
  if (!confirm('确定要注销账号吗？此操作不可恢复！')) {
    return
  }
  try {
    await deletePatient()
    alert('注销成功')
    router.push('/login')
  } catch (error: any) {
    alert(error.response?.data?.message || '注销失败')
  }
}

onMounted(() => {
  loadPatientInfo()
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

