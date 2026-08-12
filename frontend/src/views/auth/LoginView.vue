<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/authStore'
import BaseAlert from '@/components/ui/BaseAlert.vue'
import GoogleSignInButton from '@/components/auth/GoogleSignInButton.vue'

const router = useRouter()
const authStore = useAuthStore()

const form = reactive({ email: '', password: '' })
const errors = reactive({ email: '', password: '' })
const showPassword = ref(false)

function validate() {
  errors.email = ''
  errors.password = ''
  let valid = true
  if (!form.email) { errors.email = 'Email không được để trống'; valid = false }
  else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email)) { errors.email = 'Email không hợp lệ'; valid = false }
  if (!form.password) { errors.password = 'Mật khẩu không được để trống'; valid = false }
  return valid
}

function redirectAfterLogin(role: string) {
  if (role === 'ADMIN') {
    router.push({ name: 'admin-users' })
  } else {
    router.push('/app/chat')
  }
}

async function handleSubmit() {
  if (!validate()) return
  try {
    const response = await authStore.login({ email: form.email, password: form.password })
    redirectAfterLogin(response.role)
  } catch {}
}

async function handleGoogleSuccess(idToken: string) {
  try {
    const response = await authStore.loginWithGoogle(idToken)
    redirectAfterLogin(response.role)
  } catch {}
}
</script>

<template>
  <!-- Main Container: Đổi sang nền tối gradient Deep Navy -->
  <div class="min-h-screen bg-gradient-to-br from-gray-950 via-indigo-950 to-gray-900 flex items-center justify-center p-4">
    <div class="w-full max-w-md">
      <!-- Logo -->
      <div class="text-center mb-8">
        <!-- Đổi bg-primary-600 thành bg-indigo-500 kèm shadow màu tím phát sáng -->
        <div class="inline-flex items-center justify-center w-14 h-14 bg-indigo-500 rounded-2xl shadow-lg shadow-indigo-500/30 mb-4">
          <svg class="w-8 h-8 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
              d="M8 10h.01M12 10h.01M16 10h.01M9 16H5a2 2 0 01-2-2V6a2 2 0 012-2h14a2 2 0 012 2v8a2 2 0 01-2 2h-5l-3 3-3-3z" />
          </svg>
        </div>
        <h1 class="text-2xl font-bold text-white">Chào mừng trở lại</h1>
        <p class="text-slate-400 text-sm mt-1">Đăng nhập vào tài khoản Instalk của bạn</p>
      </div>

      <!-- Card: Đổi sang dạng viền mờ Glassmorphism -->
      <div class="bg-white/5 border border-white/10 rounded-3xl p-8 backdrop-blur-sm shadow-2xl shadow-indigo-950/50">
        <form @submit.prevent="handleSubmit" novalidate class="flex flex-col gap-5">
          <BaseAlert v-if="authStore.error" :message="authStore.error" type="error" />

          <!-- Email Input (Custom dạng tối) -->
          <div class="flex flex-col gap-1.5">
            <label class="text-sm font-medium text-slate-300">Email</label>
            <input
              v-model="form.email"
              type="email"
              placeholder="ban@example.com"
              autocomplete="email"
              class="w-full px-4 py-2.5 bg-white/5 border rounded-xl text-sm text-slate-200 placeholder-slate-500 focus:outline-none focus:border-indigo-500/50 focus:bg-white/10 transition-all"
              :class="errors.email ? 'border-red-500/50 focus:border-red-500/30' : 'border-white/10'"
            />
            <p v-if="errors.email" class="text-xs text-red-400 flex items-center gap-1 mt-0.5">
              <svg class="w-3.5 h-3.5 shrink-0" fill="currentColor" viewBox="0 0 20 20">
                <path fill-rule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7 4a1 1 0 11-2 0 1 1 0 012 0zm-1-9a1 1 0 00-1 1v4a1 1 0 102 0V6a1 1 0 00-1-1z" clip-rule="evenodd" />
              </svg>
              {{ errors.email }}
            </p>
          </div>

          <!-- Password Input (Custom dạng tối) -->
          <div class="flex flex-col gap-1.5">
            <div class="flex items-center justify-between">
              <label class="text-sm font-medium text-slate-300">Mật khẩu</label>
              <!-- Đổi màu link "Quên mật khẩu" sang Indigo nhạt -->
              <router-link to="/forgot-password" class="text-xs text-indigo-400 hover:text-indigo-300 font-medium transition-colors">
                Quên mật khẩu?
              </router-link>
            </div>
            <div class="relative">
              <input
                v-model="form.password"
                :type="showPassword ? 'text' : 'password'"
                placeholder="••••••••"
                autocomplete="current-password"
                class="w-full pl-4 pr-10 py-2.5 bg-white/5 border rounded-xl text-sm text-slate-200 placeholder-slate-500 focus:outline-none focus:border-indigo-500/50 focus:bg-white/10 transition-all"
                :class="errors.password ? 'border-red-500/50 focus:border-red-500/30' : 'border-white/10'"
              />
              <!-- Đổi màu nút ẩn/hiện mật khẩu -->
              <button
                type="button"
                @click="showPassword = !showPassword"
                class="absolute right-3 top-1/2 -translate-y-1/2 text-slate-400 hover:text-slate-200 transition-colors"
                :aria-label="showPassword ? 'Ẩn mật khẩu' : 'Hiện mật khẩu'"
              >
                <svg v-if="!showPassword" class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                    d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                    d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
                </svg>
                <svg v-else class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                    d="M13.875 18.825A10.05 10.05 0 0112 19c-4.478 0-8.268-2.943-9.543-7a9.97 9.97 0 011.563-3.029m5.858.908a3 3 0 114.243 4.243M9.878 9.878l4.242 4.242M9.88 9.88l-3.29-3.29m7.532 7.532l3.29 3.29M3 3l3.59 3.59m0 0A9.953 9.953 0 0112 5c4.478 0 8.268 2.943 9.543 7a10.025 10.025 0 01-4.132 5.411m0 0L21 21" />
                </svg>
              </button>
            </div>
            <!-- Đổi màu chữ báo lỗi sang đỏ nhạt dễ nhìn trên nền tối -->
            <p v-if="errors.password" class="text-xs text-red-400 flex items-center gap-1 mt-0.5">
              <svg class="w-3.5 h-3.5 shrink-0" fill="currentColor" viewBox="0 0 20 20">
                <path fill-rule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7 4a1 1 0 11-2 0 1 1 0 012 0zm-1-9a1 1 0 00-1 1v4a1 1 0 102 0V6a1 1 0 00-1-1z" clip-rule="evenodd" />
              </svg>
              {{ errors.password }}
            </p>
          </div>

          <!-- Submit Button: Custom lại màu nhấn tím phát sáng -->
          <button 
            type="submit" 
            class="w-full bg-indigo-500 hover:bg-indigo-400 text-white font-semibold rounded-xl flex items-center justify-center gap-2 py-3 mt-1 transition-all shadow-lg shadow-indigo-500/25 disabled:opacity-50 disabled:cursor-not-allowed hover:-translate-y-0.5 active:translate-y-0" 
            :disabled="authStore.loading"
          >
            <svg v-if="authStore.loading" class="w-4 h-4 animate-spin text-white" fill="none" viewBox="0 0 24 24">
              <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4" />
              <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z" />
            </svg>
            {{ authStore.loading ? 'Đang đăng nhập...' : 'Đăng nhập' }}
          </button>
        </form>

        <div class="mt-5">
          <GoogleSignInButton :disabled="authStore.loading" @success="handleGoogleSuccess" />
        </div>

        <p class="text-center text-sm text-slate-400 mt-6">
          Chưa có tài khoản?
          <router-link to="/register" class="text-indigo-400 hover:text-indigo-300 font-medium transition-colors">
            Đăng ký ngay
          </router-link>
        </p>
      </div>

      <!-- Footer note -->
      <p class="text-center text-xs text-slate-500 mt-6 leading-relaxed">
        Bằng cách đăng nhập, bạn đồng ý với
        <a href="#" class="underline text-slate-400 hover:text-slate-300 transition-colors">Điều khoản sử dụng</a>
        và
        <a href="#" class="underline text-slate-400 hover:text-slate-300 transition-colors">Chính sách bảo mật</a>.
      </p>
    </div>
  </div>
</template>