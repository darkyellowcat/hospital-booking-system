<template>
  <v-container class="fill-height" fluid>
    <v-row align="center" justify="center">
      <v-col cols="12" sm="8" md="6">
        <v-card>
          <v-card-title class="text-h5 text-center pa-6">患者注册</v-card-title>
          <v-card-text>
            <v-form @submit.prevent="handleRegister">
              <v-text-field
                v-model="form.patientId"
                label="患者ID（10位数字）"
                required
                :rules="[rules.patientId]"
              ></v-text-field>
              <v-text-field
                v-model="form.name"
                label="姓名"
                required
                maxlength="20"
              ></v-text-field>
              <v-text-field
                v-model="form.password"
                label="密码（至少4位）"
                type="password"
                required
                :rules="[rules.password]"
              ></v-text-field>
              <v-text-field
                v-model="form.identityId"
                label="身份证号（18位数字）"
                required
                :rules="[rules.identityId]"
              ></v-text-field>
              <v-text-field
                v-model="form.phone"
                label="手机号"
                required
                :rules="[rules.phone]"
              ></v-text-field>
              <v-radio-group v-model="form.gender" label="性别" required>
                <v-radio label="男" value="M"></v-radio>
                <v-radio label="女" value="F"></v-radio>
              </v-radio-group>
              <v-text-field
                v-model="form.birthDate"
                label="出生日期"
                type="date"
                required
              ></v-text-field>
              <v-btn
                type="submit"
                color="primary"
                block
                class="mt-4"
                :loading="loading"
              >注册</v-btn>
            </v-form>
            <div class="text-center mt-4">
              <router-link to="/login">已有账号？立即登录</router-link>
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
import type { RegisterRequest } from '@/types/auth'

const router = useRouter()
const authStore = useAuthStore()

const form = ref<RegisterRequest>({
  patientId: '',
  name: '',
  password: '',
  identityId: '',
  phone: '',
  gender: 'M',
  birthDate: ''
})

const rules = {
  patientId: (v: string) => /^\d{10}$/.test(v) || '患者ID必须是10位数字',
  password: (v: string) => v.length >= 4 || '密码至少4位',
  identityId: (v: string) => /^\d{18}$/.test(v) || '身份证号必须是18位数字',
  phone: (v: string) => /^1[3-9]\d{9}$/.test(v) || '手机号格式不正确'
}

const loading = ref(false)

const handleRegister = async () => {
  loading.value = true
  try {
    await authStore.handleRegister(form.value)
    alert('注册成功，请登录')
    router.push('/login')
  } catch (error: any) {
    alert(error.response?.data?.message || '注册失败')
  } finally {
    loading.value = false
  }
}
</script>

