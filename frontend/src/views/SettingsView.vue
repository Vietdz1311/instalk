<script setup lang="ts">
import { ref } from 'vue'

const sections = [
  { id: 'account', label: 'Tài khoản' },
  { id: 'notifications', label: 'Thông báo' },
  { id: 'privacy', label: 'Riêng tư' },
  { id: 'appearance', label: 'Giao diện' },
]
const active = ref('account')
</script>

<template>
  <div class="flex-1 min-h-screen overflow-y-auto bg-gradient-to-br from-gray-950 via-indigo-950 to-gray-900 p-6 md:p-8">
    <div class="max-w-3xl mx-auto">
      
      <!-- Settings Header -->
      <div class="mb-8">
        <h1 class="text-2xl font-bold text-white tracking-tight">Settings</h1>
        <p class="text-xs text-gray-400 mt-1">Configure your personal information and application settings.</p>
      </div>

      <!-- 2 column layout: Sidebar & Content -->
      <div class="flex flex-col md:flex-row gap-8">
        
        <!-- Sidebar Navigation (Ultra-light frosted glass) -->
        <nav class="w-full md:w-48 shrink-0">
          <ul class="flex flex-row md:flex-col gap-1.5 overflow-x-auto md:overflow-x-visible pb-3 md:pb-0 scrollbar-none">
            <li v-for="s in sections" :key="s.id" class="shrink-0 md:shrink">
              <button
                @click="active = s.id"
                class="w-full text-left px-4 py-2.5 rounded-xl text-sm transition-all duration-200 border whitespace-nowrap"
                :class="active === s.id
                  ? 'bg-indigo-500/15 border-indigo-500/30 text-indigo-300 font-semibold shadow-inner'
                  : 'text-gray-400 border-transparent hover:text-white hover:bg-white/5'"
              >
                {{ s.label }}
              </button>
            </li>
          </ul>
        </nav>

        <!-- Content Area (Glassmorphism frame) -->
        <div class="flex-1 bg-white/5 border border-white/10 rounded-2xl backdrop-blur-sm p-6 md:p-8 shadow-xl shadow-black/10">
          
          <!-- Tab: Account -->
          <div v-if="active === 'account'" class="space-y-6">
            <div>
              <h2 class="text-lg font-semibold text-white tracking-tight">Account Information</h2>
              <p class="text-xs text-gray-400 mt-0.5">Update your public identification information.</p>
            </div>

            <div class="space-y-4">
              <!-- Username Field -->
              <div class="flex flex-col gap-1.5">
                <label class="text-xs font-semibold text-gray-300 tracking-wide uppercase">Username</label>
                <input 
                  type="text" 
                  placeholder="Username" 
                  class="w-full px-4 py-3 bg-white/5 border border-white/10 rounded-xl text-sm text-white placeholder-gray-500 focus:outline-none focus:border-indigo-500/50 focus:bg-white/8 focus:ring-4 focus:ring-indigo-500/10 transition-all duration-200"
                />
              </div>

              <!-- Email Field (Disabled) -->
              <div class="flex flex-col gap-1.5">
                <label class="text-xs font-semibold text-gray-300 tracking-wide uppercase">Email liên kết</label>
                <div class="relative">
                  <input 
                    type="email" 
                    placeholder="Email của bạn" 
                    disabled 
                    class="w-full px-4 py-3 bg-white/[0.02] border border-white/5 rounded-xl text-sm text-gray-500 cursor-not-allowed select-none"
                  />
                  <span class="absolute right-3.5 top-1/2 -translate-y-1/2">
                    <svg class="w-4 h-4 text-gray-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z" />
                    </svg>
                  </span>
                </div>
                <p class="text-[11px] text-gray-500 italic">Email đăng ký bảo mật và không thể thay đổi.</p>
              </div>

              <!-- Save Button (Sync with Start Button on Home Page) -->
              <div class="pt-4 border-t border-white/5 flex justify-end">
                <button class="px-5 py-2.5 bg-indigo-500 hover:bg-indigo-400 text-white font-semibold text-sm rounded-xl transition-all shadow-lg shadow-indigo-500/25 hover:shadow-indigo-400/30 hover:-translate-y-0.5 active:translate-y-0">
                  Save changes
                </button>
              </div>
            </div>
          </div>

          <!-- Tab Others (Under development) -->
          <div v-else class="flex flex-col items-center justify-center py-16 px-6 text-center">
            <!-- Icon Empty technical box -->
            <div class="w-12 h-12 bg-white/5 border border-white/10 rounded-xl flex items-center justify-center mb-4 text-gray-400">
              <svg class="w-6 h-6 animate-spin-slow" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                  d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z" />
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
              </svg>
            </div>
            <h3 class="text-sm font-semibold text-white">Đang phát triển</h3>
            <p class="text-xs text-gray-500 mt-1 max-w-xs">Phân hệ cài đặt này đang được hoàn thiện kỹ thuật và sẽ sớm ra mắt trong bản cập nhật tới.</p>
          </div>

        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* Create smooth, subtle rotation animation for the gear */
@keyframes spin-slow {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}
.animate-spin-slow {
  animation: spin-slow 12s linear infinite;
}
/* Hide scrollbar of the navigation area on mobile devices */
.scrollbar-none::-webkit-scrollbar {
  display: none;
}
.scrollbar-none {
  -ms-overflow-style: none;
  scrollbar-width: none;
}
</style>