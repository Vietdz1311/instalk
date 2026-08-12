<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useChatStore } from '@/stores/chatStore'
import { chatService } from '@/services/chatService'
import type { ContactUser } from '@/types'

const search = ref('')
const loading = ref(false)
const contacts = ref<ContactUser[]>([])
const chatStore = useChatStore()
const router = useRouter()

onMounted(async () => {
  loading.value = true
  try {
    contacts.value = await chatService.getUsers()
  } finally {
    loading.value = false
  }
})

const filteredContacts = computed(() =>
  contacts.value
    .map((contact) => ({
      ...contact,
      isOnline: chatStore.presenceByUserId.get(contact.userId) ?? contact.isOnline,
    }))
    .filter((contact) =>
      `${contact.username} ${contact.email}`.toLowerCase().includes(search.value.toLowerCase()),
    ),
)

function startChat(contact: ContactUser) {
  chatStore.openDirectChat(contact.userId, contact.username, contact.avatarUrl)
  router.push({ name: 'chat' })
}
</script>

<template>
  <div class="flex-1 min-h-0 overflow-y-auto bg-gradient-to-br from-gray-950 via-indigo-950 to-gray-900 p-6 md:p-8">
    <div class="max-w-2xl mx-auto">
      <div class="mb-8">
        <h1 class="text-2xl font-bold text-white tracking-tight">Danh bạ</h1>
        <p class="text-xs text-gray-400 mt-1">Trạng thái được cập nhật theo thời gian thực.</p>
      </div>

      <input
        v-model="search"
        type="search"
        placeholder="Tìm theo tên hoặc email..."
        class="w-full mb-6 px-4 py-3 bg-white/5 border border-white/10 rounded-xl text-sm text-white placeholder-gray-500 focus:outline-none focus:border-indigo-500"
      />

      <div v-if="loading" class="py-12 text-center text-sm text-gray-400">Đang tải danh bạ...</div>
      <div v-else-if="!filteredContacts.length" class="py-12 text-center text-sm text-gray-400">Không tìm thấy liên hệ.</div>
      <div v-else class="bg-white/5 border border-white/10 rounded-2xl overflow-hidden divide-y divide-white/10">
        <div v-for="contact in filteredContacts" :key="contact.userId" class="flex items-center gap-4 p-4 hover:bg-white/5">
          <div class="relative shrink-0">
            <div class="w-11 h-11 rounded-xl bg-indigo-500/20 text-indigo-300 flex items-center justify-center font-bold">
              {{ contact.username.charAt(0).toUpperCase() }}
            </div>
            <span class="absolute -bottom-0.5 -right-0.5 w-3 h-3 border-2 border-gray-950 rounded-full" :class="contact.isOnline ? 'bg-emerald-400' : 'bg-gray-500'" />
          </div>
          <div class="flex-1 min-w-0">
            <p class="text-sm font-semibold text-white truncate">{{ contact.username }}</p>
            <p class="text-xs text-gray-400 truncate">{{ contact.email }}</p>
          </div>
          <span class="text-[10px] font-bold uppercase px-2.5 py-1 rounded-full" :class="contact.isOnline ? 'bg-emerald-500/15 text-emerald-300' : 'bg-white/5 text-gray-400'">
            {{ contact.isOnline ? 'Online' : 'Offline' }}
          </span>
          <button @click="startChat(contact)" class="px-3 py-2 text-xs font-semibold rounded-lg bg-indigo-600 hover:bg-indigo-500 text-white">Nhắn tin</button>
        </div>
      </div>
    </div>
  </div>
</template>
