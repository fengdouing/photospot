<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { deleteSpot, getSpot, type SpotDetail } from '@/api/spot'
import PhotoCard from '@/components/PhotoCard.vue'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const store = useUserStore()
const id = String(route.params.id)
const spot = ref<SpotDetail | null>(null)
const loading = ref(true)
const error = ref('')
const deleting = ref(false)

// 只有机位创建者能看到「删除机位」按钮（后端也会再校验一次，非创建者返回 13002）
const canDelete = computed(() => !!spot.value && !!store.me && String(spot.value.creatorId) === String(store.me.id))

async function removeSpot() {
  if (!spot.value || deleting.value) return
  if (!confirm(`确定删除机位「${spot.value.name}」吗？\n删除后将不再显示在地图和列表中（已发布的作品不受影响）。`)) return
  deleting.value = true
  try {
    await deleteSpot(spot.value.id)
    router.replace('/spots')
  } catch (e) {
    alert(e instanceof Error ? e.message : '删除失败')
  } finally {
    deleting.value = false
  }
}

async function load() {
  loading.value = true
  error.value = ''
  try {
    spot.value = await getSpot(id)
  } catch (e) {
    error.value = e instanceof Error ? e.message : '加载失败'
  } finally {
    loading.value = false
  }
}

const privacyText: Record<number, string> = { 0: '精确坐标', 1: '模糊显示 500m', 2: '位置隐藏' }

onMounted(() => {
  load()
  if (store.isLoggedIn && !store.me) {
    store.fetchMe()
  }
})
</script>

<template>
  <div v-if="loading" class="state"><p class="state-hint">加载中…</p></div>
  <div v-else-if="error" class="state">
    <p class="state-title">{{ error }}</p>
    <RouterLink class="btn" to="/spots">返回机位地图</RouterLink>
  </div>

  <div v-else-if="spot">
    <div class="card" style="padding: 18px 20px; display: flex; align-items: center; justify-content: space-between; gap: 16px">
      <div>
        <h1 class="page-title">{{ spot.name }}</h1>
        <div style="margin-top: 6px; display: flex; gap: 6px; flex-wrap: wrap">
          <span class="tag">{{ spot.city }}</span>
          <span v-if="spot.theme" class="tag">{{ spot.theme }}</span>
          <span class="pill">{{ privacyText[spot.privacy] || '模糊显示' }}</span>
        </div>
      </div>
      <div style="display: flex; gap: 8px">
        <RouterLink :to="{ path: '/publish', query: { spotId: spot.id } }" class="btn btn-primary btn-sm">在这里发作品</RouterLink>
        <RouterLink to="/spots" class="btn btn-sm">返回地图</RouterLink>
        <button v-if="canDelete" class="btn btn-sm btn-danger" :disabled="deleting" @click="removeSpot">
          {{ deleting ? '删除中…' : '删除机位' }}
        </button>
      </div>
    </div>

    <div style="display: flex; gap: 16px; margin-top: 14px; align-items: flex-start">
      <div class="card" style="flex: 1; padding: 16px 18px">
        <h3 class="section-title" style="margin-top: 0">机位信息</h3>
        <div class="info-grid">
          <div><div class="muted small">最佳时段</div>{{ spot.bestTime || '—' }}</div>
          <div><div class="muted small">最佳季节</div>{{ spot.bestSeason || '—' }}</div>
          <div><div class="muted small">朝向</div>{{ spot.orientation || '—' }}</div>
          <div><div class="muted small">到达难度</div>{{ '★'.repeat(spot.difficulty || 1) }}{{ '☆'.repeat(Math.max(0, 5 - (spot.difficulty || 1))) }}</div>
          <div><div class="muted small">到达方式</div>{{ spot.access || '—' }}</div>
          <div><div class="muted small">坐标（脱敏后）</div>
            <template v-if="spot.lat !== null && spot.lng !== null">{{ spot.lat }}, {{ spot.lng }}</template>
            <template v-else>已隐藏</template>
          </div>
        </div>
        <div v-if="spot.tips" class="tips">⚠ 注意事项：{{ spot.tips }}</div>
      </div>

      <div class="card" style="width: 320px; flex: none; padding: 14px">
        <h3 class="section-title" style="margin-top: 0">位置</h3>
        <img v-if="spot.coverUrl" :src="spot.coverUrl" :alt="spot.name" style="width: 100%; height: 150px; object-fit: cover; border-radius: 10px" />
        <div v-else class="spot-cover-empty muted small">暂无封面</div>
        <div class="muted small" style="margin-top: 8px">{{ spot.province || '' }} {{ spot.city }} · 坐标按隐私档脱敏</div>
      </div>
    </div>

    <div style="margin-top: 18px">
      <div class="between">
        <h3 class="section-title" style="margin: 0">这里的样片 <span class="muted small">{{ spot.photoCount }} 张</span></h3>
      </div>
      <div v-if="spot.photos.length === 0" class="state">
        <p class="state-hint">这个机位还没有作品，来发第一张吧</p>
        <RouterLink :to="{ path: '/publish', query: { spotId: spot.id } }" class="btn btn-primary btn-sm">发布作品</RouterLink>
      </div>
      <div v-else class="grid3" style="margin-top: 12px">
        <PhotoCard v-for="p in spot.photos" :key="p.id" :photo="p" />
      </div>
    </div>
  </div>
</template>

<style scoped>
.info-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 12px 18px; font-size: 13px; }
.tips { margin-top: 14px; background: #fff7ed; border: 1px solid #fed7aa; border-radius: 10px; padding: 9px 12px; font-size: 12.5px; color: #9a3412; }
.spot-cover-empty { height: 150px; border-radius: 10px; display: flex; align-items: center; justify-content: center; background: #f1f5f9; }
</style>
