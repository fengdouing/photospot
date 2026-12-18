import request from '@/utils/request'
import type { PhotoCard } from './photo'

export interface UserProfile {
  id: string
  nickname: string
  avatarUrl: string | null
  bio: string | null
  city: string | null
  role: string
  followerCount: number
  followingCount: number
  photoCount: number
  following: boolean
  self: boolean
}

export interface MyPhoto {
  id: string
  title: string
  theme: string | null
  city: string | null
  likeCount: number
  commentCount: number
  status: number
  coverKey: string | null
  coverUrl: string | null
  publishedAt: string | null
}

export interface FollowResult {
  following: boolean
  followerCount: number
}

export function getUser(id: string): Promise<UserProfile> {
  return request.get(`/users/${id}`) as unknown as Promise<UserProfile>
}

export function getUserPhotos(id: string, limit = 24): Promise<PhotoCard[]> {
  return request.get(`/users/${id}/photos`, { params: { limit } }) as unknown as Promise<PhotoCard[]>
}

export function followUser(id: string): Promise<FollowResult> {
  return request.post(`/users/${id}/follow`) as unknown as Promise<FollowResult>
}

export function unfollowUser(id: string): Promise<FollowResult> {
  return request.delete(`/users/${id}/follow`) as unknown as Promise<FollowResult>
}

export function getMyPhotos(): Promise<MyPhoto[]> {
  return request.get('/me/photos') as unknown as Promise<MyPhoto[]>
}
