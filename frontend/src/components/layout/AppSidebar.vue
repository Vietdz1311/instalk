<script setup lang="ts">
import { useRoute } from 'vue-router'

const route = useRoute()

const navItems = [
  {
    to: '/app/chat',
    label: 'Tin nhắn',
    icon: `<path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
      d="M8 10h.01M12 10h.01M16 10h.01M9 16H5a2 2 0 01-2-2V6a2 2 0 012-2h14a2 2 0 012 2v8a2 2 0 01-2 2h-5l-3 3-3-3z" />`,
  },
  {
    to: '/app/contacts',
    label: 'Danh bạ',
    icon: `<path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
      d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0z" />`,
  },
  {
    to: '/app/notifications',
    label: 'Thông báo',
    icon: `<path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
      d="M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6 6 0 10-12 0v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9" />`,
  },
  {
    to: '/app/settings',
    label: 'Cài đặt',
    icon: `<path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
      d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z" /><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />`,
  },
]

function isActive(path: string) {
  return route.path.startsWith(path)
}
</script>

<template>
  <!-- Đồng bộ w-16 sang nền dark bg-gray-900 và viền border-gray-700/50 -->
  <aside class="w-16 bg-gray-900 border-r border-gray-700/50 flex flex-col items-center py-4 gap-1 shrink-0 h-full">
    <nav class="flex flex-col items-center gap-1.5 w-full px-2">
      <router-link
        v-for="item in navItems"
        :key="item.to"
        :to="item.to"
        :title="item.label"
        class="w-full flex flex-col items-center gap-1 p-2 rounded-xl transition-all duration-150"
                :class="isActive(item.to)
          ? 'bg-indigo-600 text-white shadow-lg shadow-indigo-900/40'
          : 'text-gray-400 hover:bg-gray-800 hover:text-gray-100'"
      >
        <svg class="w-5 h-5 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24" v-html="item.icon"></svg>
        <span class="text-[9px] font-semibold tracking-wide leading-none text-center">{{ item.label }}</span>
      </router-link>
    </nav>
  </aside>
</template>