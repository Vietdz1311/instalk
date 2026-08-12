<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { notificationService } from '@/services/notificationService'
import { connectNotificationSocket, disconnectNotificationSocket } from '@/services/websocketService'
import type { Notification } from '@/types'

const notifications = ref<Notification[]>([])
const loading = ref(false)

onMounted(() => {
  loadNotifications()

  // Connect WebSocket to receive real-time notifications
  connectNotificationSocket((newNotification: Notification) => {
  const exists = notifications.value.some(n => n.notificationId === newNotification.notificationId)
  if (!exists) {
    notifications.value.unshift(newNotification)
  }
})
})

onUnmounted(() => {
  disconnectNotificationSocket()
})

async function loadNotifications() {
  loading.value = true
  try {
    notifications.value = await notificationService.getUserNotifications()
  } catch (error) {
    console.error('Lỗi khi tải thông báo:', error)
  } finally {
    loading.value = false
  }
}

async function handleMarkAsRead(n: Notification) {
  if (n.isRead) return
  try {
    const updated = await notificationService.markAsRead(n.notificationId)
    const idx = notifications.value.findIndex(item => item.notificationId === n.notificationId)
    if (idx !== -1) {
      notifications.value[idx] = updated
    }
  } catch (error) {
    console.error('Lỗi khi đánh dấu đã đọc:', error)
  }
}

async function handleMarkAllAsRead() {
  try {
    await notificationService.markAllAsRead()
    notifications.value = notifications.value.map(n => ({
      ...n,
      isRead: true
    }))
  } catch (error) {
    console.error('Lỗi khi đánh dấu tất cả đã đọc:', error)
  }
}

function formatTime(iso: string) {
  if (!iso) return ''
  return new Date(iso).toLocaleString('vi-VN', { 
    day: '2-digit', 
    month: '2-digit', 
    hour: '2-digit', 
    minute: '2-digit' 
  })
}
</script>

<template>
  <div class="flex-1 min-h-screen overflow-y-auto bg-gradient-to-br from-gray-950 via-indigo-950 to-gray-900 p-6 md:p-8">
    <div class="max-w-2xl mx-auto">
      
      <!-- Notifications Header -->
      <div class="flex items-center justify-between mb-8">
        <div>
          <h1 class="text-2xl font-bold text-white tracking-tight">Thông báo</h1>
          <p class="text-xs text-gray-400 mt-1">Cập nhật tin tức hệ thống và hoạt động tài khoản của bạn.</p>
        </div>
        
        <button 
          v-if="notifications.length > 0"
          @click="handleMarkAllAsRead"
          class="text-xs font-semibold text-indigo-400 hover:text-indigo-300 px-3 py-2 rounded-xl hover:bg-white/5 border border-transparent hover:border-white/5 transition-all"
        >
          Đánh dấu tất cả đã đọc
        </button>
      </div>

      <div v-if="loading" class="flex flex-col items-center justify-center py-16">
        <svg class="animate-spin h-8 w-8 text-indigo-500 mb-4" fill="none" viewBox="0 0 24 24">
          <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4" />
          <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z" />
        </svg>
        <span class="text-sm font-medium text-slate-400">Đang đồng bộ thông báo...</span>
      </div>

      <div v-else-if="notifications.length" class="bg-white/5 border border-white/10 rounded-2xl backdrop-blur-sm overflow-hidden divide-y divide-white/5 shadow-xl shadow-black/10">
        <div
          v-for="n in notifications"
          :key="n.notificationId"
          @click="handleMarkAsRead(n)"
          class="flex gap-4 p-5 transition-all duration-200 border-l-2 cursor-pointer"
          :class="!n.isRead 
            ? 'bg-indigo-500/[0.04] hover:bg-indigo-500/[0.08] border-indigo-500' 
            : 'hover:bg-white/5 border-transparent'"
        >
          <div 
            class="shrink-0 w-11 h-11 rounded-xl flex items-center justify-center border shadow-inner transition-colors"
            :class="n.type === 'SYSTEM' 
              ? 'bg-amber-500/15 border-amber-500/20 text-amber-400' 
              : 'bg-indigo-500/15 border-indigo-500/20 text-indigo-400'"
          >
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path v-if="n.type === 'SYSTEM'" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                d="M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6 6 0 10-12 0v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9" />
              <path v-else stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
            </svg>
          </div>

          <div class="flex-1 min-w-0">
            <div class="flex items-start justify-between gap-4">
              <p 
                class="text-sm font-semibold transition-colors"
                :class="!n.isRead ? 'text-white' : 'text-gray-300'"
              >
                {{ n.title }}
              </p>
              
              <span v-if="!n.isRead" class="shrink-0 w-2 h-2 bg-indigo-400 rounded-full mt-1.5 shadow-sm shadow-indigo-400/50 animate-pulse" />
            </div>
            
            <p class="text-sm text-gray-400 mt-1 leading-relaxed">{{ n.content }}</p>
            
            <div class="flex items-center gap-1.5 text-gray-500 mt-2.5">
              <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
              </svg>
              <span class="text-xs tracking-wide">{{ formatTime(n.createdAt) }}</span>
            </div>
          </div>
        </div>
      </div>

      <div v-else class="flex flex-col items-center justify-center py-16 px-6 text-center bg-white/5 border border-white/10 rounded-2xl backdrop-blur-sm">
        <div class="w-12 h-12 bg-white/5 border border-white/10 rounded-xl flex items-center justify-center mb-4 text-gray-500">
          <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M20 13V6a2 2 0 00-2-2H6a2 2 0 00-2 2v7m16 0a2 2 0 01-2 2H6a2 2 0 01-2-2m16 0v5a2 2 0 01-2 2H6a2 2 0 01-2-2v-5" />
          </svg>
        </div>
        <h3 class="text-sm font-semibold text-white">Hộp thư thông báo trống</h3>
        <p class="text-xs text-gray-500 mt-1">Bạn hiện không có thông báo mới nào từ hệ thống.</p>
      </div>

    </div>
  </div>
</template>