<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { getFeed } from '@/api/photo'
import type { PhotoCard as PhotoCardType } from '@/api/photo'
import PhotoCard from '@/components/PhotoCard.vue'
import { useUserStore } from '@/stores/user'

const store = useUserStore()
const tab = ref<'latest' | 'following'>('latest')
const photos = ref<PhotoCardType[]>([])
const loading = ref(true)
const error = ref('')

async function load() {
  loading.value = true
  error.value = ''
  try {
    if (tab.value === 'following' && !store.isLoggedIn) {
      photos.value = []
    } else {
      photos.value = await getFeed(tab.value, 24)
    }
  } catch (e) {
    error.value = e instanceof Error ? e.message : '加载失败'
  } finally {
    loading.value = false
  }
}

function switchTab(t: 'latest' | 'following') {
  if (tab.value === t) return
  tab.value = t
  load()
}

onMounted(load)
</script>

<template>
  <div class="between" style="margin-bottom: 14px">
    <div class="tabs" style="margin-bottom: 0; border-bottom: none">
      <button :class="{ on: tab === 'latest' }" @click="switchTab('latest')">最新</button>
      <button :class="{ on: tab === 'following' }" @click="switchTab('following')">关注</button>
    </div>
    <span class="muted small">把每一个好机位，标在地图上。</span>
  </div>

  <!-- 加载中：骨架屏 -->
  <div v-if="loading" class="grid3">
    <div v-for="i in 6" :key="i" class="card" style="overflow: hidden">
      <div class="pcover skeleton"></div>
      <div class="pbody">
        <div class="skeleton" style="height: 14px; width: 60%; border-radius: 4px"></div>
        <div class="skeleton" style="height: 12px; width: 40%; border-radius: 4px"></div>
      </div>
    </div>
  </div>

  <!-- 出错 -->
  <div v-else-if="error" class="state">
    <p class="state-title">{{ error }}</p>
    <p class="state-hint">请确认后端已启动（http://localhost:8080）</p>
    <button class="btn" @click="load">重试</button>
  </div>

  <!-- 未登录看关注流 -->
  <div v-else-if="tab === 'following' && !store.isLoggedIn" class="state">
    <p class="state-title">登录后查看关注的人</p>
    <p class="state-hint">关注喜欢的摄影师，他们的新作品会出现在这里</p>
    <RouterLink class="btn btn-primary" to="/login">去登录</RouterLink>
  </div>

  <!-- 空态 -->
  <div v-else-if="photos.length === 0" class="state">
    <p class="state-title">还没有作品</p>
    <p class="state-hint">发布第一张照片，这里就会显示出来</p>
    <RouterLink class="btn btn-primary" to="/publish">发布作品</RouterLink>
  </div>

  <!-- 正常 -->
  <div v-else class="grid3">
    <PhotoCard v-for="p in photos" :key="p.id" :photo="p" />
  </div>
</template>
