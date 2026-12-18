<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { listSpots, type SpotCard } from '@/api/spot'

const router = useRouter()
const spots = ref<SpotCard[]>([])
const loading = ref(true)
const error = ref('')
const city = ref('')
const theme = ref('')
const activeId = ref('')

const themes = ['风光', '人文', '街拍', '建筑', '夜景']

const mapSpots = computed(() => spots.value.filter((s) => s.lat !== null && s.lng !== null))

const bounds = computed(() => {
  const list = mapSpots.value
  if (!list.length) return null
  const lats = list.map((s) => Number(s.lat))
  const lngs = list.map((s) => Number(s.lng))
  const minLat = Math.min(...lats)
  const maxLat = Math.max(...lats)
  const minLng = Math.min(...lngs)
  const maxLng = Math.max(...lngs)
  return {
    minLat,
    minLng,
    spanLat: Math.max(maxLat - minLat, 0.01),
    spanLng: Math.max(maxLng - minLng, 0.01)
  }
})

function pinStyle(s: SpotCard) {
  const b = bounds.value
  if (!b || s.lat === null || s.lng === null) return {}
  const x = ((Number(s.lng) - b.minLng) / b.spanLng) * 76 + 12
  const y = (1 - (Number(s.lat) - b.minLat) / b.spanLat) * 68 + 16
  return { left: x + '%', top: y + '%' }
}

async function load() {
  loading.value = true
  error.value = ''
  try {
    spots.value = await listSpots({
      city: city.value.trim() || undefined,
      theme: theme.value || undefined,
      limit: 200
    })
  } catch (e) {
    error.value = e instanceof Error ? e.message : '加载失败'
  } finally {
    loading.value = false
  }
}

function pickTheme(t: string) {
  theme.value = theme.value === t ? '' : t
  load()
}

function openSpot(id: string) {
  router.push(`/spot/${id}`)
}

onMounted(load)
</script>

<template>
  <div class="page-head">
    <h1 class="page-title">影点 · 机位地图</h1>
    <div style="display: flex; gap: 8px; align-items: center">
      <input v-model="city" class="field" style="width: 150px; height: 34px" placeholder="按城市筛选，如 上海" @keyup.enter="load" />
      <button class="btn btn-sm btn-primary" @click="load">搜索</button>
    </div>
  </div>

  <div style="margin-bottom: 14px">
    <button class="chip" :class="{ on: !theme }" @click="theme = ''; load()">全部</button>
    <button v-for="t in themes" :key="t" class="chip" :class="{ on: theme === t }" @click="pickTheme(t)">{{ t }}</button>
  </div>

  <div v-if="loading" class="state"><p class="state-hint">加载机位中…</p></div>
  <div v-else-if="error" class="state">
    <p class="state-title">{{ error }}</p>
    <button class="btn" @click="load">重试</button>
  </div>

  <div v-else style="display: flex; gap: 18px; align-items: flex-start">
    <!-- 示意地图（无需外部 Key；点位按经纬度归一化） -->
    <div class="map-panel card">
      <svg class="map-svg" viewBox="0 0 600 420" preserveAspectRatio="none">
        <rect width="600" height="420" fill="#eaf1e8" />
        <path d="M0 300 C120 270 180 330 300 310 C420 292 500 350 600 320 L600 420 L0 420 Z" fill="#cfe2f3" />
        <g stroke="#ffffff" stroke-width="10" fill="none" opacity=".95">
          <path d="M0 170 L600 150" /><path d="M0 250 L600 230" />
          <path d="M130 0 L170 420" /><path d="M300 0 L330 420" /><path d="M460 0 L480 420" />
        </g>
        <g stroke="#d7e3ee" stroke-width="3" fill="none">
          <path d="M0 100 L600 90" /><path d="M60 0 L90 420" /><path d="M220 0 L250 420" /><path d="M390 0 L410 420" />
        </g>
        <rect x="330" y="60" width="140" height="80" rx="14" fill="#d8ebcf" />
        <rect x="40" y="210" width="110" height="70" rx="12" fill="#d8ebcf" />
      </svg>

      <button
        v-for="s in mapSpots"
        :key="s.id"
        class="map-pin"
        :class="{ on: activeId === s.id }"
        :style="pinStyle(s)"
        @mouseenter="activeId = s.id"
        @mouseleave="activeId = ''"
        @click="openSpot(s.id)"
      >
        <span class="pin-dot"></span>
        <span class="pin-label">{{ s.name }}</span>
      </button>

      <div v-if="mapSpots.length === 0" class="map-empty muted small">当前筛选条件下没有可展示坐标的机位</div>
      <div class="map-note">示意地图（按经纬度归一化展示）· 机位默认模糊坐标（约 500m 网格）</div>
    </div>

    <!-- 右侧列表 -->
    <div class="card" style="width: 340px; flex: none; padding: 14px 16px">
      <div class="between" style="margin-bottom: 10px">
        <b>机位列表</b>
        <span class="muted small">{{ spots.length }} 个</span>
      </div>
      <div v-if="spots.length === 0" class="muted small">还没有机位，去发布作品时新建一个吧</div>
      <div
        v-for="s in spots"
        :key="s.id"
        class="spot-item"
        :class="{ on: activeId === s.id }"
        @mouseenter="activeId = s.id"
        @mouseleave="activeId = ''"
        @click="openSpot(s.id)"
      >
        <div class="grow">
          <div style="font-weight: 700" class="ellipsis">{{ s.name }}</div>
          <div class="muted small">{{ s.city }}<template v-if="s.theme"> · {{ s.theme }}</template> · {{ s.photoCount }} 作品</div>
          <div v-if="s.bestTime" style="margin-top: 3px"><span class="pill">{{ s.bestTime }}</span></div>
        </div>
        <span class="muted">→</span>
      </div>
    </div>
  </div>
</template>

<style scoped>
.map-panel { position: relative; flex: 1; min-width: 0; height: 460px; overflow: hidden; }
.map-svg { position: absolute; inset: 0; width: 100%; height: 100%; }
.map-pin { position: absolute; transform: translate(-50%, -100%); background: none; border: none; cursor: pointer; padding: 0; display: flex; flex-direction: column; align-items: center; }
.pin-dot { width: 18px; height: 18px; border-radius: 50% 50% 50% 0; transform: rotate(-45deg); background: #2563eb; border: 3px solid #fff; box-shadow: 0 4px 10px rgba(15, 23, 42, .25); }
.map-pin.on .pin-dot { background: #f97316; }
.pin-label { margin-top: 5px; background: #fff; border: 1px solid var(--line); border-radius: 8px; padding: 1px 7px; font-size: 11px; white-space: nowrap; box-shadow: 0 2px 8px rgba(15, 23, 42, .08); }
.map-pin.on .pin-label { border-color: #fdba74; }
.map-empty { position: absolute; inset: 0; display: flex; align-items: center; justify-content: center; }
.map-note { position: absolute; left: 12px; bottom: 10px; background: rgba(255,255,255,.92); border: 1px solid var(--line); border-radius: 8px; padding: 4px 10px; font-size: 11.5px; color: var(--sub); }
.spot-item { display: flex; align-items: center; gap: 10px; padding: 10px 8px; border-radius: 10px; cursor: pointer; }
.spot-item:hover, .spot-item.on { background: #f1f5ff; }
</style>
