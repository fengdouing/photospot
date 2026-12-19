import AMapLoader from '@amap/amap-jsapi-loader'

const KEY = import.meta.env.VITE_AMAP_KEY || ''
const SECURITY_CODE = import.meta.env.VITE_AMAP_SECURITY_CODE || ''

/** 是否配置了高德 Key（没配就自动用示意地图兜底） */
export const hasAmapKey = !!KEY

let loading: Promise<any> | null = null

/**
 * 加载高德 JS API 2.0。
 * 注意：securityJsCode 必须在加载脚本前挂到 window._AMapSecurityConfig 上。
 */
export function loadAmap(): Promise<any> {
  if (!KEY) {
    return Promise.reject(new Error('未配置 VITE_AMAP_KEY'))
  }
  if (!loading) {
    ;(window as any)._AMapSecurityConfig = { securityJsCode: SECURITY_CODE }
    loading = AMapLoader.load({
      key: KEY,
      version: '2.0',
      plugins: []
    })
  }
  return loading
}
