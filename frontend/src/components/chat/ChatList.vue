<script setup lang="ts">
import { computed, ref } from 'vue'
import { useChatStore } from '@/stores/chatStore'
import { useAuthStore } from '@/stores/authStore'
import CreateGroupModal from './CreateGroupModal.vue'
import type { ChatRoom } from '@/stores/chatStore'

const chatStore = useChatStore()
const authStore = useAuthStore()
const search = ref('')
const showCreateGroup = ref(false)

const filtered = computed(() =>
  chatStore.rooms.filter((r) => {
    const name = r.roomName ?? r.members?.find(m => m.userId !== authStore.currentUser?.userId)?.username ?? ''
    return name.toLowerCase().includes(search.value.toLowerCase())
  }),
)

function roomDisplayName(room: ChatRoom) {
  if (room.roomType === 'GROUP') return room.roomName ?? 'Nhóm chat'
  const other = room.members?.find(m => m.userId !== authStore.currentUser?.userId)
  return other?.username ?? 'Người dùng'
}

function roomAvatar(room: ChatRoom): string {
  if (room.roomType === 'GROUP') return ''
  const other = room.members?.find(m => m.userId !== authStore.currentUser?.userId)
  return other?.avatarUrl ?? ''
}

function isOnline(room: ChatRoom): boolean {
  if (room.roomType === 'GROUP') return false
  const other = room.members?.find(m => m.userId !== authStore.currentUser?.userId)
  return other?.isOnline ?? false
}

function formatTime(dateStr?: string) {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  const now = new Date()
  if (d.toDateString() === now.toDateString()) {
    return d.toLocaleTimeString('vi-VN', { hour: '2-digit', minute: '2-digit' })
  }
  return d.toLocaleDateString('vi-VN', { day: '2-digit', month: '2-digit' })
}
</script>

<template>
  <div class="flex flex-col h-full bg-white text-gray-800">
    <!-- Search Box -->
    <div class="p-4 border-b border-gray-200/60 bg-white shrink-0">
      <div class="relative">
        <span class="absolute inset-y-0 left-0 flex items-center pl-3 pointer-events-none text-gray-400">
          <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
          </svg>
        </span>
        <input
          v-model="search"
          type="search"
          placeholder="Tìm kiếm cuộc trò chuyện..."
          class="w-full pl-9 pr-4 py-2 bg-gray-50 border border-gray-200 rounded-xl text-sm text-gray-800 placeholder-gray-400 focus:outline-none focus:ring-2 focus:ring-indigo-500/10 focus:border-indigo-500 focus:bg-white transition-all"
        />
      </div>
    </div>

    <!-- Chat List Area -->
    <div class="flex-1 overflow-y-auto divide-y divide-gray-100/60">
      <!-- Loading Skeleton -->
      <div v-if="chatStore.loading && !chatStore.rooms.length" class="flex flex-col gap-4 p-4">
        <div v-for="i in 5" :key="i" class="flex items-center gap-3 animate-pulse">
          <div class="w-11 h-11 rounded-full bg-gray-100 shrink-0" />
          <div class="flex-1 flex flex-col gap-2">
            <div class="h-3.5 bg-gray-150 rounded w-3/4" />
            <div class="h-3 bg-gray-100 rounded w-1/2" />
          </div>
        </div>
      </div>

      <!-- Empty State -->
      <div v-else-if="!filtered.length" class="flex flex-col items-center justify-center py-20 px-6 text-center">
        <div class="w-14 h-14 bg-gray-50 border border-gray-100 rounded-full flex items-center justify-center mb-4 text-gray-400">
          <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
              d="M8 10h.01M12 10h.01M16 10h.01M9 16H5a2 2 0 01-2-2V6a2 2 0 012-2h14a2 2 0 012 2v8a2 2 0 01-2 2h-5l-3 3-3-3z" />
          </svg>
        </div>
        <h4 class="text-sm font-bold text-gray-900 mb-1">Không tìm thấy cuộc trò chuyện</h4>
        <p class="text-xs text-gray-400 max-w-xs">Hãy bắt đầu một cuộc trò chuyện mới ngay thôi.</p>
      </div>

      <!-- Room Items -->
      <button
        v-for="room in filtered"
        :key="room.roomId"
        @click="chatStore.selectRoom(room.roomId)"
        class="w-full flex items-center gap-3 px-4 py-3.5 transition-all text-left border-b border-gray-100/50"
        :class="chatStore.activeRoomId === room.roomId
          ? 'bg-indigo-50/60 hover:bg-indigo-50/80'
          : 'hover:bg-gray-50/80 bg-white'"
      >
        <!-- Avatar Wrapper -->
        <div class="relative shrink-0">
          <div class="w-11 h-11 rounded-full overflow-hidden bg-indigo-50/80 border border-indigo-100 flex items-center justify-center shadow-sm">
            <img v-if="roomAvatar(room)" :src="roomAvatar(room)" :alt="roomDisplayName(room)" class="w-full h-full object-cover" />
            <span v-else class="text-indigo-600 font-bold text-sm">
              {{ roomDisplayName(room).charAt(0).toUpperCase() }}
            </span>
          </div>
          <!-- Online Indicator -->
          <span
            v-if="room.roomType === 'PRIVATE' && isOnline(room)"
            class="absolute bottom-0 right-0 w-3 h-3 bg-emerald-500 border-2 border-white rounded-full shadow-sm"
          />
          <!-- Group Icon Badge -->
          <div v-if="room.roomType === 'GROUP'"
            class="absolute -bottom-0.5 -right-0.5 w-4 h-4 bg-indigo-600 border-2 border-white rounded-full flex items-center justify-center shadow-sm">
            <svg class="w-2.5 h-2.5 text-white" fill="currentColor" viewBox="0 0 20 20">
              <path d="M13 6a3 3 0 11-6 0 3 3 0 016 0zM18 8a2 2 0 11-4 0 2 2 0 014 0zM14 15a4 4 0 00-8 0v1h8v-1zM6 8a2 2 0 11-4 0 2 2 0 014 0zM16 18v-1a5.972 5.972 0 00-.75-2.906A3.005 3.005 0 0119 15v1h-3zM4.75 12.094A5.973 5.973 0 004 15v1H1v-1a3 3 0 013.75-2.906z" />
            </svg>
          </div>
        </div>

        <!-- Room Meta Info -->
        <div class="flex-1 min-w-0">
          <div class="flex items-center justify-between gap-2">
            <span
              class="text-sm font-semibold truncate transition-colors"
              :class="chatStore.activeRoomId === room.roomId ? 'text-indigo-700 font-bold' : 'text-gray-900'"
            >
              {{ roomDisplayName(room) }}
            </span>
            <span class="text-[11px] font-medium text-gray-400 shrink-0">
              {{ formatTime(room.lastMessage?.sentAt) }}
            </span>
          </div>
          <div class="flex items-center justify-between gap-2 mt-0.5">
            <p
              class="text-xs truncate transition-colors"
              :class="room.unreadCount ? 'text-gray-800 font-medium' : 'text-gray-400/90'"
            >
              <template v-if="room.lastMessage?.isDeleted">
                <span class="italic">Tin nhắn đã bị xóa</span>
              </template>
              <template v-else>
                {{ room.lastMessage?.content ?? 'Chưa có tin nhắn' }}
              </template>
            </p>
            <!-- Unread Badge -->
            <span v-if="room.unreadCount"
              class="shrink-0 min-w-[18px] h-[18px] bg-indigo-600 text-white text-[10px] font-bold rounded-full flex items-center justify-center px-1 shadow-md shadow-indigo-600/10">
              {{ room.unreadCount > 99 ? '99+' : room.unreadCount }}
            </span>
          </div>
        </div>
      </button>
    </div>

    <!-- Action Bottom Footer -->
    <div class="p-4 border-t border-gray-200/60 bg-white shrink-0">
      <button
        @click="showCreateGroup = true"
        class="w-full flex items-center justify-center gap-2 px-4 py-2.5 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold rounded-xl text-sm shadow-md shadow-indigo-600/10 transition-all hover:-translate-y-0.5 active:translate-y-0"
      >
        <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0z" />
        </svg>
        Tạo nhóm chat mới
      </button>
    </div>
  </div>

  <!-- Create Group Modal -->
  <CreateGroupModal v-if="showCreateGroup" @close="showCreateGroup = false" />
</template>