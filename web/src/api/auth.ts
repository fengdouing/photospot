import request from '@/utils/request'

export interface UserMe {
  id: string
  username: string
  nickname: string
  avatarUrl: string | null
  bio: string | null
  city: string | null
  role: string
  followerCount: number
  followingCount: number
  photoCount: number
}

export interface LoginResult {
  token: string
  tokenType: string
  expiresIn: number
  user: UserMe
}

export interface RegisterPayload {
  username: string
  password: string
  nickname?: string
  email?: string
}

export function login(payload: { username: string; password: string }): Promise<LoginResult> {
  return request.post('/auth/login', payload) as unknown as Promise<LoginResult>
}

export function register(payload: RegisterPayload): Promise<UserMe> {
  return request.post('/auth/register', payload) as unknown as Promise<UserMe>
}

export function getMe(): Promise<UserMe> {
  return request.get('/auth/me') as unknown as Promise<UserMe>
}
