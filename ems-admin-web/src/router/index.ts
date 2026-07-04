import { createRouter, createWebHistory } from 'vue-router'

import AdminLayout from '../layouts/AdminLayout.vue'
import DashboardView from '../views/dashboard/DashboardView.vue'
import LoginView from '../views/login/LoginView.vue'
import CustomersView from '../views/master-data/CustomersView.vue'
import ElevatorTypesView from '../views/master-data/ElevatorTypesView.vue'
import ElevatorsView from '../views/master-data/ElevatorsView.vue'
import MaintainersView from '../views/master-data/MaintainersView.vue'
import ProjectsView from '../views/master-data/ProjectsView.vue'
import { useAuthStore } from '../stores/auth'

export const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      component: AdminLayout,
      children: [
        { path: '', redirect: '/dashboard' },
        {
          path: 'dashboard',
          name: 'dashboard',
          component: DashboardView,
          meta: { title: '首页看板' },
        },
        {
          path: 'customers',
          name: 'customers',
          component: CustomersView,
          meta: { title: '客户单位' },
        },
        {
          path: 'projects',
          name: 'projects',
          component: ProjectsView,
          meta: { title: '项目/楼宇' },
        },
        {
          path: 'elevator-types',
          name: 'elevator-types',
          component: ElevatorTypesView,
          meta: { title: '电梯类型' },
        },
        {
          path: 'elevators',
          name: 'elevators',
          component: ElevatorsView,
          meta: { title: '电梯档案' },
        },
        {
          path: 'maintainers',
          name: 'maintainers',
          component: MaintainersView,
          meta: { title: '维保人员' },
        },
      ],
    },
    {
      path: '/login',
      name: 'login',
      component: LoginView,
      meta: { public: true },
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
