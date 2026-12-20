<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getFeed, searchPhotos } from '@/api/photo'
import type { PhotoCard as PhotoCardType } from '@/api/photo'
import PhotoCard from '@/components/PhotoCard.vue'
import { useUserStore } from '@/stores/user'

const store = useUserStore()
const route = useRoute()
const router = useRouter()

const tab = ref<'latest' | 'following'>('latest')
const photos = ref<PhotoCardType[]>([])
const loading = ref(true)
const error = ref('')

// 首页搜索：keywordInput 是输入框内容，keyword 是已经生效的关键词
const keywordInput = ref('')
const keyword = ref('')
const searching = computed(() => keyword.value.length > 0)

// 请求序号：快速连续搜索时只认最后一次结果，避免旧结果覆盖新结果
let reqSeq = 0

async function load() {
  const seq = ++reqSeq
  loading.value = true
  error.value = ''
  try {
    let list: PhotoCardType[]
    if (searching.value) {
      list = await searchPhotos(keyword.value, 24)
    } else if (tab.value === 'following' && !store.isLoggedIn) {
      list = []
    } else {
      list = await getFeed(tab.value, 24)
    }
    if (seq === reqSeq) photos.value = list
  } catch (e) {
    if (seq === reqSeq) error.value = e instanceof Error ? e.message : '加载失败'
  } finally {
    if (seq === reqSeq) loading.value = false
  }
}

function switchTab(t: 'latest' | 'following') {
  if (tab.value === t) return
  tab.value = t
  load()
}

function submitSearch() {
  const kw = keywordInput.value.trim()
  keywordInput.value = kw
  if (!kw) {
    clearSearch()
    return
  }
  if (kw === keyword.value) {
    load()
    return
  }
  keyword.value = kw
  router.replace({ query: { q: kw } })
  load()
}

// 中文输入法用回车确认拼音时，不应该触发搜索
function onEnterKey(e: KeyboardEvent) {
  if (e.isComposing) return
  submitSearch()
}
function clearSearch() {
  const wasSearching = keyword.value.length > 0
  keywordInput.value = ''
  keyword.value = ''
  if (wasSearching) {
    router.replace({ query: {} })
    load()
  }
}

// 把输入框清空 = 退出搜索
watch(keywordInput, (v) => {
  if (!v.trim() && keyword.value) clearSearch()
})

// 浏览器前进/后退、或别人发来的 ?q=xxx 链接
watch(
  () => route.query.q,
  (v) => {
    const q = typeof v === 'string' ? v.trim() : ''
    if (q === keyword.value) return
    keyword.value = q
    keywordInput.value = q
    load()
  }
)

onMounted(() => {
  const q = typeof route.query.q === 'string' ? route.query.q.trim() : ''
  if (q) {
    keyword.value = q
    keywordInput.value = q
  }
  load()
})
</script>

<template>
  <div class="between" style="margin-bottom: 12px">
    <div v-if="!searching" class="tabs" style="margin-bottom: 0; border-bottom: none">
      <button :class="{ on: tab === 'latest' }" @click="switchTab('latest')">最新</button>
      <button :class="{ on: tab === 'following' }" @click="switchTab('following')">关注</button>
    </div>
    <div v-else class="search-head">
      <span class="sub">
        搜索“<b>{{ keyword }}</b>”
        <template v-if="!loading && !error">· 找到 {{ photos.length }} 个作品</template>
      </span>
      <button class="btn btn-sm" @click="clearSearch">清除搜索</button>
    </div>
    <span class="muted small">把每一个好机位，标在地图上。</span>
  </div>

  <!-- 搜索框：按作品名 / 作者名模糊搜索 -->
  <div class="searchbar">
    <div class="searchwrap">
      <svg class="search-icon" viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2">
        <circle cx="11" cy="11" r="7" />
        <path d="m20 20-3.5-3.5" stroke-linecap="round" />
      </svg>
      <input
        v-model="keywordInput"
        class="field search-input"
        type="text"
        placeholder="搜索作品名或作者名，比如：日落、天鹅"
        maxlength="50"
        enterkeyhint="search"
        @keyup.enter="onEnterKey"
      />
      <button v-if="keywordInput" class="clear-btn" title="清空" @click="clearSearch">×</button>
    </div>
    <button class="btn btn-primary" @click="submitSearch">搜索</button>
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

  <!-- 搜索无结果 -->
  <div v-else-if="searching && photos.length === 0" class="state">
    <p class="state-title">没有找到和“{{ keyword }}”相关的作品</p>
    <p class="state-hint">试试只输入作品名或作者名的一部分，比如“日落”“天鹅”</p>
    <button class="btn" @click="clearSearch">返回全部作品</button>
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