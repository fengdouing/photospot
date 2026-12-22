<script setup lang="ts">
import { computed, onBeforeUnmount, ref } from 'vue'
import { useRouter } from 'vue-router'
import { acceptPlan, planStream } from '@/api/agent'
import type { AgentStep, PlanResult } from '@/api/agent'
import AgentStepItem from '@/components/AgentStep.vue'
import { useUserStore } from '@/stores/user'

const store = useUserStore()
const router = useRouter()

type Status = 'idle' | 'loading' | 'done' | 'error'

const query = ref('')
const city = ref('')
const status = ref<Status>('idle')
const steps = ref<AgentStep[]>([])
const plan = ref<PlanResult | null>(null)
const errorMsg = ref('')
const accepted = ref(false)
const accepting = ref(false)

let controller: AbortController | null = null

/** 快捷补充标签：点一下就把这句加到输入框后面 */
const QUICK_TAGS = ['有2小时', '想拍夜景', '别太难走', '周六下午', '想拍日落']

/** 初始引导里的示例问法 */
const EXAMPLES = [
  '周六下午在陆家嘴，有2小时，想拍城市夜景，别太难走',
  '周日傍晚去西湖，想拍日落，一小时，轻松一点',
  '想去外滩拍日出，早上六点，两个小时'
]

const canSubmit = computed(() => query.value.trim().length >= 2 && status.value !== 'loading')

function addTag(tag: string) {
  if (query.value.includes(tag)) return
  query.value = (query.value.trim() + ' ' + tag).trim()
}

function useExample(text: string) {
  query.value = text
  start()
}

function reset() {
  abort()
  query.value = ''
  city.value = ''
  steps.value = []
  plan.value = null
  errorMsg.value = ''
  accepted.value = false
  status.value = 'idle'
}

function abort() {
  if (controller) {
    controller.abort()
    controller = null
  }
}

async function start() {
  const q = query.value.trim()
  if (q.length < 2) {
    errorMsg.value = '请先说说你什么时候、在哪、想拍什么（至少 2 个字）'
    return
  }
  if (!store.isLoggedIn) {
    router.push({ path: '/login', query: { redirect: '/plan' } })
    return
  }

  abort()
  controller = new AbortController()
  steps.value = []
  plan.value = null
  errorMsg.value = ''
  accepted.value = false
  status.value = 'loading'

  try {
    await planStream(
      q,
      city.value.trim() || undefined,
      {
        onStep: (s) => {
          // 同一个工具的 running → ok 用最新状态覆盖，避免时间线里出现两条
          const last = steps.value[steps.value.length - 1]
          if (last && last.tool === s.tool && last.status === 'running' && s.status !== 'running') {
            steps.value[steps.value.length - 1] = s
          } else {
            steps.value.push(s)
          }
        },
        onDone: (p) => {
          plan.value = p
          status.value = 'done'
        },
        onError: (e) => {
          errorMsg.value = e?.message || '规划失败，请稍后重试'
          status.value = 'error'
        }
      },
      controller.signal
    )
    // 流正常结束却没收到 done / error：说明连接被中断
    if (status.value === 'loading') {
      errorMsg.value = '连接中断，请重试'
      status.value = 'error'
    }
  } catch (e: any) {
    if (e?.name === 'AbortError') return
    errorMsg.value = e?.message || '规划失败，请稍后重试'
    status.value = 'error'
  }
}

async function accept() {
  if (!plan.value) return
  accepting.value = true
  try {
    await acceptPlan(plan.value.planId)
    accepted.value = true
  } catch (e: any) {
    errorMsg.value = e?.message || '采纳失败，请稍后重试'
  } finally {
    accepting.value = false
  }
}

function stars(difficulty: number | null | undefined) {
  const n = Math.max(0, Math.min(5, difficulty || 0))
  return '★'.repeat(n) + '☆'.repeat(5 - n)
}

onBeforeUnmount(abort)
</script>

<template>
  <div class="page-head">
    <div>
      <h1 class="page-title">机位规划 Agent</h1>
      <p class="muted small" style="margin: 6px 0 0">
        用一句话说清「什么时候 · 在哪 · 想拍什么」，Agent 会调用工具查机位、天气和作品，给你一条能直接走的路线。
      </p>
    </div>
  </div>

  <!-- 输入区 -->
  <div class="card input-card">
    <textarea
      v-model="query"
      class="field query-input"
      rows="3"
      maxlength="200"
      placeholder="例：周六下午在陆家嘴，有2小时，想拍城市夜景，别太难走"
      @keydown.ctrl.enter="start"
      @keydown.meta.enter="start"
    ></textarea>

    <div class="quick-row">
      <span class="muted small">快捷补充：</span>
      <button
        v-for="t in QUICK_TAGS"
        :key="t"
        class="chip"
        :class="{ on: query.includes(t) }"
        @click="addTag(t)"
      >
        {{ t }}
      </button>
    </div>

    <div class="input-row">
      <input v-model="city" class="field city-input" placeholder="城市（可留空，自动识别）" maxlength="20" />
      <button class="btn btn-primary" :disabled="!canSubmit" @click="start">
        {{ status === 'loading' ? '规划中…' : '开始规划' }}
      </button>
      <button v-if="status !== 'idle'" class="btn" :disabled="status === 'loading'" @click="reset">清空</button>
    </div>
    <p class="muted small" style="margin: 8px 0 0">Ctrl / Cmd + Enter 也可以开始 · 每个账号每天 20 次</p>
  </div>

  <!-- 下半部分：左侧步骤时间线 + 右侧计划卡片 -->
  <div v-if="status !== 'idle'" class="plan-body">
    <aside class="card timeline">
      <div class="timeline-title">执行过程</div>
      <AgentStepItem v-for="(s, i) in steps" :key="i" :step="s" />
      <div v-if="steps.length === 0" class="muted small">正在理解你的需求…</div>
    </aside>

    <section class="plan-main">
      <!-- 出错 -->
      <div v-if="status === 'error'" class="card state">
        <p class="state-title">{{ errorMsg || '规划失败' }}</p>
        <p class="state-hint">可以换个说法再试一次</p>
        <button class="btn btn-primary" @click="start">重试</button>
      </div>

      <!-- 加载中 -->
      <div v-else-if="status === 'loading'" class="card state">
        <div class="pcover skeleton" style="height: 90px; border-radius: 10px"></div>
        <p class="state-title" style="margin-top: 14px">正在规划路线…</p>
        <p class="state-hint">最多 30 秒；模型超时会自动切换成规则模式</p>
      </div>

      <!-- 结果 -->
      <template v-else-if="plan">
        <div class="card summary-card">
          <div class="between">
            <div>
              <div class="summary-text">{{ plan.summary }}</div>
              <div class="muted small" style="margin-top: 4px">
                耗时 {{ (plan.costMs / 1000).toFixed(1) }}s
                <template v-if="plan.weather?.available">
                  · {{ plan.weather.text }} · 日落 {{ plan.weather.sunset }}
                </template>
              </div>
            </div>
            <div class="summary-right">
              <span v-if="plan.fallback" class="pill warn">规则模式</span>
              <button class="btn btn-sm" :disabled="accepted || accepting" @click="accept">
                {{ accepted ? '已采纳' : '采纳这条路线' }}
              </button>
            </div>
          </div>
          <p v-if="plan.weather?.available && plan.weather?.suggestion" class="weather-tip">
            ☀ {{ plan.weather.suggestion }}
          </p>
          <p v-else-if="plan.weather?.note" class="muted small" style="margin: 8px 0 0">{{ plan.weather.note }}</p>
        </div>

        <div v-if="plan.stops.length === 0" class="card state">
          <p class="state-title">没有找到合适的机位</p>
          <p class="state-hint">换个城市或题材试试，或者去「机位」页新建一个</p>
        </div>

        <article v-for="s in plan.stops" :key="s.spotId" class="card stop">
          <div class="stop-head">
            <span class="stop-order">{{ s.order }}</span>
            <RouterLink :to="`/spot/${s.spotId}`" class="stop-name">{{ s.spotName }}</RouterLink>
            <span class="pill">{{ s.arriveAt }} 到达 · 停留 {{ s.stayMinutes }} 分钟</span>
            <span v-if="s.bestTime" class="pill">最佳：{{ s.bestTime }}</span>
            <span v-if="s.orientation" class="pill">朝向 {{ s.orientation }}</span>
            <span class="stars" :title="`到达难度 ${s.difficulty ?? 0}/5`">{{ stars(s.difficulty) }}</span>
          </div>
          <p class="stop-reason">{{ s.reason }}</p>
          <p class="stop-tip">📷 {{ s.paramsTip }}</p>
          <div v-if="s.refPhotos && s.refPhotos.length" class="refs">
            <RouterLink v-for="r in s.refPhotos" :key="r.photoId" :to="`/photo/${r.photoId}`" class="ref">
              <img v-if="r.coverUrl" :src="r.coverUrl" :alt="r.title" />
              <span class="ref-title">{{ r.title }}</span>
            </RouterLink>
          </div>
        </article>
      </template>
    </section>
  </div>

  <!-- 初始引导 -->
  <div v-else class="card intro">
    <div class="intro-title">试试这几种说法</div>
    <button v-for="ex in EXAMPLES" :key="ex" class="intro-example" @click="useExample(ex)">{{ ex }}</button>
    <p class="muted small" style="margin: 12px 0 0">
      小提示：说清「时间 + 地点 + 题材 + 时长」效果最好；说“别太难走”会把机位难度限制在 2 以内。
    </p>
  </div>
</template>

<style scoped>
.input-card {
  padding: 16px;
}
.query-input {
  min-height: 78px;
}
.quick-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
  margin: 10px 0;
}
.quick-row .chip {
  margin-right: 0;
}
.input-row {
  display: flex;
  align-items: center;
  gap: 8px;
}
.city-input {
  max-width: 240px;
}
.plan-body {
  display: grid;
  grid-template-columns: 270px minmax(0, 1fr);
  gap: 16px;
  margin-top: 16px;
  align-items: start;
}
@media (max-width: 860px) {
  .plan-body {
    grid-template-columns: 1fr;
  }
}
.timeline {
  padding: 14px 16px;
}
.timeline-title {
  font-size: 13px;
  font-weight: 700;
  color: var(--sub);
  margin-bottom: 6px;
}
.plan-main {
  display: flex;
  flex-direction: column;
  gap: 12px;
  min-width: 0;
}
.summary-card {
  padding: 14px 16px;
}
.summary-text {
  font-weight: 700;
  font-size: 15px;
}
.summary-right {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: none;
}
.weather-tip {
  margin: 8px 0 0;
  font-size: 13px;
  color: #b45309;
}
.stop {
  padding: 14px 16px;
}
.stop-head {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}
.stop-order {
  width: 22px;
  height: 22px;
  border-radius: 50%;
  background: var(--brand);
  color: #fff;
  font-size: 12px;
  font-weight: 700;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex: none;
}
.stop-name {
  font-weight: 700;
  font-size: 15px;
}
.stop-name:hover {
  color: var(--brand);
}
.stars {
  margin-left: auto;
  color: #f59e0b;
  font-size: 13px;
  letter-spacing: 1px;
}
.stop-reason {
  margin: 8px 0 4px;
  font-size: 13px;
  color: var(--sub);
}
.stop-tip {
  margin: 0;
  font-size: 13px;
}
.refs {
  display: flex;
  gap: 8px;
  margin-top: 10px;
  flex-wrap: wrap;
}
.ref {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  border: 1px solid var(--line);
  border-radius: 10px;
  padding: 4px 8px 4px 4px;
}
.ref img {
  width: 44px;
  height: 32px;
  object-fit: cover;
  border-radius: 6px;
  display: block;
}
.ref-title {
  font-size: 12px;
  color: var(--sub);
}
.intro {
  padding: 16px;
  margin-top: 16px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.intro-title {
  font-size: 13px;
  font-weight: 700;
  color: var(--sub);
}
.intro-example {
  text-align: left;
  border: 1px dashed var(--line);
  background: #fff;
  border-radius: 10px;
  padding: 9px 12px;
  cursor: pointer;
  color: var(--ink);
  font-size: 13px;
}
.intro-example:hover {
  border-color: var(--brand);
  color: var(--brand);
}
</style>