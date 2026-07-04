import { createRouter, createWebHistory } from 'vue-router'

import DashboardView from '../views/dashboard/DashboardView.vue'
import LoginView from '../views/login/LoginView.vue'
import { useAuthStore } from '../stores/auth'

export const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      redirect: '/dashboard',
    },
    {
      path: '/login',
      name: 'login',
      component: LoginView,
      meta: { public: true },
    },
    {
      path: '/dashboard',
      name: 'dashboard',
      component: DashboardView,
    },
  ],
})

router.beforeEach(async (to) => {
  const authStore = useAuthStore()
  if (!to.meta.public && !authStore.isAuthenticated) {
    return '/login'
  }
  if (!to.meta.public) {
    try {
      await authStore.loadCurrentUser()
    } catch {
      authStore.logout()
      return '/login'
    }
  }
  if (to.path === '/login' && authStore.isAuthenticated) {
    return '/dashboard'
  }
})
