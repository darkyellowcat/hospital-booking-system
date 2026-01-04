<template>
  <v-container class="fill-height" fluid>
    <v-row align="center" justify="center">
      <v-col cols="12" sm="8" md="4">
        <v-card>
          <v-card-title class="text-h5 text-center pa-6">飞马星球医院预约挂号系统</v-card-title>
          <v-card-text>
            <v-form @submit.prevent="handleLogin">
              <v-select
                v-model="form.userType"
                :items="userTypes"
                label="用户类型"
                required
              ></v-select>
              <v-text-field
                v-model="form.username"
                :label="form.userType === 'patient' ? '患者ID' : '医生ID'"
                :hint="form.userType === 'patient' ? '请输入注册时的患者ID（10位数字）' : '请输入医生ID'"
                persistent-hint
                required
                class="mt-4"
              ></v-text-field>
              <v-text-field
                v-model="form.password"
                label="密码"
                type="password"
                required
                class="mt-4"
              ></v-text-field>
              <v-btn
                type="submit"
                color="primary"
                block
                class="mt-4"
                :loading="loading"
              >登录</v-btn>
            </v-form>
            <div class="text-center mt-4">
              <router-link to="/register">还没有账号？立即注册</router-link>
            </div>
          </v-card-text>
        </v-card>
      </v-col>
    </v-row>
  </v-container>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import type { LoginRequest } from '@/types/auth'

const router = useRouter()
const authStore = useAuthStore()

const form = ref<LoginRequest>({
  username: '',
  password: '',
  userType: 'patient'
})

const userTypes = [
  { title: '患者', value: 'patient' },
  { title: '医生', value: 'doctor' }
]

const loading = ref(false)

const handleLogin = async () => {
  loading.value = true
  try {
    await authStore.handleLogin(form.value)
    const userType = authStore.userType
    if (userType === 'patient') {
      // 患者登录后首先展示预约功能
      router.push('/patient/appointment')
    } else if (userType === 'admin' || userType === 'doctor') {
      // 管理员和医生都跳转到预约管理页面（后端会根据userType返回不同数据）
      router.push('/admin/appointments')
    }
  } catch (error: any) {
    alert(error.response?.data?.message || '登录失败')
  } finally {
    loading.value = false
  }
}
</script>

