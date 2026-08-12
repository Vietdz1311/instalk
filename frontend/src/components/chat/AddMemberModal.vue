<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useChatStore } from '@/stores/chatStore'
import { chatService } from '@/services/chatService'
import type { ContactUser } from '@/types'

const props = defineProps<{ groupId: number }>()
// eslint-disable-next-line @typescript-eslint/no-unused-vars
const emit = defineEmits<{ (e: 'close'): void }>()

const chatStore = useChatStore()
const search = ref('')
const allUsers = ref<ContactUser[]>([])
const adding = ref<number | null>(null)
const addedIds = ref<Set<number>>(new Set())

onMounted(async () => {
  allUsers.value = await chatService.getUsers()
})

// Filter out existing members
const existingMemberIds = computed(() => {
  const room = chatStore.rooms.find((r) => r.roomId === props.groupId)
  return new Set(room?.members?.map((m) => m.userId) ?? [])
})

const filtered = computed(() =>
  allUsers.value.filter(
    (u) =>
      !existingMemberIds.value.has(u.userId) &&
      !addedIds.value.has(u.userId) &&
      (u.username.toLowerCase().includes(search.value.toLowerCase()) ||
        u.email.toLowerCase().includes(search.value.toLowerCase())),
  ),
)

async function addUser(u: ContactUser) {
  adding.value = u.userId
  try {
    await chatStore.addMember(props.groupId, u.userId)
    addedIds.value.add(u.userId)
  } finally {
    adding.value = null
  }
}
</script>

<template>
  <div
    class="fixed inset-0 z-50 flex items-center justify-center bg-black/60 backdrop-blur-sm"
    @click.self="$emit('close')"
  >
    <div class="relative w-full max-w-sm mx-4 bg-white rounded-2xl shadow-2xl overflow-hidden">
      <!-- Header -->
      <div class="flex items-center justify-between px-5 py-4 border-b border-gray-100">
        <h2 class="text-sm font-bold text-gray-900">Thêm thành viên</h2>
        <button
          @click="$emit('close')"
          class="p-1.5 text-gray-400 hover:text-gray-600 hover:bg-gray-50 rounded-lg transition-colors"
        >
          <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
          </svg>
        </button>
      </div>

      <div class="px-5 py-4">
        <!-- Search -->
        <div class="relative mb-3">
          <svg class="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
          </svg>
          <input
            v-model="search"
            type="search"
            placeholder="Tìm người dùng..."
            class="w-full pl-9 pr-4 py-2 bg-gray-50 border border-gray-200 rounded-xl text-sm placeholder-gray-400 focus:outline-none focus:ring-2 focus:ring-indigo-500/20 focus:border-indigo-500"
          />
        </div>

        <div class="max-h-64 overflow-y-auto divide-y divide-gray-50">
          <div v-if="!filtered.length" class="py-8 text-center text-xs text-gray-400">
            Không còn người dùng để thêm
          </div>
          <div
            v-for="u in filtered"
            :key="u.userId"
            class="flex items-center gap-3 py-2.5"
          >
            <div class="relative shrink-0">
              <div class="w-8 h-8 rounded-full bg-indigo-100 flex items-center justify-center text-indigo-600 font-bold text-xs">
                {{ u.username.charAt(0).toUpperCase() }}
              </div>
              <span
                class="absolute -bottom-0.5 -right-0.5 w-2.5 h-2.5 border-2 border-white rounded-full"
                :class="u.isOnline ? 'bg-emerald-500' : 'bg-gray-300'"
              />
            </div>
            <div class="flex-1 min-w-0">
              <p class="text-xs font-semibold text-gray-800 truncate">{{ u.username }}</p>
              <p class="text-[10px] text-gray-400 truncate">{{ u.email }}</p>
            </div>
            <button
              @click="addUser(u)"
              :disabled="adding === u.userId"
              class="shrink-0 px-3 py-1.5 text-[11px] font-semibold text-white bg-indigo-600 hover:bg-indigo-700 disabled:opacity-50 rounded-lg transition-colors"
            >
              {{ adding === u.userId ? '...' : 'Thêm' }}
            </button>
          </div>
        </div>
      </div>

      <div class="px-5 py-3 border-t border-gray-100 flex justify-end">
        <button
          @click="$emit('close')"
          class="px-4 py-2 text-sm font-medium text-gray-600 hover:bg-gray-50 rounded-xl transition-colors"
        >
          Đóng
        </button>
      </div>
    </div>
  </div>
</template>
