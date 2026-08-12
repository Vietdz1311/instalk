<script setup lang="ts">
import { ref, watch, type PropType } from 'vue'
import type { SystemNotification } from '@/stores/adminStore'

// 1. Define Props & Emits
const props = defineProps({
  isOpen: {
    type: Boolean,
    required: true,
  },
  notification: {
    type: Object as PropType<SystemNotification | null>,
    default: null,
  },
  loading: {
    type: Boolean,
    default: false,
  },
})

const emit = defineEmits(['close', 'submit'])

// 2. Define Form State
const initialForm = {
  title: '',
  content: '',
  type: 'SYSTEM' as 'SYSTEM' | 'PERSONAL',
  targetGroup: 'ALL' as 'ALL' | 'USER' | 'ADMIN' | 'AI',
  status: 'DRAFT' as 'ACTIVE' | 'DRAFT' | 'ARCHIVED',
}

const form = ref({ ...initialForm })

// Sync data when open Modal or when change notification (Edit)
watch(
  () => props.isOpen,
  (newVal) => {
    if (newVal) {
      if (props.notification) {
        form.value = {
          title: props.notification.title,
          content: props.notification.content,
          type: props.notification.type,
          targetGroup: props.notification.targetGroup,
          status: props.notification.status,
        }
      } else {
        form.value = { ...initialForm }
      }
    }
  }
)

// 3. Handle Form Logic
function handleClose() {
  if (props.loading) return
  emit('close')
}

function handleSubmit() {
  if (!form.value.title.trim() || !form.value.content.trim()) return
  emit('submit', { ...form.value })
}
</script>

<template>
  <!-- Modal Backdrop -->
  <div
    v-if="isOpen"
    class="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/50 overflow-y-auto"
    @click.self="handleClose"
  >
    <!-- Modal Box -->
    <div class="relative w-full max-w-lg bg-white rounded-xl shadow-2xl overflow-hidden transition-all duration-200">
      
      <!-- Header -->
      <div class="h-16 flex items-center justify-between px-6 border-b border-gray-100">
        <h3 class="text-lg font-bold text-gray-900">
          {{ notification ? 'Chỉnh sửa thông báo' : 'Tạo thông báo mới' }}
        </h3>
        <button
          @click="handleClose"
          class="p-1.5 rounded-lg hover:bg-gray-100 text-gray-400 hover:text-gray-600 transition-colors"
          :disabled="loading"
        >
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
          </svg>
        </button>
      </div>

      <!-- Form Body -->
      <form @submit.prevent="handleSubmit" class="p-6 space-y-4">
        
        <!-- Header title -->
        <div>
          <label class="block text-xs font-semibold text-gray-500 uppercase tracking-wider mb-1.5">
            Tiêu đề <span class="text-red-500">*</span>
          </label>
          <input
            v-model="form.title"
            type="text"
            required
            placeholder="Nhập tiêu đề thông báo..."
            class="w-full px-3.5 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500/20 focus:border-indigo-500 transition-colors text-sm"
          />
        </div>

        <!-- Type & Target Group (2 columns) -->
        <div class="grid grid-cols-2 gap-4">
          <!-- Notification Type -->
          <div>
            <label class="block text-xs font-semibold text-gray-500 uppercase tracking-wider mb-1.5">
              Loại thông báo
            </label>
            <select
              v-model="form.type"
              class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500/20 focus:border-indigo-500 transition-colors text-sm"
            >
              <option value="SYSTEM">Hệ thống (SYSTEM)</option>
              <option value="PERSONAL">Cá nhân (PERSONAL)</option>
            </select>
          </div>

          <!-- Target Group -->
          <div>
            <label class="block text-xs font-semibold text-gray-500 uppercase tracking-wider mb-1.5">
              Đối tượng nhận
            </label>
            <select
              v-model="form.targetGroup"
              class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500/20 focus:border-indigo-500 transition-colors text-sm"
            >
              <option value="ALL">Tất cả (ALL)</option>
              <option value="USER">Người dùng (USER)</option>
              <option value="ADMIN">Quản trị viên (ADMIN)</option>
              <option value="AI">Trợ lý AI (AI)</option>
            </select>
          </div>
        </div>

        <!-- Status -->
        <div>
          <label class="block text-xs font-semibold text-gray-500 uppercase tracking-wider mb-1.5">
            Trạng thái ban đầu
          </label>
          <div class="flex gap-4">
            <label class="flex items-center gap-2 cursor-pointer text-sm text-gray-700">
              <input
                type="radio"
                value="DRAFT"
                v-model="form.status"
                class="text-indigo-600 focus:ring-indigo-500"
              />
              Bản nháp (DRAFT)
            </label>
            <label class="flex items-center gap-2 cursor-pointer text-sm text-gray-700">
              <input
                type="radio"
                value="ACTIVE"
                v-model="form.status"
                class="text-indigo-600 focus:ring-indigo-500"
              />
              Kích hoạt ngay (ACTIVE)
            </label>
          </div>
        </div>

        <!-- Notification Content -->
        <div>
          <label class="block text-xs font-semibold text-gray-500 uppercase tracking-wider mb-1.5">
            Nội dung chi tiết <span class="text-red-500">*</span>
          </label>
          <textarea
            v-model="form.content"
            rows="5"
            required
            placeholder="Viết nội dung thông báo tại đây..."
            class="w-full px-3.5 py-2.5 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500/20 focus:border-indigo-500 transition-colors text-sm resize-none"
          ></textarea>
        </div>

        <!-- Actions Footer -->
        <div class="flex items-center justify-end gap-3 pt-4 border-t border-gray-100">
          <button
            type="button"
            @click="handleClose"
            :disabled="loading"
            class="px-4 py-2 border border-gray-300 rounded-lg text-sm font-medium text-gray-700 hover:bg-gray-50 transition-colors"
          >
            Hủy
          </button>
          <button
            type="submit"
            :disabled="loading"
            class="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 disabled:bg-indigo-400 text-white rounded-lg text-sm font-semibold shadow-md shadow-indigo-600/10 transition-colors flex items-center gap-2"
          >
            <!-- Loading Spinner -->
            <svg
              v-if="loading"
              class="animate-spin h-4 w-4 text-white"
              fill="none"
              viewBox="0 0 24 24"
            >
              <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4" />
              <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z" />
            </svg>
            {{ notification ? 'Cập nhật' : 'Gửi thông báo' }}
          </button>
        </div>

      </form>
    </div>
  </div>
</template>