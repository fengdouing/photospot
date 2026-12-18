import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { getMe, login as apiLogin, register as apiRegister, type LoginResult, type RegisterPayload, type UserMe } from '@/api/auth'

const TOKEN_KEY = 'photospot_token'

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(localStorage.getItem(TOKEN_KEY) || '')
  const me = ref<UserMe | null>(null)

  const isLoggedIn = computed(() => !!token.value)
  const displayName = computed(() => me.value?.nickname || me.value?.username || '未登录')

  function setToken(t: string) {
    token.value = t
    localStorage.setItem(TOKEN_KEY, t)
  }

  function logout() {
    token.value = ''
    me.value = null
    localStorage.removeItem(TOKEN_KEY)
  }

  async function fetchMe() {
    if (!token.value) {
      me.value = null
      return null
    }
    try {
      me.value = await getMe()
      return me.value
    } catch {
      logout()
      return null
    }
  }

  async function login(username: string, password: string): Promise<LoginResult> {
    const res = await apiLogin({ username, password })
    setToken(res.token)
    me.value = res.user
    return res
  }

  async function register(payload: RegisterPayload): Promise<UserMe> {
    return apiRegister(payload)
  }

  return { token, me, isLoggedIn, displayName, setToken, logout, fetchMe, login, register }
})
