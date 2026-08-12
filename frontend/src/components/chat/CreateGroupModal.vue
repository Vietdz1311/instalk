<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useChatStore } from '@/stores/chatStore'
import { chatService } from '@/services/chatService'
import type { ContactUser } from '@/types'

const emit = defineEmits<{ (e: 'close'): void }>()

const chatStore = useChatStore()

const groupName = ref('')
const search = ref('')
const selectedIds = ref<Set<number>>(new Set())
const allUsers = ref<ContactUser[]>([])
const creating = ref(false)
const error = ref('')

onMounted(async () => {
  allUsers.value = await chatService.getUsers()
})

const filtered = computed(() =>
  allUsers.value.filter((u) =>
    u.username.toLowerCase().includes(search.value.toLowerCase()) ||
    u.email.toLowerCase().includes(search.value.toLowerCase()),
  ),
)

function toggle(userId: number) {
  if (selectedIds.value.has(userId)) {
    selectedIds.value.delete(userId)
  } else {
    selectedIds.value.add(userId)
  }
}

async function submit() {
  if (!groupName.value.trim()) {
    error.value = 'Vui lòng nhập tên nhóm'
    return
  }
  creating.value = true
  error.value = ''
  try {
    await chatStore.createGroup(groupName.value.trim(), Array.from(selectedIds.value))
    emit('close')
  } catch (e: any) {
    error.value = e?.response?.data?.message ?? 'Tạo nhóm thất bại'
  } finally {
    creating.value = false
  }
}
</script>

<template>
  <!-- Backdrop -->
  <div
    class="fixed inset-0 z-50 flex items-center justify-center bg-black/60 backdrop-blur-sm"
    @click.self="$emit('close')"
  >
    <div class="relative w-full max-w-md mx-4 bg-white rounded-2xl shadow-2xl overflow-hidden">
      <!-- Header -->
      <div class="flex items-center justify-between px-6 py-4 border-b border-gray-100">
        <div>
          <h2 class="text-base font-bold text-gray-900">Tạo nhóm chat mới</h2>
          <p class="text-xs text-gray-400 mt-0.5">Chọn thành viên để bắt đầu</p>
        </div>
        <button
          @click="$emit('close')"
          class="p-2 text-gray-400 hover:text-gray-600 hover:bg-gray-50 rounded-xl transition-colors"
        >
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
          </svg>
        </button>
      </div>

      <div class="px-6 py-4 space-y-4">
        <!-- Group name input -->
        <div>
          <label class="block text-xs font-semibold text-gray-600 mb-1.5">Tên nhóm <span class="text-red-500">*</span></label>
          <input
            v-model="groupName"
            type="text"
            placeholder="Nhập tên nhóm..."
            class="w-full px-4 py-2.5 bg-gray-50 border border-gray-200 rounded-xl text-sm text-gray-800 placeholder-gray-400 focus:outline-none focus:ring-2 focus:ring-indigo-500/20 focus:border-indigo-500 transition-all"
          />
        </div>

        <!-- Search members -->
        <div>
          <label class="block text-xs font-semibold text-gray-600 mb-1.5">
            Thêm thành viên
            <span v-if="selectedIds.size" class="ml-2 bg-indigo-100 text-indigo-700 rounded-full px-2 py-0.5 text-[10px] font-bold">
              {{ selectedIds.size }} đã chọn
            </span>
          </label>
          <div class="relative mb-2">
            <svg class="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
            </svg>
            <input
              v-model="search"
              type="search"
              placeholder="Tìm người dùng..."
              class="w-full pl-9 pr-4 py-2 bg-gray-50 border border-gray-200 rounded-xl text-sm placeholder-gray-400 focus:outline-none focus:ring-2 focus:ring-indigo-500/20 focus:border-indigo-500 transition-all"
            />
          </div>

          <!-- User list -->
          <div class="max-h-52 overflow-y-auto divide-y divide-gray-50 border border-gray-100 rounded-xl">
            <div v-if="!filtered.length" class="py-6 text-center text-xs text-gray-400">
              Không tìm thấy người dùng
            </div>
            <button
              v-for="u in filtered"
              :key="u.userId"
              @click="toggle(u.userId)"
              class="w-full flex items-center gap-3 px-4 py-2.5 hover:bg-gray-50 transition-colors text-left"
              :class="selectedIds.has(u.userId) ? 'bg-indigo-50/60' : ''"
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
              <!-- Checkbox -->
              <div
                class="w-5 h-5 rounded-md border-2 flex items-center justify-center transition-all shrink-0"
                :class="selectedIds.has(u.userId)
                  ? 'bg-indigo-600 border-indigo-600'
                  : 'bg-white border-gray-300'"
              >
                <svg v-if="selectedIds.has(u.userId)" class="w-3 h-3 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="3" d="M5 13l4 4L19 7" />
                </svg>
              </div>
            </button>
          </div>
        </div>

        <!-- Error -->
        <p v-if="error" class="text-xs text-red-500 font-medium">{{ error }}</p>
      </div>

      <!-- Footer -->
      <div class="px-6 py-4 border-t border-gray-100 flex items-center justify-end gap-3">
        <button
          @click="$emit('close')"
          class="px-4 py-2 text-sm font-medium text-gray-600 hover:text-gray-800 hover:bg-gray-50 rounded-xl transition-colors"
        >
          Hủy
        </button>
        <button
          @click="submit"
          :disabled="creating || !groupName.trim()"
          class="px-5 py-2 text-sm font-semibold text-white bg-indigo-600 hover:bg-indigo-700 disabled:bg-gray-200 disabled:text-gray-400 rounded-xl transition-all shadow-md shadow-indigo-600/10 disabled:shadow-none"
        >
          <span v-if="creating">Đang tạo...</span>
          <span v-else>Tạo nhóm</span>
        </button>
      </div>
    </div>
  </div>
</template>
