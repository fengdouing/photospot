<script setup lang="ts">
import type { PhotoCard as PhotoCardType } from '@/api/photo'
import Avatar from './Avatar.vue'

defineProps<{ photo: PhotoCardType }>()

function onImgError(e: Event) {
  ;(e.target as HTMLImageElement).style.visibility = 'hidden'
}
</script>

<template>
  <RouterLink :to="`/photo/${photo.id}`" class="pcard card">
    <div class="pcover">
      <img
        v-if="photo.coverUrl"
        :src="photo.coverUrl"
        :alt="photo.title"
        loading="lazy"
        @error="onImgError"
      />
      <div v-else class="pcover-empty">暂无封面</div>
    </div>
    <div class="pbody">
      <div class="ptitle">{{ photo.title }}</div>
      <div class="pmeta">
        <Avatar :url="photo.authorAvatar" :name="photo.authorName" :size="20" />
        <span class="ellipsis">{{ photo.authorName || '匿名' }}</span>
        <template v-if="photo.spotName">
          <span class="dot">·</span>
          <span class="ellipsis">{{ photo.spotName }}</span>
        </template>
      </div>
      <div class="pfoot">
        <span v-if="photo.theme" class="tag">{{ photo.theme }}</span>
        <span v-if="photo.city" class="muted small">{{ photo.city }}</span>
        <span class="like">♥ {{ photo.likeCount }}</span>
      </div>
    </div>
  </RouterLink>
</template>
