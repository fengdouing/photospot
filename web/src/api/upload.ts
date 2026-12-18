import request from '@/utils/request'

export interface UploadResult {
  assetId: string
  url: string
  width: number | null
  height: number | null
  md5: string
}

export function uploadImage(file: File): Promise<UploadResult> {
  const form = new FormData()
  form.append('file', file)
  return request.post('/uploads', form, {
    headers: { 'Content-Type': 'multipart/form-data' }
  }) as unknown as Promise<UploadResult>
}
