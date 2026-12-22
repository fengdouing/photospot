import request from '@/utils/request'

/** 参考作品（规划卡片里的小缩略图） */
export interface PhotoRef {
  photoId: string
  title: string
  coverUrl: string | null
}

/** 规划路线里的一站（一个机位） */
export interface PlanStop {
  order: number
  spotId: string
  spotName: string
  arriveAt: string
  stayMinutes: number
  bestTime: string | null
  orientation: string | null
  difficulty: number | null
  reason: string
  paramsTip: string
  refPhotos: PhotoRef[]
}

/** 天气（拿不到时 available=false） */
export interface WeatherInfo {
  available: boolean
  text?: string
  tempMin?: number
  tempMax?: number
  sunset?: string
  suggestion?: string
  note?: string
}

/** 规划结果 */
export interface PlanResult {
  planId: string
  summary: string
  weather: WeatherInfo | null
  stops: PlanStop[]
  fallback: boolean
  costMs: number
}

/** SSE 推来的一条步骤 */
export interface AgentStep {
  step: number
  tool: string
  status: 'running' | 'ok' | 'fail'
  text: string
}

/** 同步规划（POST /api/v1/agent/plan） */
export function planAgent(query: string, city?: string): Promise<PlanResult> {
  return request.post('/agent/plan', { query, city: city || undefined }) as unknown as Promise<PlanResult>
}

/** 采纳某次规划 */
export function acceptPlan(planId: string): Promise<void> {
  return request.post(`/agent/plan/${planId}/accept`) as unknown as Promise<void>
}

export interface StreamHandlers {
  onStep?: (step: AgentStep) => void
  onDone?: (plan: PlanResult) => void
  onError?: (err: { code: number; message: string }) => void
}

const TOKEN_KEY = 'photospot_token'

/**
 * SSE 流式规划。
 * EventSource 不能自定义 Authorization 请求头，所以这里用 fetch + ReadableStream 自己解析 SSE。
 */
export async function planStream(
  query: string,
  city: string | undefined,
  handlers: StreamHandlers,
  signal?: AbortSignal
): Promise<void> {
  const token = localStorage.getItem(TOKEN_KEY)
  const qs = new URLSearchParams({ q: query })
  if (city) qs.set('city', city)

  const resp = await fetch(`/api/v1/agent/plan/stream?${qs.toString()}`, {
    method: 'GET',
    headers: token ? { Authorization: `Bearer ${token}` } : undefined,
    signal
  })

  if (resp.status === 401) {
    throw new Error('请先登录后再使用机位规划')
  }
  if (!resp.ok || !resp.body) {
    let msg = '规划服务暂时不可用'
    try {
      const j = await resp.json()
      if (j && j.message) msg = j.message
    } catch {
      /* 不是 JSON 就用默认文案 */
    }
    throw new Error(msg)
  }

  const reader = resp.body.getReader()
  const decoder = new TextDecoder('utf-8')
  let buffer = ''

  const dispatch = (raw: string) => {
    let event = 'message'
    let data = ''
    for (const line of raw.split('\n')) {
      if (line.startsWith('event:')) event = line.slice(6).trim()
      else if (line.startsWith('data:')) data += line.slice(5).trim()
    }
    if (!data) return
    let payload: any
    try {
      payload = JSON.parse(data)
    } catch {
      return
    }
    if (event === 'step') handlers.onStep?.(payload as AgentStep)
    else if (event === 'done') handlers.onDone?.(payload as PlanResult)
    else if (event === 'error') handlers.onError?.(payload)
  }

  for (;;) {
    const { value, done } = await reader.read()
    if (done) break
    buffer += decoder.decode(value, { stream: true }).replace(/\r\n/g, '\n')
    let idx = buffer.indexOf('\n\n')
    while (idx >= 0) {
      dispatch(buffer.slice(0, idx))
      buffer = buffer.slice(idx + 2)
      idx = buffer.indexOf('\n\n')
    }
  }
  // 收尾：可能还有一帧没以空行结尾
  if (buffer.trim()) dispatch(buffer)
}