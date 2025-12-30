import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      redirect: '/login'
    },
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/Login.vue'),
      meta: { requiresAuth: false }
    },
    {
      path: '/register',
      name: 'Register',
      component: () => import('@/views/Register.vue'),
      meta: { requiresAuth: false }
    },
    {
      path: '/patient/dashboard',
      name: 'PatientDashboard',
      component: () => import('@/views/patient/Dashboard.vue'),
      meta: { requiresAuth: true, userType: 'patient' }
    },
    {
      path: '/patient/appointment',
      name: 'PatientAppointment',
      component: () => import('@/views/patient/Appointment.vue'),
      meta: { requiresAuth: true, userType: 'patient' }
    },
    {
      path: '/patient/profile',
      name: 'PatientProfile',
      component: () => import('@/views/patient/Profile.vue'),
      meta: { requiresAuth: true, userType: 'patient' }
    },
    {
      path: '/admin/appointments',
      name: 'AdminAppointments',
      component: () => import('@/views/admin/Appointments.vue'),
      meta: { requiresAuth: true, userType: 'admin' }
    },
    {
      path: '/admin/doctors',
      name: 'AdminDoctors',
      component: () => import('@/views/admin/Doctors.vue'),
      meta: { requiresAuth: true, userType: 'admin' }
    },
    {
      path: '/doctor/profile',
      name: 'DoctorProfile',
      component: () => import('@/views/doctor/Profile.vue'),
      meta: { requiresAuth: true, userType: 'doctor' }
    }
  ]
})

router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()
  
  // 如果访问根路径，根据登录状态跳转
  if (to.path === '/') {
    if (authStore.isAuthenticated) {
      // 已登录用户根据用户类型跳转到相应页面
      if (authStore.userType === 'patient') {
        next('/patient/appointment')
      } else if (authStore.userType === 'admin' || authStore.userType === 'doctor') {
        next('/admin/appointments')
      } else {
        next('/login')
      }
    } else {
      next('/login')
    }
    return
  }
  
  if (to.meta.requiresAuth && !authStore.isAuthenticated) {
    next('/login')
  } else if (to.meta.userType) {
    // 管理员路由允许 admin 和 doctor 类型访问（后端会根据userType返回不同数据）
    if (to.meta.userType === 'admin' && (authStore.userType === 'admin' || authStore.userType === 'doctor')) {
      next()
    } else if (authStore.userType === to.meta.userType) {
      next()
    } else {
      next('/login')
    }
  } else {
    next()
  }
})

export default router

