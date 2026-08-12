<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/authStore'

const router = useRouter()
const authStore = useAuthStore()
const dropdownOpen = ref(false)

function handleLogout() {
  authStore.logout()
  router.push('/login')
}

function toggleDropdown() {
  dropdownOpen.value = !dropdownOpen.value
}

function closeDropdown() {
  dropdownOpen.value = false
}
</script>

<template>
  <header class="h-16 bg-gray-900 border-b border-gray-700/50 flex items-center justify-between px-6 shrink-0 z-20">
    <!-- Logo & Brand -->
    <router-link to="/app" class="flex items-center gap-3">
      <div class="w-8 h-8 bg-indigo-500 rounded-lg flex items-center justify-center shrink-0">
        <svg class="w-5 h-5 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
            d="M8 10h.01M12 10h.01M16 10h.01M9 16H5a2 2 0 01-2-2V6a2 2 0 012-2h14a2 2 0 012 2v8a2 2 0 01-2 2h-5l-3 3-3-3z" />
        </svg>
      </div>
      <div>
        <span class="text-white font-bold text-sm leading-tight block">Instalk</span>
        <span class="text-indigo-400 text-[10px] font-semibold uppercase tracking-widest leading-tight block">Workspace</span>
      </div>
    </router-link>

    <!-- Right Actions -->
    <div class="flex items-center gap-4">
      <!-- Notifications Button -->
      <button 
        class="p-2 rounded-lg text-gray-400 hover:bg-gray-800 hover:text-gray-100 transition-colors relative" 
        aria-label="Notifications"
      >
        <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
            d="M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6 6 0 10-12 0v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9" />
        </svg>
        <span class="absolute top-2 right-2 w-2 h-2 bg-indigo-500 rounded-full shadow-sm shadow-indigo-500/50"></span>
      </button>

      <!-- User Menu Menu Dropdown -->
      <div class="relative" v-click-outside="closeDropdown">
        <button
          @click="toggleDropdown"
          class="flex items-center gap-2.5 pl-1 pr-3 py-1 rounded-full hover:bg-gray-800 transition-colors"
        >
          <!-- Avatar đồng bộ mẫu Admin Sidebar -->
          <div class="w-8 h-8 rounded-full bg-indigo-500/20 border border-indigo-500/40 flex items-center justify-center text-indigo-300 font-semibold text-sm shrink-0">
            {{ authStore.currentUser?.username?.charAt(0).toUpperCase() ?? 'U' }}
          </div>
          <span class="text-sm font-medium text-gray-200 hidden sm:block">
            {{ authStore.currentUser?.username }}
          </span>
          <svg class="w-4 h-4 text-gray-400 transition-transform" :class="{ 'rotate-180': dropdownOpen }"
            fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7" />
          </svg>
        </button>

        <!-- Menu Dropdown -->
        <Transition
          enter-active-class="transition duration-100 ease-out"
          enter-from-class="opacity-0 scale-95"
          enter-to-class="opacity-100 scale-100"
          leave-active-class="transition duration-75 ease-in"
          leave-from-class="opacity-100 scale-100"
          leave-to-class="opacity-0 scale-95"
        >
          <div
            v-if="dropdownOpen"
            class="absolute right-0 mt-2 w-52 bg-gray-800 border border-gray-700 rounded-xl shadow-xl py-1 origin-top-right"
          >
            <div class="px-4 py-3 border-b border-gray-700/50">
              <p class="text-sm font-semibold text-white truncate">{{ authStore.currentUser?.username }}</p>
              <p class="text-indigo-400 text-[10px] font-semibold uppercase tracking-wider mt-0.5">{{ authStore.currentUser?.role || 'User' }}</p>
            </div>
            
            <router-link
              to="/app/profile"
              class="flex items-center gap-3 px-4 py-2.5 text-sm text-gray-300 hover:bg-gray-700 hover:text-white transition-colors"
              @click="closeDropdown"
            >
              <svg class="w-4 h-4 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                  d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
              </svg>
              Hồ sơ cá nhân
            </router-link>
            
            <button
              @click="handleLogout"
              class="w-full flex items-center gap-3 px-4 py-2.5 text-sm text-gray-400 hover:bg-red-500/10 hover:text-red-400 transition-colors border-t border-gray-700/30"
            >
              <svg class="w-4 h-4 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                  d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1" />
              </svg>
              Đăng xuất
            </button>
          </div>
        </Transition>
      </div>
    </div>
  </header>
</template>