<script setup lang="ts">
import { ref } from 'vue'
import { useAuthStore } from '@/stores/authStore'
import BaseAlert from '@/components/ui/BaseAlert.vue'

const authStore = useAuthStore()
const errorMessage = ref('')
const email = ref('')
const error = ref('')
const isSent = ref(false) // State sent email successfully

function validate() {
  error.value = ''
  if (!email.value) {
    error.value = 'Email không được để trống'
    return false
  } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.value)) {
    error.value = 'Email không hợp lệ'
    return false
  }
  return true
}

async function handleSubmit() {
  if (!validate()) return
  errorMessage.value = ''
  try {
    await authStore.forgotPassword(email.value)
    isSent.value = true
  } catch (err) {
    console.error("Lỗi thực tế khi gửi yêu cầu:", err)
    errorMessage.value = 'Không thể gửi yêu cầu. Vui lòng thử lại sau.'
  }
}
</script>

<template>
  <!-- Dark background with soft blue gradient -->
  <div class="min-h-screen bg-gradient-to-br from-gray-950 via-indigo-950 to-gray-900 flex items-center justify-center p-4">
    <div class="w-full max-w-md">
      <!-- Logo -->
      <div class="text-center mb-8">
        <div class="inline-flex items-center justify-center w-14 h-14 bg-indigo-500 rounded-2xl shadow-lg shadow-indigo-500/30 mb-4">
          <!-- Icon Security lock -->
          <svg class="w-8 h-8 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" 
              d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z" />
          </svg>
        </div>
        <h1 class="text-2xl font-bold text-white">Quên mật khẩu?</h1>
        <p class="text-slate-400 text-sm mt-1">Đừng lo lắng, chúng tôi sẽ gửi mật khẩu mới lại cho bạn.</p>
      </div>

      <!-- Glassmorphism Card -->
      <div class="bg-white/5 border border-white/10 rounded-3xl p-8 backdrop-blur-sm shadow-2xl shadow-indigo-950/50">
        
        <!-- State 1: Form fill email -->
        <form v-if="!isSent" @submit.prevent="handleSubmit" novalidate class="flex flex-col gap-5">
          <BaseAlert v-if="authStore.error || errorMessage" :message="authStore.error || errorMessage" type="error" />

          <div class="flex flex-col gap-1.5">
            <label class="text-sm font-medium text-slate-300">Email đăng ký</label>
            <input
              v-model="email"
              type="email"
              placeholder="ban@example.com"
              autocomplete="email"
              class="w-full px-4 py-2.5 bg-white/5 border rounded-xl text-sm text-slate-200 placeholder-slate-500 focus:outline-none focus:border-indigo-500/50 focus:bg-white/10 transition-all"
              :class="error ? 'border-red-500/50 focus:border-red-500/30' : 'border-white/10'"
            />
            <p v-if="error" class="text-xs text-red-400 flex items-center gap-1 mt-0.5">
              <svg class="w-3.5 h-3.5 shrink-0" fill="currentColor" viewBox="0 0 20 20">
                <path fill-rule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7 4a1 1 0 11-2 0 1 1 0 012 0zm-1-9a1 1 0 00-1 1v4a1 1 0 102 0V6a1 1 0 00-1-1z" clip-rule="evenodd" />
              </svg>
              {{ error }}
            </p>
          </div>

          <button 
            type="submit" 
            class="w-full bg-indigo-500 hover:bg-indigo-400 text-white font-semibold rounded-xl flex items-center justify-center gap-2 py-3 mt-1 transition-all shadow-lg shadow-indigo-500/25 disabled:opacity-50 disabled:cursor-not-allowed hover:-translate-y-0.5 active:translate-y-0" 
            :disabled="authStore.loading"
          >
            <svg v-if="authStore.loading" class="w-4 h-4 animate-spin text-white" fill="none" viewBox="0 0 24 24">
              <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4" />
              <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z" />
            </svg>
            {{ authStore.loading ? 'Đang gửi mật khẩu mới...' : 'Gửi mật khẩu mới' }}
          </button>
        </form>

        <!-- State 2: Sent email successfully -->
        <div v-else class="text-center flex flex-col items-center py-4">
          <div class="w-12 h-12 bg-green-500/10 rounded-full flex items-center justify-center text-green-400 mb-4 shadow-inner">
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 19v-8.93a2 2 0 01.89-1.664l8-4a2 2 0 011.78 0l8 4A2 2 0 0121 10.07V19M3 19a2 2 0 002 2h14a2 2 0 002-2M3 19l6.75-4.5M21 19l-6.75-4.5M3 10l6.75 4.5M21 10l-6.75 4.5m0 0l-1.14.76a2 2 0 01-2.22 0l-1.14-.76" />
            </svg>
          </div>
          <h3 class="text-lg font-semibold text-white mb-2">Kiểm tra email của bạn</h3>
          <p class="text-sm text-slate-400 mb-6 leading-relaxed">
            Chúng tôi đã gửi một liên kết đặt lại mật khẩu đến <strong class="text-slate-200">{{ email }}</strong>. Vui lòng kiểm tra hộp thư đến (hoặc thư rác).
          </p>
          <button @click="isSent = false" class="text-sm text-indigo-400 hover:text-indigo-300 font-medium transition-colors">
            Chưa nhận được email? Gửi lại
          </button>
        </div>

        <!-- Back to Login -->
        <div class="mt-6 pt-6 border-t border-white/10 text-center">
          <router-link to="/login" class="inline-flex items-center gap-2 text-sm text-slate-400 hover:text-slate-200 font-medium transition-colors">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10 19l-7-7m0 0l7-7m-7 7h18" />
            </svg>
            Quay lại đăng nhập
          </router-link>
        </div>
      </div>
    </div>
  </div>
</template>