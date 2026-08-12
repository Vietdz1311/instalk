<script setup lang="ts">
import { useAuthStore } from '@/stores/authStore'
import { useRouter } from 'vue-router'
import { onMounted, onUnmounted } from 'vue'

const authStore = useAuthStore()
const router = useRouter()

onMounted(() => {
  document.body.classList.add('hide-layout')
})

onUnmounted(() => {
  document.body.classList.remove('hide-layout')
})

const features = [
  {
    icon: `<path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 10h.01M12 10h.01M16 10h.01M9 16H5a2 2 0 01-2-2V6a2 2 0 012-2h14a2 2 0 012 2v8a2 2 0 01-2 2h-5l-3 3-3-3z" />`,
    title: 'Chat thời gian thực',
    desc: 'Trò chuyện ngay lập tức với bạn bè và đồng nghiệp.',
  },
  {
    icon: `<path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0z" />`,
    title: 'Nhóm chat',
    desc: 'Tạo nhóm và làm việc cùng nhau hiệu quả hơn.',
  },
  {
    icon: `<path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9.75 17L9 20l-1 1h8l-1-1-.75-3M3 13h18M5 17H3a2 2 0 01-2-2V5a2 2 0 012-2h16a2 2 0 012 2v10a2 2 0 01-2 2h-2" />`,
    title: 'Trợ lý AI',
    desc: 'Nhập @AI trong cuộc trò chuyện để nhận hỗ trợ thông minh.',
  },
]
</script>

<template>
  <!-- ── Authenticated user: welcome screen ─────────────── -->
  <div v-if="authStore.isAuthenticated" class="flex-1 min-h-screen overflow-y-auto bg-gradient-to-br from-gray-950 via-indigo-950 to-gray-900">
    <!-- Navbar -->
    <header class="flex items-center justify-between px-8 py-5 max-w-6xl mx-auto">
      <div class="flex items-center gap-2.5">
        <div class="w-9 h-9 bg-indigo-500 rounded-xl flex items-center justify-center shadow-lg shadow-indigo-500/30">
          <svg class="w-5 h-5 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
              d="M8 10h.01M12 10h.01M16 10h.01M9 16H5a2 2 0 01-2-2V6a2 2 0 012-2h14a2 2 0 012 2v8a2 2 0 01-2 2h-5l-3 3-3-3z" />
          </svg>
        </div>
        <span class="text-white font-bold text-xl tracking-tight">Instalk</span>
      </div>
      <div class="flex items-center gap-3">
        <button @click="router.push('/app/chat')"
          class="bg-indigo-500 hover:bg-indigo-400 text-white text-sm font-semibold px-5 py-2.5 rounded-xl transition-colors shadow-lg shadow-indigo-500/25">
          Vào ứng dụng
        </button>
      </div>
    </header>

    <!-- Hero -->
    <section class="max-w-6xl mx-auto px-8 pt-20 pb-28 text-center">
      <div class="inline-flex items-center gap-2 bg-indigo-500/10 border border-indigo-500/20 rounded-full px-4 py-1.5 text-indigo-300 text-xs font-semibold mb-8 backdrop-blur-sm">
        <span class="w-1.5 h-1.5 bg-green-400 rounded-full animate-pulse"></span>
        Đang hoạt động · Xin chào, {{ authStore.currentUser?.username }}!
      </div>
      <h1 class="text-5xl md:text-7xl font-extrabold text-white mb-6 leading-[1.1] tracking-tight">
        Kết nối. Trò chuyện.<br>
        <span class="bg-gradient-to-r from-indigo-400 to-purple-400 bg-clip-text text-transparent">
          Cộng tác thông minh.
        </span>
      </h1>
      <p class="text-gray-400 text-lg md:text-xl mb-10 max-w-2xl mx-auto leading-relaxed">
        Instalk là nền tảng chat hiện đại với tích hợp AI giúp bạn làm việc và kết nối hiệu quả hơn bao giờ hết.
      </p>
      <div class="flex items-center justify-center gap-4 flex-wrap">
        <button @click="router.push('/app/chat')"
          class="bg-indigo-500 hover:bg-indigo-400 text-white font-semibold px-8 py-4 rounded-2xl transition-all shadow-xl shadow-indigo-500/30 hover:shadow-indigo-400/40 hover:-translate-y-0.5">
          Bắt đầu trò chuyện
        </button>
      </div>
    </section>

    <!-- Features -->
    <section class="max-w-6xl mx-auto px-8 pb-24">
      <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div v-for="feat in features" :key="feat.title"
          class="bg-white/5 border border-white/10 rounded-2xl p-6 hover:bg-white/8 hover:border-indigo-500/30 transition-all backdrop-blur-sm group">
          <div class="w-12 h-12 bg-indigo-500/15 border border-indigo-500/20 rounded-xl flex items-center justify-center mb-5 group-hover:bg-indigo-500/25 transition-colors">
            <svg class="w-6 h-6 text-indigo-400" fill="none" stroke="currentColor" viewBox="0 0 24 24" v-html="feat.icon"></svg>
          </div>
          <h3 class="text-white font-semibold text-base mb-2">{{ feat.title }}</h3>
          <p class="text-gray-400 text-sm leading-relaxed">{{ feat.desc }}</p>
        </div>
      </div>
    </section>

    <!-- Footer -->
    <footer class="border-t border-white/5 py-8 text-center text-gray-500 text-sm">
      © 2025 Instalk. Tất cả quyền được bảo lưu.
    </footer>
  </div>

  <!-- ── Guest: public landing page ────────────────────── -->
  <div v-else class="min-h-screen overflow-y-auto bg-gradient-to-br from-gray-950 via-indigo-950 to-gray-900">
    <!-- Navbar -->
    <header class="flex items-center justify-between px-8 py-5 max-w-6xl mx-auto">
      <div class="flex items-center gap-2.5">
        <div class="w-9 h-9 bg-indigo-500 rounded-xl flex items-center justify-center shadow-lg shadow-indigo-500/30">
          <svg class="w-5 h-5 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
              d="M8 10h.01M12 10h.01M16 10h.01M9 16H5a2 2 0 01-2-2V6a2 2 0 012-2h14a2 2 0 012 2v8a2 2 0 01-2 2h-5l-3 3-3-3z" />
          </svg>
        </div>
        <span class="text-white font-bold text-xl tracking-tight">Instalk</span>
      </div>
      <div class="flex items-center gap-3">
        <router-link to="/login"
          class="text-gray-300 hover:text-white text-sm font-medium px-4 py-2 rounded-lg hover:bg-white/10 transition-colors">
          Đăng nhập
        </router-link>
        <router-link to="/register"
          class="bg-indigo-500 hover:bg-indigo-400 text-white text-sm font-semibold px-5 py-2.5 rounded-xl transition-colors shadow-lg shadow-indigo-500/25">
          Đăng ký miễn phí
        </router-link>
      </div>
    </header>

    <!-- Hero -->
    <section class="max-w-6xl mx-auto px-8 pt-20 pb-28 text-center">
      <div class="inline-flex items-center gap-2 bg-indigo-500/10 border border-indigo-500/20 rounded-full px-4 py-1.5 text-indigo-300 text-xs font-semibold mb-8 backdrop-blur-sm">
        <span class="w-1.5 h-1.5 bg-indigo-400 rounded-full animate-pulse"></span>
        Nền tảng chat thế hệ mới
      </div>
      <h1 class="text-5xl md:text-7xl font-extrabold text-white mb-6 leading-[1.1] tracking-tight">
        Instalk<br>
        <span class="bg-gradient-to-r from-indigo-400 to-purple-400 bg-clip-text text-transparent">
          Trò chuyện cùng bạn bè
        </span>
      </h1>
      <p class="text-gray-400 text-lg md:text-xl mb-10 max-w-2xl mx-auto leading-relaxed">
        Instalk kết hợp chat thời gian thực với sức mạnh AI – kết nối bạn bè, cộng tác nhóm và nhận trợ lý AI ngay trong cuộc trò chuyện.
      </p>
      <div class="flex items-center justify-center gap-4 flex-wrap">
        <router-link to="/register"
          class="bg-indigo-500 hover:bg-indigo-400 text-white font-semibold px-8 py-4 rounded-2xl transition-all shadow-xl shadow-indigo-500/30 hover:shadow-indigo-400/40 hover:-translate-y-0.5">
          Đăng kí miễn phí
        </router-link>
        <router-link to="/login"
          class="border border-white/10 bg-white/5 hover:bg-white/10 text-white font-medium px-8 py-4 rounded-2xl transition-all backdrop-blur-sm">
          Đăng nhập
        </router-link>
      </div>
    </section>

    <!-- Features -->
    <section class="max-w-6xl mx-auto px-8 pb-24">
      <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div v-for="feat in features" :key="feat.title"
          class="bg-white/5 border border-white/10 rounded-2xl p-6 hover:bg-white/8 hover:border-indigo-500/30 transition-all backdrop-blur-sm group">
          <div class="w-12 h-12 bg-indigo-500/15 border border-indigo-500/20 rounded-xl flex items-center justify-center mb-5 group-hover:bg-indigo-500/25 transition-colors">
            <svg class="w-6 h-6 text-indigo-400" fill="none" stroke="currentColor" viewBox="0 0 24 24" v-html="feat.icon" > </svg>
          </div>
          <h3 class="text-white font-semibold text-base mb-2">{{ feat.title }}</h3>
          <p class="text-gray-400 text-sm leading-relaxed">{{ feat.desc }}</p>
        </div>
      </div>
    </section>

    <!-- Footer -->
    <footer class="border-t border-white/5 py-8 text-center text-gray-500 text-sm">
      © 2025 Instalk. Tất cả quyền được bảo lưu.
    </footer>
  </div>
  
</template>
<style>
body.hide-layout header,
body.hide-layout aside,
body.hide-layout footer {
  display: none !important;
}
</style>