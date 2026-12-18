<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import type { PhotoCard as PhotoCardType } from '@/api/photo'
import { followUser, getUser, getUserPhotos, unfollowUser, type UserProfile } from '@/api/user'
import { useUserStore } from '@/stores/user'
import Avatar from '@/components/Avatar.vue'
import PhotoCard from '@/components/PhotoCard.vue'

const route = useRoute()
const router = useRouter()
const store = useUserStore()
const id = String(route.params.id)

const profile = ref<UserProfile | null>(null)
const photos = ref<PhotoCardType[]>([])
const loading = ref(true)
const error = ref('')
const followBusy = ref(false)

const roleText = computed(() => {
  const r = profile.value?.role
  if (r === 'CREATOR') return '摄影师'
  if (r === 'ADMIN') return '管理员'
  if (r === 'MODERATOR') return '版主'
  return '摄影爱好者'
})

async function load() {
  loading.value = true
  error.value = ''
  try {
    const [p, ps] = await Promise.all([getUser(id), getUserPhotos(id, 24)])
    profile.value = p
    photos.value = ps
  } catch (e) {
    error.value = e instanceof Error ? e.message : '加载失败'
  } finally {
    loading.value = false
  }
}

async function toggleFollow() {
  if (!profile.value || followBusy.value) return
  if (!store.isLoggedIn) {
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  followBusy.value = true
  try {
    const res = profile.value.following ? await unfollowUser(id) : await followUser(id)
    profile.value.following = res.following
    profile.value.followerCount = res.followerCount
  } catch (e) {
    alert(e instanceof Error ? e.message : '操作失败')
  } finally {
    followBusy.value = false
  }
}

onMounted(load)
</script>

<template>
  <div v-if="loading" class="state"><p class="state-hint">加载中…</p></div>
  <div v-else-if="error" class="state">
    <p class="state-title">{{ error }}</p>
    <button class="btn" @click="load">重试</button>
  </div>

  <div v-else-if="profile">
    <div class="profile-banner"></div>
    <div class="card profile-card">
      <Avatar :url="profile.avatarUrl" :name="profile.nickname" :size="72" />
      <div class="grow">
        <div style="font-size: 20px; font-weight: 800">
          {{ profile.nickname }}
          <span class="pill" style="vertical-align: middle">{{ roleText }}</span>
        </div>
        <div class="sub small" style="margin-top: 3px">
          <template v-if="profile.city">{{ profile.city }} · </template>{{ profile.bio || '这个人很低调，还没有写简介' }}
        </div>
      </div>
      <div class="stats">
        <div><b>{{ profile.photoCount }}</b><div class="muted small">作品</div></div>
        <div><b>{{ profile.followerCount }}</b><div class="muted small">粉丝</div></div>
        <div><b>{{ profile.followingCount }}</b><div class="muted small">关注</div></div>
      </div>
      <template v-if="profile.self">
        <RouterLink to="/me/photos" class="btn btn-primary btn-sm">我的作品</RouterLink>
      </template>
      <template v-else>
        <button
          class="btn btn-sm"
          :class="{ 'btn-primary': !profile.following }"
          :disabled="followBusy"
          @click="toggleFollow"
        >
          {{ profile.following ? '已关注' : '＋ 关注' }}
        </button>
      </template>
    </div>

    <div class="tabs" style="margin-top: 22px">
      <button class="on">作品</button>
    </div>

    <div v-if="photos.length === 0" class="state">
      <p class="state-hint">TA 还没有发布公开作品</p>
    </div>
    <div v-else class="grid3">
      <PhotoCard v-for="p in photos" :key="p.id" :photo="p" />
    </div>
  </div>
</template>

<style scoped>
.profile-banner { height: 118px; border-radius: 16px; background: linear-gradient(120deg, #1e3a8a, #2563eb 45%, #38bdf8); }
.profile-card { margin-top: -40px; padding: 16px 20px; display: flex; align-items: center; gap: 16px; }
.stats { display: flex; gap: 26px; text-align: center; }
</style>
