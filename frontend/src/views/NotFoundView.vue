<script setup lang="ts">
import { useRouter } from 'vue-router'
const router = useRouter()
</script>

<template>
  <div class="flex-1 min-h-screen flex flex-col items-center justify-center p-6 text-center bg-gradient-to-br from-gray-950 via-indigo-950 to-gray-900">
    <div class="max-w-xl mx-auto flex flex-col items-center justify-center">
      
      <div class="w-32 h-32 bg-rose-500/10 border border-rose-500/20 rounded-3xl flex items-center justify-center mb-8 text-rose-400 shadow-2xl shadow-rose-500/10 backdrop-blur-sm animate-pulse-slow">
        <svg class="w-16 h-16" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
            d="M9.172 16.172a4 4 0 015.656 0M9 10h.01M15 10h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
        </svg>
      </div>

      <p class="text-8xl md:text-9xl font-black tracking-tighter bg-gradient-to-b from-rose-400 via-rose-500 to-rose-600 bg-clip-text text-transparent mb-4 drop-shadow-[0_0_35px_rgba(244,63,94,0.3)] select-none">
        404
      </p>

      <h1 class="text-2xl md:text-3xl font-extrabold text-white mb-3 tracking-tight">
        Trang không tồn tại
      </h1>
      
      <p class="text-base text-gray-400 mb-10 max-w-md leading-relaxed">
        Đường dẫn bạn đang truy cập không khả dụng, đã bị gỡ bỏ hoặc chuyển sang một địa chỉ bảo mật khác.
      </p>

      <div class="flex flex-wrap items-center justify-center gap-4">
        <button 
          @click="router.back()" 
          class="flex items-center gap-2 px-6 py-3.5 border border-white/10 bg-white/5 hover:bg-white/10 text-white font-semibold text-sm rounded-xl transition-all backdrop-blur-sm hover:-translate-y-0.5 active:translate-y-0"
        >
          <svg class="w-4.5 h-4.5 text-gray-300" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M10 19l-7-7m0 0l7-7m-7 7h18" />
          </svg>
          Quay lại trang trước
        </button>

        <button 
          @click="router.push('/')" 
          class="flex items-center gap-2 px-6 py-3.5 bg-rose-500 hover:bg-rose-400 text-white font-bold text-sm rounded-xl transition-all shadow-xl shadow-rose-500/20 hover:shadow-rose-400/30 hover:-translate-y-0.5 active:translate-y-0"
        >
          <svg class="w-4.5 h-4.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6" />
          </svg>
          Trở về trang chủ
        </button>
      </div>
      
    </div>
  </div>
</template>

<style scoped>
/* For error icon */
@keyframes pulse-slow {
  0%, 100% { transform: scale(1); opacity: 1; }
  50% { transform: scale(1.03); opacity: 0.95; }
}
.animate-pulse-slow {
  animation: pulse-slow 4s ease-in-out infinite;
}
</style>