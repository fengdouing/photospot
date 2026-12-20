<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  addComment,
  deletePhoto,
  getPhoto,
  likePhoto,
  listComments,
  unlikePhoto,
  type CommentItem,
  type PhotoDetail
} from '@/api/photo'
import { followUser, unfollowUser } from '@/api/user'
import { useUserStore } from '@/stores/user'
import Avatar from '@/components/Avatar.vue'

const route = useRoute()
const router = useRouter()
const store = useUserStore()
const id = String(route.params.id)

const photo = ref<PhotoDetail | null>(null)
const comments = ref<CommentItem[]>([])
const loading = ref(true)
const error = ref('')
const activeImg = ref(0)
const commentText = ref('')
const commentBusy = ref(false)
const likeBusy = ref(false)
const followBusy = ref(false)
const deleting = ref(false)
const copied = ref(false)

async function load() {
  loading.value = true
  error.value = ''
  try {
    photo.value = await getPhoto(id)
    comments.value = await listComments(id, 50)
  } catch (e) {
    error.value = e instanceof Error ? e.message : '加载失败'
  } finally {
    loading.value = false
  }
}

async function removePhoto() {
  if (!photo.value || deleting.value) return
  if (!confirm(`确定删除作品「${photo.value.title}」吗？\n删除后将从首页、机位样片墙和你的作品列表中消失。`)) return
  deleting.value = true
  try {
    await deletePhoto(photo.value.id)
    router.replace('/me/photos')
  } catch (e) {
    alert(e instanceof Error ? e.message : '删除失败')
  } finally {
    deleting.value = false
  }
}

async function toggleLike() {
  if (!photo.value || likeBusy.value) return
  if (!store.isLoggedIn) {
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  likeBusy.value = true
  try {
    const res = photo.value.liked ? await unlikePhoto(id) : await likePhoto(id)
    photo.value.liked = res.liked
    photo.value.likeCount = res.likeCount
  } catch (e) {
    alert(e instanceof Error ? e.message : '操作失败')
  } finally {
    likeBusy.value = false
  }
}

async function toggleFollow() {
  if (!photo.value?.author || followBusy.value) return
  if (!store.isLoggedIn) {
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  followBusy.value = true
  try {
    const authorId = photo.value.author.id
    const res = photo.value.author.following ? await unfollowUser(authorId) : await followUser(authorId)
    photo.value.author.following = res.following
  } catch (e) {
    alert(e instanceof Error ? e.message : '操作失败')
  } finally {
    followBusy.value = false
  }
}

async function submitComment() {
  if (!commentText.value.trim() || commentBusy.value) return
  if (!store.isLoggedIn) {
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  commentBusy.value = true
  try {
    await addComment(id, commentText.value.trim())
    commentText.value = ''
    comments.value = await listComments(id, 50)
    if (photo.value) photo.value.commentCount = comments.value.length
  } catch (e) {
    alert(e instanceof Error ? e.message : '评论失败')
  } finally {
    commentBusy.value = false
  }
}

function share() {
  navigator.clipboard?.writeText(location.href).then(() => {
    copied.value = true
    setTimeout(() => (copied.value = false), 1500)
  })
}

const privacyText: Record<number, string> = { 0: '公开', 1: '仅关注者', 2: '私密' }

onMounted(load)
</script>

<template>
  <div v-if="loading" class="state">
    <p class="state-hint">加载中…</p>
  </div>

  <div v-else-if="error" class="state">
    <p class="state-title">{{ error }}</p>
    <button class="btn" @click="load">重试</button>
  </div>

  <div v-else-if="photo" style="display: flex; gap: 18px; align-items: flex-start">
    <!-- 左侧主区 -->
    <div style="flex: 1; min-width: 0">
      <div class="card" style="overflow: hidden">
        <img
          v-if="photo.images.length"
          :src="photo.images[activeImg]?.url || photo.coverUrl || ''"
          :alt="photo.title"
          style="width: 100%; max-height: 520px; object-fit: contain; background: #0f172a0a; display: block"
        />
        <div v-else-if="photo.coverUrl" style="background: #0f172a0a">
          <img :src="photo.coverUrl" :alt="photo.title" style="width: 100%; max-height: 520px; object-fit: contain; display: block" />
        </div>
      </div>

      <div v-if="photo.images.length > 1" class="thumb-row" style="margin-top: 10px">
        <img
          v-for="(img, i) in photo.images"
          :key="img.assetId"
          :src="img.url"
          :alt="`图 ${i + 1}`"
          class="detail-thumb"
          :class="{ on: i === activeImg }"
          @click="activeImg = i"
        />
      </div>

      <div class="between" style="margin-top: 14px; align-items: flex-start">
        <div>
          <h1 style="font-size: 20px">{{ photo.title }}</h1>
          <div class="muted small" style="margin-top: 4px">
            {{ photo.author?.nickname || '匿名' }} · {{ photo.publishedAt || '' }} · {{ photo.city || '' }}
            <span v-if="photo.privacy !== 0" class="pill warn" style="margin-left: 6px">{{ privacyText[photo.privacy] }}</span>
          </div>
        </div>
        <div style="display: flex; gap: 8px">
          <button class="btn btn-sm" :class="{ 'btn-primary': photo.liked }" :disabled="likeBusy" @click="toggleLike">
            ♥ {{ photo.likeCount }}
          </button>
          <button class="btn btn-sm" @click="share">{{ copied ? '已复制链接' : '↗ 分享' }}</button>
          <button v-if="photo.isAuthor" class="btn btn-sm btn-danger" :disabled="deleting" @click="removePhoto">
            {{ deleting ? '删除中…' : '删除作品' }}
          </button>
        </div>
      </div>

      <p v-if="photo.caption" style="margin: 10px 0 0; color: #334155">{{ photo.caption }}</p>
      <div v-if="photo.theme || photo.city" style="margin-top: 8px">
        <span v-if="photo.theme" class="tag">{{ photo.theme }}</span>
      </div>

      <!-- 评论区 -->
      <div class="card" style="margin-top: 16px; padding: 14px 16px">
        <div class="between" style="margin-bottom: 10px">
          <b>评论 {{ photo.commentCount }}</b>
          <span class="muted small">最新</span>
        </div>
        <div style="display: flex; gap: 8px">
          <input v-model="commentText" class="field" placeholder="说点什么…" @keyup.enter="submitComment" />
          <button class="btn btn-primary btn-sm" :disabled="commentBusy" @click="submitComment">发表</button>
        </div>

        <div v-if="comments.length === 0" class="muted small" style="margin-top: 12px">还没有评论，来说两句吧</div>
        <div v-for="c in comments" :key="c.id" class="comment-item">
          <Avatar :url="c.avatarUrl" :name="c.nickname" :size="28" />
          <div class="grow">
            <div style="font-size: 13px">
              <b>{{ c.nickname || '用户' }}</b>
              <span class="muted small" style="margin-left: 6px">{{ c.createdAt }}</span>
            </div>
            <div style="font-size: 13px; color: #334155">{{ c.content }}</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧栏 -->
    <div style="width: 320px; flex: none; display: flex; flex-direction: column; gap: 14px">
      <div v-if="photo.author" class="card" style="padding: 14px; display: flex; align-items: center; gap: 10px">
        <RouterLink :to="`/u/${photo.author.id}`" style="display: flex; align-items: center; gap: 10px; flex: 1; min-width: 0">
          <Avatar :url="photo.author.avatarUrl" :name="photo.author.nickname" :size="40" />
          <div class="grow">
            <div style="font-weight: 700" class="ellipsis">{{ photo.author.nickname }}</div>
            <div class="muted small">查看主页 →</div>
          </div>
        </RouterLink>
        <button
          v-if="!photo.isAuthor"
          class="btn btn-sm"
          :class="{ 'btn-primary': !photo.author.following }"
          :disabled="followBusy"
          @click="toggleFollow"
        >
          {{ photo.author.following ? '已关注' : '＋ 关注' }}
        </button>
      </div>

      <div class="card" style="padding: 14px">
        <h3 class="section-title" style="margin-top: 0">拍摄参数</h3>
        <div v-if="photo.focalLen || photo.aperture || photo.shutter || photo.iso" class="param-grid">
          <div><div class="muted small">焦段</div>{{ photo.focalLen ? photo.focalLen + 'mm' : '—' }}</div>
          <div><div class="muted small">光圈</div>{{ photo.aperture ? 'f/' + photo.aperture : '—' }}</div>
          <div><div class="muted small">快门</div>{{ photo.shutter || '—' }}</div>
          <div><div class="muted small">ISO</div>{{ photo.iso || '—' }}</div>
        </div>
        <div v-else class="muted small">{{ photo.screenshot ? '这是一张截图，无拍摄参数' : '暂无拍摄参数' }}</div>
      </div>

      <div v-if="photo.spot" class="card" style="padding: 14px">
        <h3 class="section-title" style="margin-top: 0">拍摄机位</h3>
        <div class="between">
          <div class="grow">
            <div style="font-weight: 700">{{ photo.spot.name }}</div>
            <div class="muted small">{{ photo.spot.city }} · 模糊显示</div>
          </div>
          <RouterLink :to="`/spot/${photo.spot.id}`" class="btn btn-sm">查看机位 →</RouterLink>
        </div>
      </div>

      <div class="card" style="padding: 14px">
        <div class="between">
          <span class="muted small">浏览</span><b>{{ photo.viewCount }}</b>
        </div>
        <div class="between" style="margin-top: 6px">
          <span class="muted small">评论</span><b>{{ photo.commentCount }}</b>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.thumb-row { display: flex; gap: 8px; flex-wrap: wrap; }
.detail-thumb { width: 78px; height: 58px; object-fit: cover; border-radius: 8px; cursor: pointer; border: 2px solid transparent; }
.detail-thumb.on { border-color: var(--brand); }
.comment-item { display: flex; gap: 10px; margin-top: 12px; }
.param-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 10px; font-size: 13px; }
</style>
