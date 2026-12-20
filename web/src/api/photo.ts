import request from '@/utils/request'

export interface PhotoCard {
  id: string
  title: string
  theme: string | null
  city: string | null
  likeCount: number
  coverKey: string | null
  coverUrl: string | null
  publishedAt: string | null
  authorId: string | null
  authorName: string | null
  authorAvatar: string | null
  spotId: string | null
  spotName: string | null
}

export interface PhotoImage {
  assetId: string
  url: string
}

export interface AuthorInfo {
  id: string
  nickname: string
  avatarUrl: string | null
  following: boolean
}

export interface SpotBrief {
  id: string
  name: string
  city: string
}

export interface PhotoDetail {
  id: string
  title: string
  caption: string | null
  theme: string | null
  city: string | null
  shotAt: string | null
  privacy: number
  status: number
  likeCount: number
  favCount: number
  commentCount: number
  viewCount: number
  publishedAt: string | null
  author: AuthorInfo | null
  spot: SpotBrief | null
  focalLen: number | null
  aperture: number | null
  shutter: string | null
  iso: number | null
  coverUrl: string | null
  images: PhotoImage[]
  liked: boolean
  isAuthor: boolean
  screenshot?: boolean | null
}

export interface CommentItem {
  id: string
  userId: string
  nickname: string | null
  avatarUrl: string | null
  parentId: string | null
  content: string
  likeCount: number
  replyCount: number
  createdAt: string
}

export interface LikeResult {
  liked: boolean
  likeCount: number
}

export interface PhotoCreatePayload {
  title: string
  caption?: string
  theme?: string
  city?: string
  spotId?: string | number | null
  coverAssetId?: string | number | null
  assetIds?: Array<string | number>
  privacy?: number
  shotAt?: string | null
  focalLen?: number | null
  aperture?: number | null
  shutter?: string | null
  iso?: number | null
  screenshot?: boolean
}

export function listPhotos(limit = 20): Promise<PhotoCard[]> {
  return request.get('/photos', { params: { limit } }) as unknown as Promise<PhotoCard[]>
}

export function getFeed(tab: 'latest' | 'following', limit = 20): Promise<PhotoCard[]> {
  return request.get('/feed', { params: { tab, limit } }) as unknown as Promise<PhotoCard[]>
}

export function searchPhotos(q: string, limit = 24): Promise<PhotoCard[]> {
  return request.get('/photos', { params: { q, limit } }) as unknown as Promise<PhotoCard[]>
}
export function getPhoto(id: string): Promise<PhotoDetail> {
  return request.get(`/photos/${id}`) as unknown as Promise<PhotoDetail>
}

export function createPhoto(payload: PhotoCreatePayload): Promise<string> {
  return request.post('/photos', payload) as unknown as Promise<string>
}

export function deletePhoto(id: string): Promise<void> {
  return request.delete(`/photos/${id}`) as unknown as Promise<void>
}

export function likePhoto(id: string): Promise<LikeResult> {
  return request.post(`/photos/${id}/like`) as unknown as Promise<LikeResult>
}

export function unlikePhoto(id: string): Promise<LikeResult> {
  return request.delete(`/photos/${id}/like`) as unknown as Promise<LikeResult>
}

export function listComments(photoId: string, limit = 50): Promise<CommentItem[]> {
  return request.get(`/photos/${photoId}/comments`, { params: { limit } }) as unknown as Promise<CommentItem[]>
}

export function addComment(photoId: string, content: string, parentId?: string): Promise<string> {
  return request.post(`/photos/${photoId}/comments`, { content, parentId }) as unknown as Promise<string>
}
