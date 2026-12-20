import request from '@/utils/request'
import type { PhotoCard } from './photo'

export interface SpotCard {
  id: string
  creatorId: string | null
  name: string
  city: string
  province: string | null
  theme: string | null
  lat: number | null
  lng: number | null
  privacy: number
  photoCount: number
  bestTime: string | null
  bestSeason: string | null
  orientation: string | null
  difficulty: number | null
  access: string | null
  tips: string | null
  coverKey: string | null
  coverUrl: string | null
}

export interface SpotDetail extends SpotCard {
  photos: PhotoCard[]
}

export interface SpotCreatePayload {
  name: string
  city: string
  province?: string
  lat: number
  lng: number
  theme?: string
  privacy?: number
  bestTime?: string
  bestSeason?: string
  orientation?: string
  difficulty?: number
  access?: string
  tips?: string
  coverAssetId?: string | number
}

export function listSpots(params?: { city?: string; theme?: string; limit?: number }): Promise<SpotCard[]> {
  return request.get('/spots', { params }) as unknown as Promise<SpotCard[]>
}

export function getSpot(id: string): Promise<SpotDetail> {
  return request.get(`/spots/${id}`) as unknown as Promise<SpotDetail>
}

export function createSpot(payload: SpotCreatePayload): Promise<string> {
  return request.post('/spots', payload) as unknown as Promise<string>
}

/** 删除机位（仅创建者可用，软删除） */
export function deleteSpot(id: string): Promise<void> {
  return request.delete(`/spots/${id}`) as unknown as Promise<void>
}
