<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/authStore'
import BaseAlert from '@/components/ui/BaseAlert.vue'
import GoogleSignInButton from '@/components/auth/GoogleSignInButton.vue'

const router = useRouter()
const authStore = useAuthStore()

const form = reactive({ username: '', email: '', password: '', confirmPassword: '' })
const errors = reactive({ username: '', email: '', password: '', confirmPassword: '' })
const showPassword = ref(false)
const showConfirm = ref(false)
const successMsg = ref('')

function validate() {
  Object.assign(errors, { username: '', email: '', password: '', confirmPassword: '' })
  let valid = true
  if (!form.username.trim()) { errors.username = 'Tên người dùng không được để trống'; valid = false }
  else if (form.username.length < 3) { errors.username = 'Tên người dùng tối thiểu 3 ký tự'; valid = false }
  if (!form.email) { errors.email = 'Email không được để trống'; valid = false }
  else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email)) { errors.email = 'Email không hợp lệ'; valid = false }
  if (!form.password) { errors.password = 'Mật khẩu không được để trống'; valid = false }
  else if (form.password.length < 8) { errors.password = 'Mật khẩu tối thiểu 8 ký tự'; valid = false }
  if (!form.confirmPassword) { errors.confirmPassword = 'Vui lòng xác nhận mật khẩu'; valid = false }
  else if (form.password !== form.confirmPassword) { errors.confirmPassword = 'Mật khẩu xác nhận không khớp'; valid = false }
  return valid
}

async function handleSubmit() {
  if (!validate()) return
  try {
    await authStore.register({ username: form.username, email: form.email, password: form.password })
    successMsg.value = 'Đăng ký thành công! Đang chuyển hướng...'
    setTimeout(() => router.push('/login'), 1500)
  } catch {}
}

async function handleGoogleSuccess(idToken: string) {
  try {
    const response = await authStore.loginWithGoogle(idToken)
    if (response.role === 'ADMIN') {
      router.push({ name: 'admin-users' })
    } else {
      router.push('/app/chat')
    }
  } catch {}
}

function passwordStrength(pw: string) {
  if (!pw) return { level: 0, label: '', color: '' }
  let score = 0
  if (pw.length >= 8) score++
  if (pw.length >= 12) score++
  if (/[A-Z]/.test(pw)) score++
  if (/[0-9]/.test(pw)) score++
  if (/[^A-Za-z0-9]/.test(pw)) score++
  if (score <= 2) return { level: score, label: 'Yếu', color: 'bg-red-400' }
  if (score <= 3) return { level: score, label: 'Trung bình', color: 'bg-yellow-400' }
  return { level: score, label: 'Mạnh', color: 'bg-green-400' }
}
</script>

<template>
  <!-- Nền tối chuyển màu xanh lam mờ ảo -->
  <div class="min-h-screen bg-gradient-to-br from-gray-950 via-indigo-950 to-gray-900 flex items-center justify-center p-4">
    <div class="w-full max-w-md">
      <!-- Logo -->
      <div class="text-center mb-8">
        <div class="inline-flex items-center justify-center w-14 h-14 bg-indigo-500 rounded-2xl shadow-lg shadow-indigo-500/30 mb-4">
          <svg class="w-8 h-8 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
              d="M8 10h.01M12 10h.01M16 10h.01M9 16H5a2 2 0 01-2-2V6a2 2 0 012-2h14a2 2 0 012 2v8a2 2 0 01-2 2h-5l-3 3-3-3z" />
          </svg>
        </div>
        <h1 class="text-2xl font-bold text-white">Tạo tài khoản mới</h1>
        <p class="text-slate-400 text-sm mt-1">Tham gia Instalk và bắt đầu trò chuyện</p>
      </div>

      <!-- Glassmorphism Card -->
      <div class="bg-white/5 border border-white/10 rounded-3xl p-8 backdrop-blur-sm shadow-2xl shadow-indigo-950/50">
        <form @submit.prevent="handleSubmit" novalidate class="flex flex-col gap-5">
          <BaseAlert v-if="authStore.error" :message="authStore.error" type="error" />
          <BaseAlert v-if="successMsg" :message="successMsg" type="success" />

          <!-- Tên người dùng -->
          <div class="flex flex-col gap-1.5">
            <label class="text-sm font-medium text-slate-300">Tên người dùng</label>
            <input
              v-model="form.username"
              type="text"
              placeholder="john_doe"
              autocomplete="username"
              class="w-full px-4 py-2.5 bg-white/5 border rounded-xl text-sm text-slate-200 placeholder-slate-500 focus:outline-none focus:border-indigo-500/50 focus:bg-white/10 transition-all"
              :class="errors.username ? 'border-red-500/50 focus:border-red-500/30' : 'border-white/10'"
            />
            <p v-if="errors.username" class="text-xs text-red-400 flex items-center gap-1 mt-0.5">
              <svg class="w-3.5 h-3.5 shrink-0" fill="currentColor" viewBox="0 0 20 20">
                <path fill-rule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7 4a1 1 0 11-2 0 1 1 0 012 0zm-1-9a1 1 0 00-1 1v4a1 1 0 102 0V6a1 1 0 00-1-1z" clip-rule="evenodd" />
              </svg>
              {{ errors.username }}
            </p>
          </div>

          <!-- Email -->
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

          <!-- Mật khẩu -->
          <div class="flex flex-col gap-1.5">
            <label class="text-sm font-medium text-slate-300">Mật khẩu</label>
            <div class="relative">
              <input
                v-model="form.password"
                :type="showPassword ? 'text' : 'password'"
                placeholder="Tối thiểu 8 ký tự"
                autocomplete="new-password"
                class="w-full pl-4 pr-10 py-2.5 bg-white/5 border rounded-xl text-sm text-slate-200 placeholder-slate-500 focus:outline-none focus:border-indigo-500/50 focus:bg-white/10 transition-all"
                :class="errors.password ? 'border-red-500/50 focus:border-red-500/30' : 'border-white/10'"
              />
              <button type="button" @click="showPassword = !showPassword"
                class="absolute right-3 top-1/2 -translate-y-1/2 text-slate-400 hover:text-slate-200 transition-colors"
                :aria-label="showPassword ? 'Ẩn mật khẩu' : 'Hiện mật khẩu'">
                <svg v-if="!showPassword" class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
                </svg>
                <svg v-else class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13.875 18.825A10.05 10.05 0 0112 19c-4.478 0-8.268-2.943-9.543-7a9.97 9.97 0 011.563-3.029m5.858.908a3 3 0 114.243 4.243M9.878 9.878l4.242 4.242M9.88 9.88l-3.29-3.29m7.532 7.532l3.29 3.29M3 3l3.59 3.59m0 0A9.953 9.953 0 0112 5c4.478 0 8.268 2.943 9.543 7a10.025 10.025 0 01-4.132 5.411m0 0L21 21" />
                </svg>
              </button>
            </div>
            
            <!-- Độ mạnh mật khẩu (Strength meter - Custom nền mờ dark mode) -->
            <div v-if="form.password" class="flex items-center gap-2 mt-1">
              <div class="flex gap-1 flex-1">
                <div v-for="i in 5" :key="i"
                  class="h-1 flex-1 rounded-full transition-all duration-300"
                  :class="i <= passwordStrength(form.password).level ? passwordStrength(form.password).color : 'bg-white/10'"
                />
              </div>
              <span class="text-xs text-slate-400 font-medium">{{ passwordStrength(form.password).label }}</span>
            </div>
            <p v-if="errors.password" class="text-xs text-red-400 flex items-center gap-1 mt-0.5">
              <svg class="w-3.5 h-3.5 shrink-0" fill="currentColor" viewBox="0 0 20 20">
                <path fill-rule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7 4a1 1 0 11-2 0 1 1 0 012 0zm-1-9a1 1 0 00-1 1v4a1 1 0 102 0V6a1 1 0 00-1-1z" clip-rule="evenodd" />
              </svg>
              {{ errors.password }}
            </p>
          </div>

          <!-- Xác nhận mật khẩu -->
          <div class="flex flex-col gap-1.5">
            <label class="text-sm font-medium text-slate-300">Xác nhận mật khẩu</label>
            <div class="relative">
              <input
                v-model="form.confirmPassword"
                :type="showConfirm ? 'text' : 'password'"
                placeholder="Nhập lại mật khẩu"
                autocomplete="new-password"
                class="w-full pl-4 pr-10 py-2.5 bg-white/5 border rounded-xl text-sm text-slate-200 placeholder-slate-500 focus:outline-none focus:border-indigo-500/50 focus:bg-white/10 transition-all"
                :class="errors.confirmPassword ? 'border-red-500/50 focus:border-red-500/30' : 'border-white/10'"
              />
              <button type="button" @click="showConfirm = !showConfirm"
                class="absolute right-3 top-1/2 -translate-y-1/2 text-slate-400 hover:text-slate-200 transition-colors"
                :aria-label="showConfirm ? 'Ẩn' : 'Hiện'">
                <svg v-if="!showConfirm" class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
                </svg>
                <svg v-else class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13.875 18.825A10.05 10.05 0 0112 19c-4.478 0-8.268-2.943-9.543-7a9.97 9.97 0 011.563-3.029m5.858.908a3 3 0 114.243 4.243M9.878 9.878l4.242 4.242M9.88 9.88l-3.29-3.29m7.532 7.532l3.29 3.29M3 3l3.59 3.59m0 0A9.953 9.953 0 0112 5c4.478 0 8.268 2.943 9.543 7a10.025 10.025 0 01-4.132 5.411m0 0L21 21" />
                </svg>
              </button>
            </div>
            <p v-if="errors.confirmPassword" class="text-xs text-red-400 flex items-center gap-1 mt-0.5">
              <svg class="w-3.5 h-3.5 shrink-0" fill="currentColor" viewBox="0 0 20 20">
                <path fill-rule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7 4a1 1 0 11-2 0 1 1 0 012 0zm-1-9a1 1 0 00-1 1v4a1 1 0 102 0V6a1 1 0 00-1-1z" clip-rule="evenodd" />
              </svg>
              {{ errors.confirmPassword }}
            </p>
          </div>

          <!-- Nút Đăng ký màu Indigo rực rỡ -->
          <button 
            type="submit" 
            class="w-full bg-indigo-500 hover:bg-indigo-400 text-white font-semibold rounded-xl flex items-center justify-center gap-2 py-3 mt-1 transition-all shadow-lg shadow-indigo-500/25 disabled:opacity-50 disabled:cursor-not-allowed hover:-translate-y-0.5 active:translate-y-0" 
            :disabled="authStore.loading"
          >
            <svg v-if="authStore.loading" class="w-4 h-4 animate-spin text-white" fill="none" viewBox="0 0 24 24">
              <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4" />
              <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z" />
            </svg>
            {{ authStore.loading ? 'Đang tạo tài khoản...' : 'Tạo tài khoản' }}
          </button>
        </form>

        <div class="mt-5">
          <GoogleSignInButton :disabled="authStore.loading" @success="handleGoogleSuccess" />
        </div>

        <p class="text-center text-sm text-slate-400 mt-6">
          Đã có tài khoản?
          <router-link to="/login" class="text-indigo-400 hover:text-indigo-300 font-medium transition-colors">
            Đăng nhập
          </router-link>
        </p>
      </div>
    </div>
  </div>
</template>