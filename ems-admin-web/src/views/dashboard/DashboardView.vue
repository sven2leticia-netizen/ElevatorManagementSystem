<script setup lang="ts">
import { useRouter } from 'vue-router'

import { useAuthStore } from '../../stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const metrics = [
  { label: '电梯总数', value: 0 },
  { label: '维保人员数', value: 0 },
  { label: '待办任务数', value: 0 },
  { label: '逾期任务数', value: 0 },
  { label: '已完成任务数', value: 0 },
  { label: '故障/维修工单数', value: 0 },
]

async function logout() {
  authStore.logout()
  await router.push('/login')
}
</script>

<template>
  <main class="page-shell">
    <el-page-header title="EMS" content="电梯管理系统">
      <template #extra>
        <span class="user-name">{{ authStore.user?.realName ?? '未登录' }}</span>
        <el-button @click="logout">退出登录</el-button>
      </template>
    </el-page-header>

    <section class="dashboard-grid" aria-label="基础统计">
      <el-card v-for="metric in metrics" :key="metric.label" class="metric-card" shadow="never">
        <el-statistic :title="metric.label" :value="metric.value" />
      </el-card>
    </section>
  </main>
</template>

<style scoped>
.user-name {
  margin-right: 12px;
  color: #475569;
  font-size: 14px;
}
</style>
