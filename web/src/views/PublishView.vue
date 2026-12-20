<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { createPhoto } from '@/api/photo'
import { uploadImage, type ExifInfo } from '@/api/upload'
import { createSpot, listSpots, type SpotCard } from '@/api/spot'

const router = useRouter()
const route = useRoute()

const title = ref('')
const caption = ref('')
const theme = ref('风光')
const city = ref('上海')
const privacy = ref(0)
const spots = ref<SpotCard[]>([])
const spotId = ref('')
const images = ref<Array<{ assetId: string; url: string; name: string }>>([])
const uploading = ref(false)
const submitting = ref(false)
const error = ref('')

// ---- 拍摄参数（曝光三要素）：EXIF 自动识别 + 手动修改 + 截图选项 ----
const exifParams = ref({ focalLen: '', aperture: '', shutter: '', iso: '' })
const exifStatus = ref<'none' | 'auto' | 'manual'>('none')
const exifCamera = ref('')
const shotAt = ref('')
const isScreenshot = ref(false)

function applyExif(exif: ExifInfo | null | undefined) {
  if (!exif) {
    exifStatus.value = 'manual'
    return
  }
  if (exif.hasExif) {
    exifStatus.value = 'auto'
    exifCamera.value = exif.camera || ''
    exifParams.value.focalLen = exif.focalLen != null ? String(exif.focalLen) : ''
    exifParams.value.aperture = exif.aperture != null ? String(exif.aperture) : ''
    exifParams.value.shutter = exif.shutter || ''
    exifParams.value.iso = exif.iso != null ? String(exif.iso) : ''
    shotAt.value = exif.shotAt || ''
    isScreenshot.value = false
  } else {
    exifStatus.value = 'manual'
  }
}

function onScreenshotChange() {
  if (isScreenshot.value) {
    exifParams.value = { focalLen: '', aperture: '', shutter: '', iso: '' }
    shotAt.value = ''
  }
}

const themes = ['风光', '人文', '街拍', '建筑', '夜景', '星空']
const showSpotForm = ref(false)
const newSpot = ref({ name: '', city: '上海', lat: '', lng: '', theme: '风光' })

onMounted(async () => {
  try {
    spots.value = await listSpots({ limit: 200 })
    if (route.query.spotId) {
      spotId.value = String(route.query.spotId)
    }
  } catch {
    /* 机位列表加载失败不影响发布 */
  }
})

async function onFiles(e: Event) {
  const input = e.target as HTMLInputElement
  const files = Array.from(input.files || [])
  if (!files.length) return
  error.value = ''
  uploading.value = true
  try {
    for (const f of files) {
      if (images.value.length >= 9) {
        error.value = '最多上传 9 张图片'
        break
      }
      const res = await uploadImage(f)
      const isFirst = images.value.length === 0
      if (!images.value.some((i) => i.assetId === res.assetId)) {
        images.value.push({ assetId: res.assetId, url: res.url, name: f.name })
        if (isFirst && !isScreenshot.value) {
          applyExif(res.exif)
        }
      }
    }
  } catch (err) {
    error.value = err instanceof Error ? err.message : '上传失败'
  } finally {
    uploading.value = false
    input.value = ''
  }
}

function removeImage(idx: number) {
  images.value.splice(idx, 1)
}

async function addSpot() {
  error.value = ''
  const s = newSpot.value
  if (!s.name.trim() || !s.city.trim() || !s.lat || !s.lng) {
    error.value = '请填写机位名、城市、经纬度'
    return
  }
  try {
    const id = await createSpot({
      name: s.name.trim(),
      city: s.city.trim(),
      lat: Number(s.lat),
      lng: Number(s.lng),
      theme: s.theme,
      privacy: 1
    })
    spots.value = await listSpots({ limit: 200 })
    spotId.value = String(id)
    showSpotForm.value = false
    newSpot.value = { name: '', city: '上海', lat: '', lng: '', theme: '风光' }
  } catch (err) {
    error.value = err instanceof Error ? err.message : '新建机位失败'
  }
}

async function submit() {
  error.value = ''
  if (!title.value.trim()) {
    error.value = '请填写标题'
    return
  }
  if (images.value.length === 0) {
    error.value = '请至少上传一张图片'
    return
  }
  submitting.value = true
  try {
    const id = await createPhoto({
      title: title.value.trim(),
      caption: caption.value.trim() || undefined,
      theme: theme.value,
      city: city.value.trim() || undefined,
      spotId: spotId.value ? Number(spotId.value) : null,
      coverAssetId: Number(images.value[0].assetId),
      assetIds: images.value.map((i) => Number(i.assetId)),
      privacy: privacy.value,
      focalLen: !isScreenshot.value && exifParams.value.focalLen !== '' ? Number(exifParams.value.focalLen) : null,
      aperture: !isScreenshot.value && exifParams.value.aperture !== '' ? Number(exifParams.value.aperture) : null,
      shutter: !isScreenshot.value ? (exifParams.value.shutter.trim() || null) : null,
      iso: !isScreenshot.value && exifParams.value.iso !== '' ? Number(exifParams.value.iso) : null,
      shotAt: !isScreenshot.value && shotAt.value ? shotAt.value : null,
      screenshot: isScreenshot.value
    })
    router.push(`/photo/${id}`)
  } catch (err) {
    error.value = err instanceof Error ? err.message : '发布失败'
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <div class="page-head">
    <h1 class="page-title">发布作品</h1>
    <span class="pill ok">发布后立即出现在首页</span>
  </div>

  <div style="display: flex; gap: 18px; align-items: flex-start">
    <!-- 左侧：上传 + 预览 -->
    <div class="card" style="flex: 1; min-width: 0; padding: 18px">
      <label
        class="upload-box"
        :class="{ disabled: uploading }"
      >
        <input type="file" accept="image/*" multiple style="display: none" @change="onFiles" />
        <div style="font-size: 26px">{{ uploading ? '⏳' : '⬆' }}</div>
        <div style="font-weight: 700">{{ uploading ? '上传中…' : '点击上传照片' }}</div>
        <div class="muted small">支持 JPG / PNG / WebP，单张 ≤ 30MB，最多 9 张</div>
      </label>

      <div v-if="images.length" class="thumb-row">
        <div v-for="(img, i) in images" :key="img.assetId" class="thumb">
          <img :src="img.url" :alt="img.name" />
          <span v-if="i === 0" class="thumb-cover">封面</span>
          <button type="button" class="thumb-del" @click="removeImage(i)">×</button>
        </div>
      </div>

      <div v-if="images.length" class="card" style="margin-top: 14px; padding: 12px 14px; background: #f8fafc; box-shadow: none">
        <div class="between" style="margin-bottom: 6px">
          <b>拍摄参数（曝光三要素）</b>
          <span class="muted small">第 1 张作为封面 · 共 {{ images.length }} 张</span>
        </div>

        <div v-if="exifStatus === 'auto'" class="form-tip" style="color: var(--ok); margin-bottom: 8px">
          已从 EXIF 自动识别{{ exifCamera ? '（' + exifCamera + '）' : '' }}，可手动修改
        </div>
        <div v-else-if="exifStatus === 'manual'" class="form-tip" style="color: var(--warn); margin-bottom: 8px">
          未读取到 EXIF（可能是截图或图片被压缩过）。可以手动填写，或勾选「这是一张截图」。
        </div>

        <label style="display: flex; align-items: center; gap: 6px; font-size: 13px; margin-bottom: 8px; cursor: pointer">
          <input type="checkbox" v-model="isScreenshot" @change="onScreenshotChange" />
          这是一张截图（无拍摄参数）
        </label>

        <div class="exif-grid">
          <div>
            <div class="muted small">焦段 (mm)</div>
            <input v-model="exifParams.focalLen" class="field" :disabled="isScreenshot" placeholder="如 35" />
          </div>
          <div>
            <div class="muted small">光圈 (f/)</div>
            <input v-model="exifParams.aperture" class="field" :disabled="isScreenshot" placeholder="如 2.8" />
          </div>
          <div>
            <div class="muted small">快门</div>
            <input v-model="exifParams.shutter" class="field" :disabled="isScreenshot" placeholder="如 1/250" />
          </div>
          <div>
            <div class="muted small">ISO</div>
            <input v-model="exifParams.iso" class="field" :disabled="isScreenshot" placeholder="如 400" />
          </div>
        </div>
        <div v-if="shotAt && !isScreenshot" class="muted small" style="margin-top: 6px">拍摄时间（EXIF）：{{ shotAt }}</div>
      </div>
    </div>

    <!-- 右侧：表单 -->
    <div class="card" style="width: 430px; flex: none; padding: 18px">
      <div class="form-item">
        <label class="label">标题 *</label>
        <input v-model="title" class="field" maxlength="80" placeholder="给作品起个标题" />
      </div>
      <div class="form-item">
        <label class="label">描述</label>
        <textarea v-model="caption" class="field" rows="3" maxlength="2000" placeholder="讲讲这张照片的故事（选填）"></textarea>
      </div>
      <div class="form-item">
        <label class="label">题材 *</label>
        <div>
          <button
            v-for="t in themes"
            :key="t"
            type="button"
            class="chip"
            :class="{ on: theme === t }"
            @click="theme = t"
          >
            {{ t }}
          </button>
        </div>
      </div>
      <div class="form-item">
        <label class="label">城市</label>
        <input v-model="city" class="field" placeholder="如：上海" />
      </div>
      <div class="form-item">
        <div class="between">
          <label class="label" style="margin: 0">所属机位</label>
          <button type="button" class="link-btn" @click="showSpotForm = !showSpotForm">
            {{ showSpotForm ? '收起' : '＋ 新建机位' }}
          </button>
        </div>
        <select v-model="spotId" class="field" style="margin-top: 6px">
          <option value="">不关联机位</option>
          <option v-for="s in spots" :key="s.id" :value="s.id">{{ s.name }}（{{ s.city }}）</option>
        </select>

        <div v-if="showSpotForm" class="card" style="margin-top: 10px; padding: 12px; background: #f8fafc; box-shadow: none">
          <div class="form-item"><input v-model="newSpot.name" class="field" placeholder="机位名，如 外滩·滨江步道东段" /></div>
          <div class="form-item"><input v-model="newSpot.city" class="field" placeholder="城市" /></div>
          <div style="display: flex; gap: 8px">
            <input v-model="newSpot.lat" class="field" placeholder="纬度，如 31.2401" />
            <input v-model="newSpot.lng" class="field" placeholder="经度，如 121.4905" />
          </div>
          <div class="form-tip" style="margin: 6px 0 10px">机位坐标默认「模糊」展示（约 500m 网格），保护位置隐私。</div>
          <button type="button" class="btn btn-primary btn-sm" @click="addSpot">保存并选择</button>
        </div>
      </div>
      <div class="form-item">
        <label class="label">可见性</label>
        <div>
          <button type="button" class="chip" :class="{ on: privacy === 0 }" @click="privacy = 0">公开</button>
          <button type="button" class="chip" :class="{ on: privacy === 1 }" @click="privacy = 1">仅关注者</button>
          <button type="button" class="chip" :class="{ on: privacy === 2 }" @click="privacy = 2">私密</button>
        </div>
      </div>

      <p v-if="error" class="form-error">{{ error }}</p>

      <div style="display: flex; gap: 10px; justify-content: flex-end; margin-top: 14px">
        <button class="btn" type="button" @click="router.back()">取消</button>
        <button class="btn btn-primary" :disabled="submitting || uploading" @click="submit">
          {{ submitting ? '发布中…' : '发布作品' }}
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.upload-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6px;
  height: 190px;
  border: 2px dashed #cbd5e1;
  border-radius: 14px;
  background: #f8fafc;
  cursor: pointer;
}
.upload-box:hover { border-color: var(--brand); }
.upload-box.disabled { opacity: .6; cursor: wait; }
.thumb-row { display: flex; flex-wrap: wrap; gap: 10px; margin-top: 14px; }
.thumb { position: relative; width: 88px; height: 88px; border-radius: 10px; overflow: hidden; }
.thumb img { width: 100%; height: 100%; object-fit: cover; }
.thumb-cover { position: absolute; left: 4px; top: 4px; background: rgba(15,23,42,.7); color: #fff; font-size: 10px; padding: 0 5px; border-radius: 6px; }
.thumb-del { position: absolute; right: 4px; top: 4px; width: 20px; height: 20px; border-radius: 50%; border: none; background: rgba(15,23,42,.7); color: #fff; cursor: pointer; line-height: 1; }
.link-btn { background: none; border: none; color: var(--brand); font-size: 12.5px; cursor: pointer; padding: 0; }

.exif-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 8px; }
.exif-grid .field { height: 34px; }
</style>
