<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const store = useUserStore()
const router = useRouter()

const username = ref('')
const nickname = ref('')
const email = ref('')
const password = ref('')
const confirm = ref('')
const error = ref('')
const loading = ref(false)

async function submit() {
  error.value = ''
  if (username.value.trim().length < 3) {
    error.value = '用户名至少 3 个字符'
    return
  }
  if (password.value.length < 6) {
    error.value = '密码至少 6 位'
    return
  }
  if (password.value !== confirm.value) {
    error.value = '两次输入的密码不一致'
    return
  }
  loading.value = true
  try {
    await store.register({
      username: username.value.trim(),
      password: password.value,
      nickname: nickname.value.trim() || undefined,
      email: email.value.trim() || undefined
    })
    // 注册成功后自动登录
    await store.login(username.value.trim(), password.value)
    router.replace('/')
  } catch (e) {
    error.value = e instanceof Error ? e.message : '注册失败'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div style="display: flex; justify-content: center; padding: 36px 0">
    <div class="card" style="width: 400px; padding: 30px 32px">
      <h2 style="font-size: 20px; margin-bottom: 4px">注册账号</h2>
      <p class="muted small" style="margin: 0 0 20px">30 秒加入，开始标记你的机位</p>

      <form @submit.prevent="submit">
        <div class="form-item">
          <label class="label">用户名 *</label>
          <input v-model="username" class="field" placeholder="3~32 个字符" />
        </div>
        <div class="form-item">
          <label class="label">昵称</label>
          <input v-model="nickname" class="field" placeholder="展示给大家的名字（可不填）" />
        </div>
        <div class="form-item">
          <label class="label">邮箱</label>
          <input v-model="email" class="field" placeholder="可不填" />
        </div>
        <div class="form-item">
          <label class="label">密码 *</label>
          <input v-model="password" type="password" class="field" placeholder="至少 6 位" />
        </div>
        <div class="form-item">
          <label class="label">确认密码 *</label>
          <input v-model="confirm" type="password" class="field" placeholder="再输入一次" />
        </div>
        <p v-if="error" class="form-error" style="margin: 0 0 10px">{{ error }}</p>
        <button class="btn btn-primary btn-block" :disabled="loading" type="submit">
          {{ loading ? '注册中…' : '注 册' }}
        </button>
      </form>

      <p class="muted small" style="text-align: center; margin: 16px 0 0">
        已有账号？<RouterLink to="/login" style="color: var(--brand)">去登录</RouterLink>
      </p>
    </div>
  </div>
</template>
