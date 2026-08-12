<template>
  <div v-if="configured" class="flex flex-col gap-4">
    <div class="flex items-center gap-3">
      <div class="h-px flex-1 bg-gray-200"></div>
      <span class="text-xs text-gray-400 font-medium uppercase tracking-wide">hoặc</span>
      <div class="h-px flex-1 bg-gray-200"></div>
    </div>

    <button
      type="button"
      class="btn-secondary w-full py-3"
      :disabled="disabled || busy"
      @click="handleClick"
    >
      <svg v-if="busy" class="w-4 h-4 animate-spin" fill="none" viewBox="0 0 24 24">
        <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4" />
        <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z" />
      </svg>
      <svg v-else class="w-5 h-5 shrink-0" viewBox="0 0 24 24" aria-hidden="true">
        <path fill="#4285F4" d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z" />
        <path fill="#34A853" d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z" />
        <path fill="#FBBC05" d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l2.85-2.22.81-.62z" />
        <path fill="#EA4335" d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84c.87-2.6 3.3-4.53 6.16-4.53z" />
      </svg>
      {{ busy ? 'Đang đăng nhập...' : 'Tiếp tục với Google' }}
    </button>

    <p v-if="localError" class="text-xs text-red-500 text-center">{{ localError }}</p>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'

const props = defineProps<{
  disabled?: boolean
}>()

const emit = defineEmits<{
  success: [idToken: string]
  error: [message: string]
}>()

const localError = ref('')
const busy = ref(false)

const clientId = (import.meta.env.VITE_GOOGLE_CLIENT_ID as string | undefined)?.trim()
const configured = !!clientId

// Dev hint: empty VITE_GOOGLE_CLIENT_ID means button is hidden
if (import.meta.env.DEV && !configured) {
  console.warn(
    '[Instalk] VITE_GOOGLE_CLIENT_ID trống — lưu frontend/.env rồi restart `npm run dev`',
  )
}

let tokenClient: google.accounts.oauth2.TokenClient | null = null

function waitForGis(timeoutMs = 10000): Promise<void> {
  if (window.google?.accounts?.oauth2) return Promise.resolve()

  return new Promise((resolve, reject) => {
    if (!document.querySelector('script[data-google-gis]')) {
      const scriptEl = document.createElement('script')
      scriptEl.src = 'https://accounts.google.com/gsi/client'
      scriptEl.async = true
      scriptEl.defer = true
      scriptEl.dataset.googleGis = '1'
      scriptEl.onerror = () => reject(new Error('Không tải được Google Sign-In (mạng / adblock)'))
      document.head.appendChild(scriptEl)
    }

    const started = Date.now()
    const timer = window.setInterval(() => {
      if (window.google?.accounts?.oauth2) {
        window.clearInterval(timer)
        resolve()
      } else if (Date.now() - started > timeoutMs) {
        window.clearInterval(timer)
        reject(new Error('Google Sign-In tải quá lâu'))
      }
    }, 50)
  })
}

function ensureTokenClient() {
  if (!clientId || !window.google?.accounts?.oauth2) return
  if (tokenClient) return

  tokenClient = window.google.accounts.oauth2.initTokenClient({
    client_id: clientId,
    scope: 'openid email profile',
    callback: (response) => {
      busy.value = false
      if (response.error) {
        localError.value = response.error_description || response.error
        emit('error', localError.value)
        return
      }
      if (!response.access_token) {
        localError.value = 'Không nhận được token từ Google'
        emit('error', localError.value)
        return
      }
      localError.value = ''
      emit('success', response.access_token)
    },
    error_callback: (err) => {
      busy.value = false
      const msg = err?.message || 'Đăng nhập Google bị hủy hoặc thất bại'
      if (err?.type !== 'popup_closed') {
        localError.value = msg
        emit('error', msg)
      }
    },
  })
}

async function handleClick() {
  if (props.disabled || busy.value || !clientId) return
  localError.value = ''
  busy.value = true
  try {
    await waitForGis()
    ensureTokenClient()
    tokenClient?.requestAccessToken({ prompt: 'select_account' })
  } catch (e: unknown) {
    busy.value = false
    const msg = e instanceof Error ? e.message : 'Lỗi Google Sign-In'
    localError.value = msg
    emit('error', msg)
  }
}

onMounted(async () => {
  if (!configured) return
  try {
    await waitForGis()
    ensureTokenClient()
  } catch (e: unknown) {
    localError.value = e instanceof Error ? e.message : 'Lỗi Google Sign-In'
  }
})
</script>
