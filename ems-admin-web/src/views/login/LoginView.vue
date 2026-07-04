<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'

import { useAuthStore } from '../../stores/auth'

const router = useRouter()
const authStore = useAuthStore()
const loading = ref(false)

const form = reactive({
  username: 'admin',
  password: 'admin123',
})

async function submit() {
  loading.value = true
  try {
    await authStore.login(form.username, form.password)
    await router.push('/dashboard')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <main class="login-page">
    <section class="login-panel">
      <header>
        <h1>EMS</h1>
        <p>电梯管理系统</p>
      </header>

      <el-form label-position="top" @submit.prevent="submit">
        <el-form-item label="账号">
          <el-input v-model="form.username" autocomplete="username" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input
            v-model="form.password"
            autocomplete="current-password"
            show-password
            type="password"
          />
        </el-form-item>
        <el-button :loading="loading" native-type="submit" type="primary" class="login-button">
          登录
        </el-button>
      </el-form>

      <p class="hint">开发账号：admin / admin123</p>
    </section>
  </main>
</template>

<style scoped>
.login-page {
  display: grid;
  min-height: 100vh;
  place-items: center;
  padding: 24px;
  background: #eef2f7;
}

.login-panel {
  width: min(420px, 100%);
  padding: 28px;
  border: 1px solid #d9e2ec;
  border-radius: 8px;
  background: #ffffff;
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.08);
}

h1 {
  margin: 0;
  color: #0f766e;
  font-size: 32px;
}

p {
  margin: 6px 0 24px;
  color: #64748b;
}

.login-button {
  width: 100%;
}

.hint {
  margin: 16px 0 0;
  color: #94a3b8;
  font-size: 13px;
}
</style>
