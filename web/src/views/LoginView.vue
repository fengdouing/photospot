<script setup lang="ts">
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const store = useUserStore()
const router = useRouter()
const route = useRoute()

const username = ref('')
const password = ref('')
const error = ref('')
const loading = ref(false)

async function submit() {
  error.value = ''
  if (!username.value.trim() || !password.value) {
    error.value = '请输入用户名和密码'
    return
  }
  loading.value = true
  try {
    await store.login(username.value.trim(), password.value)
    const redirect = (route.query.redirect as string) || '/'
    router.replace(redirect)
  } catch (e) {
    error.value = e instanceof Error ? e.message : '登录失败'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div style="display: flex; justify-content: center; padding: 36px 0">
    <div class="card" style="width: 400px; padding: 30px 32px">
      <h2 style="font-size: 20px; margin-bottom: 4px">登录影点</h2>
      <p class="muted small" style="margin: 0 0 20px">欢迎回来，继续你的摄影足迹</p>

      <form @submit.prevent="submit">
        <div class="form-item">
          <label class="label">用户名</label>
          <input v-model="username" class="field" placeholder="用户名" autocomplete="username" />
        </div>
        <div class="form-item">
          <label class="label">密码</label>
          <input v-model="password" type="password" class="field" placeholder="密码" autocomplete="current-password" />
        </div>
        <p v-if="error" class="form-error" style="margin: 0 0 10px">{{ error }}</p>
        <button class="btn btn-primary btn-block" :disabled="loading" type="submit">
          {{ loading ? '登录中…' : '登 录' }}
        </button>
      </form>

      <p class="muted small" style="text-align: center; margin: 16px 0 0">
        还没有账号？<RouterLink to="/register" style="color: var(--brand)">去注册</RouterLink>
      </p>
    </div>
  </div>
</template>
