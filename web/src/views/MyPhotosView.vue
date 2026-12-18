<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { deletePhoto } from '@/api/photo'
import { getMyPhotos, type MyPhoto } from '@/api/user'

const list = ref<MyPhoto[]>([])
const loading = ref(true)
const error = ref('')

async function load() {
  loading.value = true
  error.value = ''
  try {
    list.value = await getMyPhotos()
  } catch (e) {
    error.value = e instanceof Error ? e.message : '加载失败'
  } finally {
    loading.value = false
  }
}

async function remove(id: string) {
  if (!confirm('确定删除这张作品吗？删除后将从首页消失。')) return
  try {
    await deletePhoto(id)
    await load()
  } catch (e) {
    alert(e instanceof Error ? e.message : '删除失败')
  }
}

const statusText: Record<number, string> = { 0: '草稿', 1: '待审', 2: '已发布', 3: '驳回', 4: '隐藏', 5: '已删除' }

onMounted(load)
</script>

<template>
  <div class="page-head">
    <h1 class="page-title">我的作品</h1>
    <RouterLink to="/publish" class="btn btn-primary">＋ 发布新作品</RouterLink>
  </div>

  <div v-if="loading" class="state"><p class="state-hint">加载中…</p></div>
  <div v-else-if="error" class="state">
    <p class="state-title">{{ error }}</p>
    <button class="btn" @click="load">重试</button>
  </div>
  <div v-else-if="list.length === 0" class="state">
    <p class="state-title">还没有作品</p>
    <p class="state-hint">发布第一张照片，这里就会显示出来</p>
    <RouterLink to="/publish" class="btn btn-primary">发布作品</RouterLink>
  </div>

  <div v-else class="card" style="overflow: hidden">
    <table class="my-table">
      <thead>
        <tr>
          <th>封面</th><th>标题</th><th>状态</th><th>点赞</th><th>评论</th><th>发布时间</th><th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="p in list" :key="p.id">
          <td>
            <RouterLink :to="`/photo/${p.id}`">
              <img v-if="p.coverUrl" :src="p.coverUrl" :alt="p.title" class="my-cover" />
              <span v-else class="my-cover my-cover-empty"></span>
            </RouterLink>
          </td>
          <td><RouterLink :to="`/photo/${p.id}`" style="font-weight: 700">{{ p.title }}</RouterLink></td>
          <td><span class="pill" :class="p.status === 2 ? 'ok' : 'warn'">{{ statusText[p.status] || '—' }}</span></td>
          <td>♥ {{ p.likeCount }}</td>
          <td>💬 {{ p.commentCount }}</td>
          <td class="muted small">{{ p.publishedAt || '—' }}</td>
          <td>
            <RouterLink :to="`/photo/${p.id}`" class="btn btn-sm">查看</RouterLink>
            <button class="btn btn-sm btn-danger" style="margin-left: 6px" @click="remove(p.id)">删除</button>
          </td>
        </tr>
      </tbody>
    </table>
  </div>
  <div class="muted small" style="margin-top: 10px">共 {{ list.length }} 条 · 删除为软删除</div>
</template>

<style scoped>
.my-table { width: 100%; border-collapse: collapse; font-size: 13px; }
.my-table th { text-align: left; background: #f8fafc; color: var(--sub); font-size: 12px; padding: 10px 12px; }
.my-table td { padding: 10px 12px; border-top: 1px solid #eef2f7; vertical-align: middle; }
.my-cover { width: 64px; height: 44px; object-fit: cover; border-radius: 8px; display: block; background: linear-gradient(135deg, #dbeafe, #fef3c7); }
.my-cover-empty { display: inline-block; }
</style>
