<script setup lang="ts">
import { onMounted, onUnmounted, ref } from 'vue'
import { useChatStore } from '@/stores/chatStore'
import ChatList from '@/components/chat/ChatList.vue'
import ChatWindow from '@/components/chat/ChatWindow.vue'
import ChatSidebar from '@/components/chat/ChatSidebar.vue'
import CreateGroupModal from '@/components/chat/CreateGroupModal.vue'

const chatStore       = useChatStore()
const showCreateGroup = ref(false)

onMounted(async () => {
  const preservedRoomId = chatStore.activeRoomId
  await chatStore.fetchRooms()
  chatStore.initWebSocket()
  if (preservedRoomId !== null) {
    chatStore.selectRoom(preservedRoomId)
  }
})

onUnmounted(() => {
  chatStore.disconnectWebSocket()
})
</script>

<template>
  <div class="flex-1 flex min-h-0">
    <!-- Conversation list panel -->
    <!-- Mobile: full width, hide when pick room -->
    <!-- Desktop (md+): always display, fixed width 72 -->
    <div
      class="w-full md:w-72 border-r border-gray-100 flex-col shrink-0 bg-white"
      :class="chatStore.activeRoomId ? 'hidden md:flex' : 'flex'"
    >
      <!-- Header -->
      <div class="px-5 py-4 border-b border-gray-100 flex items-center justify-between">
        <div class="flex items-center gap-2">
          <h2 class="text-base font-bold text-gray-900">Tin nhắn</h2>
          <span
            v-if="chatStore.rooms.length"
            class="text-xs font-semibold bg-indigo-100 text-indigo-700 rounded-full px-2.5 py-0.5"
          >{{ chatStore.rooms.length }}</span>
        </div>

        <!-- Button create group -->
        <button
          @click="showCreateGroup = true"
          title="Tạo nhóm chat"
          class="p-1.5 rounded-lg text-gray-400 hover:text-indigo-600 hover:bg-indigo-50 transition-colors"
        >
          <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
              d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2
                 c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857
                 M7 20v-2c0-.656.126-1.283.356-1.857
                 m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0z" />
          </svg>
        </button>
      </div>

      <ChatList />
    </div>

    <!-- Chat window -->
    <!-- Mobile: only display when pick room -->
    <!-- Desktop: always display -->
    <div
      class="flex-1 min-w-0"
      :class="chatStore.activeRoomId ? 'flex' : 'hidden md:flex'"
    >
      <ChatWindow />
    </div>

    <!-- Info / member sidebar — only display on desktop -->
    <div class="hidden lg:flex">
      <ChatSidebar />
    </div>

    <!-- Create group modal -->
    <CreateGroupModal
      v-if="showCreateGroup"
      @close="showCreateGroup = false"
    />
  </div>
</template>