<script setup lang="ts">
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/authStore'

const route     = useRoute()
const router    = useRouter()
const authStore = useAuthStore()
const adminNavItems = [
  {
    to: '/app',
    label: 'Trang chủ',
    icon: `<path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" 
      d="M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6" />`,},
  {
    to: '/admin/users',
    label: 'Người dùng',
    icon: `<path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
      d="M12 4.354a4 4 0 110 5.292M15 21H3v-1a6 6 0 0112 0v1zm0 0h6v-1a6 6 0 00-9-5.197M13 7a4 4 0 11-8 0 4 4 0 018 0z" />`,
  },
  {
  to: '/admin/notifications',
  label: 'Thông báo',
  icon: `<path
    stroke-linecap="round"
    stroke-linejoin="round"
    stroke-width="2"
    d="M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6.002 6.002 0 00-4-5.659V4a2 2 0 10-4 0v1.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9"
  />`,
},
{
    to: '/admin/dashboard',
    label: 'Dashboard',
    icon: `<path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
      d="M3 3v18h18M7 16v-4m5 4V8m5 8v-7" />`,
  },
]

function isActive(path: string) {
  return route.path.startsWith(path)
}

function handleLogout() {
  authStore.logout()
  router.push('/login')
}
</script>

<template>
  <aside class="w-56 bg-gray-900 flex flex-col shrink-0 h-full">
    <!-- Logo / Brand -->
    <div class="h-16 flex items-center px-5 border-b border-gray-700/50 shrink-0">
      <div class="flex items-center gap-3">
        <div class="w-8 h-8 bg-indigo-500 rounded-lg flex items-center justify-center shrink-0">
          <svg class="w-5 h-5 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
              d="M8 10h.01M12 10h.01M16 10h.01M9 16H5a2 2 0 01-2-2V6a2 2 0 012-2h14a2 2 0 012 2v8a2 2 0 01-2 2h-5l-3 3-3-3z" />
          </svg>
        </div>
        <div>
          <p class="text-white font-bold text-sm leading-tight">Instalk</p>
          <p class="text-indigo-400 text-[10px] font-semibold uppercase tracking-widest leading-tight">Admin Panel</p>
        </div>
      </div>
    </div>

    <!-- Nav -->
    <nav class="flex-1 px-3 py-4 overflow-y-auto">
      <p class="text-gray-500 text-[10px] font-semibold uppercase tracking-widest px-3 mb-2">Quản lý</p>

      <router-link
        v-for="item in adminNavItems"
        :key="item.to"
        :to="item.to"
        class="flex items-center gap-3 px-3 py-2.5 rounded-lg mb-0.5 transition-all duration-150"
        :class="isActive(item.to)
          ? 'bg-indigo-600 text-white shadow-lg shadow-indigo-900/40'
          : 'text-gray-400 hover:bg-gray-800 hover:text-gray-100'"
      >
        <svg class="w-5 h-5 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24" v-html="item.icon" ></svg>
        <span class="text-sm font-medium">{{ item.label }}</span>
      </router-link>
    </nav>

    <!-- User info + Logout -->
    <div class="px-3 py-4 border-t border-gray-700/50 shrink-0">
      <div class="flex items-center gap-3 px-3 py-2 mb-2">
        <div class="w-8 h-8 rounded-full bg-indigo-500/20 border border-indigo-500/40 flex items-center justify-center text-indigo-300 font-semibold text-sm shrink-0">
          {{ authStore.currentUser?.username?.charAt(0).toUpperCase() ?? 'A' }}
        </div>
        <div class="min-w-0">
          <p class="text-gray-200 text-sm font-medium truncate">{{ authStore.currentUser?.username }}</p>
          <p class="text-indigo-400 text-[10px] font-semibold uppercase tracking-wider">Admin</p>
        </div>
      </div>
      <button
        @click="handleLogout"
        class="w-full flex items-center gap-3 px-3 py-2 rounded-lg text-gray-400 hover:bg-red-500/10 hover:text-red-400 transition-colors"
      >
        <svg class="w-4 h-4 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
            d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1" />
        </svg>
        <span class="text-sm font-medium">Đăng xuất</span>
      </button>
    </div>
  </aside>
</template>
