//定义js,控制模板部分的数据和行为
<script setup lang="ts">
import { onMounted } from 'vue'
import { RouterLink, RouterView, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import Avatar from '@/components/Avatar.vue'

const store = useUserStore()
const router = useRouter()

onMounted(() => {
  store.fetchMe()
})

function logout() {
  store.logout()
  router.push('/')
}
</script>

//模板部分,控制的是页面结构HTML
<template>
  <header class="topbar">
    <div class="topbar-inner">
      <RouterLink to="/" class="logo">
        <i class="logo-dot"></i>影点 <small>PhotoSpot</small>
      </RouterLink>
      <nav class="nav">
        <RouterLink to="/">首页</RouterLink>
        <RouterLink to="/spots">机位</RouterLink>
        <RouterLink to="/plan">规划</RouterLink>
      </nav>
      <div class="topbar-right">
        <RouterLink to="/publish" class="btn btn-primary btn-sm">＋ 发布</RouterLink>
        <template v-if="store.isLoggedIn">
          <RouterLink :to="`/u/${store.me?.id || ''}`" class="user-chip">
            <Avatar :url="store.me?.avatarUrl" :name="store.displayName" :size="26" />
            <span>{{ store.displayName }}</span>
          </RouterLink>
          <RouterLink to="/me/photos" class="btn btn-sm">我的作品</RouterLink>
          <button class="btn btn-sm" @click="logout">退出</button>
        </template>
        <template v-else>
          <RouterLink to="/login" class="btn btn-sm">登录</RouterLink>
          <RouterLink to="/register" class="btn btn-sm btn-primary">注册</RouterLink>
        </template>
      </div>
    </div>
  </header>
  <main class="container">
    <RouterView />
  </main>
</template>
