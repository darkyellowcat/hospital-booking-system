<template>
  <v-app>
    <v-app-bar v-if="isAuthenticated && !isLoginOrRegisterPage" color="primary" dark>
      <v-app-bar-title>飞马星球医院预约挂号系统</v-app-bar-title>
      <v-spacer></v-spacer>
      <v-btn v-if="userType === 'patient'" to="/patient/dashboard" text>我的预约</v-btn>
      <v-btn v-if="userType === 'patient'" to="/patient/appointment" text>预约挂号</v-btn>
      <v-btn v-if="userType === 'patient'" to="/patient/profile" text>个人信息</v-btn>
      <v-btn v-if="userType === 'admin'" to="/admin/doctors" text>医生管理</v-btn>
      <v-btn v-if="userType === 'doctor' || userType === 'admin'" to="/admin/appointments" text>预约管理</v-btn>
      <v-btn v-if="userType === 'doctor'" to="/doctor/profile" text>个人信息</v-btn>
      <v-chip v-if="authStore.name" color="white" variant="flat" class="mr-2">
        {{ authStore.name }}
      </v-chip>
      <v-btn @click="handleLogout" text>退出</v-btn>
    </v-app-bar>
    <v-main>
      <router-view />
    </v-main>
    <v-footer app color="transparent" class="footer-text">
      <v-spacer></v-spacer>
      <span class="text-caption text-grey">created by zby</span>
      <v-spacer></v-spacer>
    </v-footer>
  </v-app>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from './stores/auth'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

const isAuthenticated = computed(() => authStore.isAuthenticated)
const userType = computed(() => authStore.userType)

// 检查当前是否是登录或注册页面
const isLoginOrRegisterPage = computed(() => {
  return route.path === '/login' || route.path === '/register'
})

const handleLogout = () => {
  authStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.footer-text {
  text-align: center;
  padding: 8px 16px;
  border-top: 1px solid rgba(0, 0, 0, 0.12);
}
</style>

