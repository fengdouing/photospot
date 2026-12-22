<script setup lang="ts">
import type { AgentStep } from '@/api/agent'

/** 一条 Agent 步骤：图标 + 文案 + running/ok/fail 三种状态 */
defineProps<{ step: AgentStep }>()
</script>

<template>
  <div class="astep" :class="step.status">
    <span class="astep-icon">
      <template v-if="step.status === 'running'">◌</template>
      <template v-else-if="step.status === 'ok'">✓</template>
      <template v-else>✕</template>
    </span>
    <span class="astep-text">{{ step.text }}</span>
  </div>
</template>

<style scoped>
.astep {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 6px 0;
  font-size: 13px;
  line-height: 1.5;
}
.astep-icon {
  flex: none;
  width: 18px;
  height: 18px;
  margin-top: 1px;
  border-radius: 50%;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 11px;
  font-weight: 700;
  background: #eef2f7;
  color: #94a3b8;
}
.astep-text {
  flex: 1;
  min-width: 0;
  color: #334155;
  word-break: break-word;
}
.astep.running .astep-icon {
  background: #eef4ff;
  color: #2563eb;
  animation: astep-spin 1s linear infinite;
}
.astep.running .astep-text {
  color: #2563eb;
}
.astep.ok .astep-icon {
  background: #dcfce7;
  color: #15803d;
}
.astep.fail .astep-icon {
  background: #fef3c7;
  color: #b45309;
}
.astep.fail .astep-text {
  color: #b45309;
}
@keyframes astep-spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}
</style>