<script setup lang="ts">
defineProps<{
  url?: string | null
  name?: string | null
  size?: number
}>()
</script>

<template>
  <span
    class="avatar"
    :style="{
      width: (size || 32) + 'px',
      height: (size || 32) + 'px',
      fontSize: Math.round((size || 32) * 0.42) + 'px'
    }"
  >
    <img v-if="url" :src="url" :alt="name || 'avatar'" />
    <template v-else>{{ (name || '影').slice(0, 1) }}</template>
  </span>
</template>
