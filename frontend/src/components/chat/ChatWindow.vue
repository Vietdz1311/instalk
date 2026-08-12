<script setup lang="ts">
import { ref, computed, nextTick, watch, onMounted } from 'vue'
import { useChatStore } from '@/stores/chatStore'
import { useAuthStore } from '@/stores/authStore'
import MessageBubble from './MessageBubble.vue'
import { uploadImagesToCloudinary, type UploadedAttachment } from '@/services/cloudinaryUpload'

const chatStore = useChatStore()
const authStore = useAuthStore()

const input = ref('')
const messagesEnd = ref<HTMLElement | null>(null)
const isGroupChat = computed(() => chatStore.activeRoom?.roomType === 'GROUP')

const fileInputRef = ref<HTMLInputElement | null>(null)
const selectedFiles = ref<File[]>([])
const previewUrls = ref<string[]>([])
const isUploading = ref(false)
const uploadError = ref('')

const MAX_FILES = 5
const MAX_SIZE_MB = 5

function openFilePicker() {
  fileInputRef.value?.click()
}

function onFilesSelected(e: Event) {
  const target = e.target as HTMLInputElement
  if (!target.files || target.files.length === 0) return

  uploadError.value = ''
  const files = Array.from(target.files)

  for (const f of files) {
    if (!f.type.startsWith('image/')) {
      uploadError.value = 'Chỉ hỗ trợ file ảnh'
      continue
    }
    const MAX_SIZE_MB = Number(import.meta.env.VITE_MAX_FILE_SIZE_MB) || 5

if (f.size > MAX_SIZE_MB * 1024 * 1024) {
  uploadError.value = `Ảnh ${f.name} vượt quá ${MAX_SIZE_MB}MB`
  continue
}
    if (selectedFiles.value.length >= MAX_FILES) {
      uploadError.value = `Tối đa ${MAX_FILES} ảnh/tin nhắn`
      break
    }
    selectedFiles.value.push(f)
    previewUrls.value.push(URL.createObjectURL(f))
  }

  target.value = ''
}

function removeSelectedFile(index: number) {
  URL.revokeObjectURL(previewUrls.value[index])
  selectedFiles.value.splice(index, 1)
  previewUrls.value.splice(index, 1)
}

function clearSelectedFiles() {
  previewUrls.value.forEach(url => URL.revokeObjectURL(url))
  selectedFiles.value = []
  previewUrls.value = []
}

// ── Scroll ────────────────────────────────────────────────────
function scrollToBottom() {
  nextTick(() => messagesEnd.value?.scrollIntoView({ behavior: 'smooth' }))
}

watch(() => chatStore.activeMessages.length, scrollToBottom)
onMounted(scrollToBottom)

async function sendMessage() {
  const content = input.value.trim()
  const hasFiles = selectedFiles.value.length > 0

  if (!content && !hasFiles) return
  if (isUploading.value) return

  let attachments: UploadedAttachment[] | undefined

  if (hasFiles) {
    isUploading.value = true
    uploadError.value = ''
    try {
      attachments = await uploadImagesToCloudinary(selectedFiles.value)
    } catch (err) {
      console.error('Upload ảnh thất bại:', err)
      uploadError.value = 'Gửi ảnh thất bại, thử lại nhé'
      isUploading.value = false
      return
    }
    isUploading.value = false
  }

  input.value = ''
  clearSelectedFiles()

  chatStore.sendMessage(content, attachments)
}

function handleKeydown(e: KeyboardEvent) {
  if (e.key === 'Enter' && !e.shiftKey) {
    e.preventDefault()
    sendMessage()
  }
}

function getRoomTitle() {
  const room = chatStore.activeRoom
  if (!room) return ''
  if (room.roomType === 'GROUP') return room.roomName ?? 'Nhóm chat'
  const other = room.members?.find(m => m.userId !== authStore.currentUser?.userId)
  return other?.username ?? 'Chat'
}

function getRoomOnlineStatus() {
  const room = chatStore.activeRoom
  if (!room || room.roomType === 'GROUP') return null
  return room.members?.find(m => m.userId !== authStore.currentUser?.userId)?.isOnline ?? false
}

function shouldShowAvatar(index: number) {
  const msgs = chatStore.activeMessages
  if (index === 0) return true
  return msgs[index].senderId !== msgs[index - 1].senderId
}
</script>

<template>
  <!-- Empty state -->
  <div v-if="!chatStore.activeRoomId"
    class="flex-1 flex flex-col items-center justify-center bg-gray-50/50 text-center p-8">
    <div class="w-20 h-20 bg-indigo-50 border border-indigo-100 rounded-full flex items-center justify-center mb-5 text-indigo-500 shadow-sm">
      <svg class="w-9 h-9" fill="none" stroke="currentColor" viewBox="0 0 24 24">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
          d="M8 10h.01M12 10h.01M16 10h.01M9 16H5a2 2 0 01-2-2V6a2 2 0 012-2h14a2 2 0 012 2v8a2 2 0 01-2 2h-5l-3 3-3-3z" />
      </svg>
    </div>
    <h3 class="text-base font-bold text-gray-900">Chọn một cuộc trò chuyện</h3>
    <p class="text-xs text-gray-400 mt-1.5 max-w-xs leading-relaxed">Chọn một cuộc trò chuyện từ danh sách bên trái hoặc bắt đầu một cuộc chat mới.</p>
  </div>

  <!-- Chat window -->
  <div v-else class="flex-1 flex flex-col min-w-0 bg-white">
    <!-- Header -->
    <div class="h-16 bg-white border-b border-gray-200/60 flex items-center px-5 gap-3 shrink-0">
      <div class="relative shrink-0">
        <div class="w-10 h-10 bg-indigo-50 border border-indigo-100 rounded-full flex items-center justify-center text-indigo-600 font-bold text-sm shadow-sm">
          {{ getRoomTitle().charAt(0).toUpperCase() }}
        </div>
        <span v-if="getRoomOnlineStatus() === true"
          class="absolute bottom-0 right-0 w-2.5 h-2.5 bg-emerald-500 border-2 border-white rounded-full shadow-sm" />
      </div>

      <div class="flex-1 min-w-0">
        <p class="text-sm font-bold text-gray-900 truncate">{{ getRoomTitle() }}</p>
        <p class="text-[11px] font-medium transition-colors mt-0.5">
          <template v-if="isGroupChat">
            <span class="text-gray-400">{{ chatStore.activeRoom?.members?.length ?? 0 }} thành viên</span>
            <span class="text-emerald-600 ml-1">
              · {{ (chatStore.activeRoom?.members ?? []).filter(m => m.isOnline).length }} online
            </span>
          </template>
          <template v-else>
            <span :class="getRoomOnlineStatus() ? 'text-emerald-600' : 'text-gray-400'">
              {{ getRoomOnlineStatus() ? 'Đang hoạt động' : 'Không hoạt động' }}
            </span>
          </template>
        </p>
      </div>

      <!-- Header actions -->
      <div class="flex items-center gap-1.5">
        <button class="p-2 text-gray-400 hover:text-gray-600 hover:bg-gray-50 rounded-xl transition-colors" title="Tìm kiếm">
          <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
          </svg>
        </button>
        <button class="p-2 text-gray-400 hover:text-gray-600 hover:bg-gray-50 rounded-xl transition-colors" title="Thông tin">
          <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
          </svg>
        </button>
      </div>
    </div>

    <!-- Messages area -->
    <div class="flex-1 overflow-y-auto px-5 py-4 flex flex-col gap-3 bg-gray-50/40">
      <!-- Loading -->
      <div v-if="chatStore.loading" class="flex flex-col gap-4">
        <div v-for="i in 4" :key="i" class="flex gap-2.5 animate-pulse" :class="i % 2 ? '' : 'flex-row-reverse'">
          <div class="w-8 h-8 rounded-full bg-gray-200 shrink-0 self-end" />
          <div class="h-10 rounded-2xl bg-gray-200" :style="{ width: `${140 + i * 20}px` }" />
        </div>
      </div>

      <!-- Empty -->
      <div v-else-if="!chatStore.activeMessages.length"
        class="flex-1 flex flex-col items-center justify-center text-center py-12">
        <p class="text-xs text-gray-400 font-medium">Chưa có tin nhắn. Hãy bắt đầu cuộc trò chuyện!</p>
      </div>

      <!-- Message list -->
      <template v-else>
        <MessageBubble
          v-for="(msg, idx) in chatStore.activeMessages"
          :key="msg.messageId"
          :message="msg"
          :show-avatar="shouldShowAvatar(idx)"
        />
      </template>

      <div ref="messagesEnd"></div>
    </div>

    <!-- Input area -->
    <div class="bg-white border-t border-gray-200/60 px-4 py-3 shrink-0">

      <div v-if="previewUrls.length" class="flex gap-2 mb-2.5 flex-wrap">
        <div v-for="(url, idx) in previewUrls" :key="idx" class="relative group shrink-0">
          <img :src="url" class="w-16 h-16 object-cover rounded-xl border border-gray-200" />
          <button
            @click="removeSelectedFile(idx)"
            class="absolute -top-1.5 -right-1.5 w-5 h-5 flex items-center justify-center bg-gray-900 text-white rounded-full text-xs shadow-md opacity-0 group-hover:opacity-100 transition-opacity"
            title="Xóa ảnh"
          >
            ✕
          </button>
        </div>
      </div>

      <p v-if="uploadError" class="text-[11px] text-red-500 font-medium mb-1.5 ml-1">{{ uploadError }}</p>

      <div class="flex items-end gap-2">
        <!-- Attach file -->
        <input
          ref="fileInputRef"
          type="file"
          accept="image/*"
          multiple
          class="hidden"
          @change="onFilesSelected"
        />
        <button
          @click="openFilePicker"
          :disabled="isUploading"
          class="p-2.5 text-gray-400 hover:text-indigo-600 hover:bg-indigo-50/50 rounded-xl transition-colors shrink-0 mb-0.5 disabled:opacity-50 disabled:cursor-not-allowed"
          title="Đính kèm ảnh"
        >
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
              d="M15.172 7l-6.586 6.586a2 2 0 102.828 2.828l6.414-6.586a4 4 0 00-5.656-5.656l-6.415 6.585a6 6 0 108.486 8.486L20.5 13" />
          </svg>
        </button>

        <!-- Text input -->
        <div class="flex-1 relative">
          <textarea
            v-model="input"
            @keydown="handleKeydown"
            placeholder="Nhập tin nhắn... (Enter để gửi)"
            rows="1"
            class="w-full pl-4 pr-10 py-2.5 bg-gray-50 border border-gray-200 rounded-xl text-sm text-gray-800 placeholder-gray-400 focus:outline-none focus:ring-2 focus:ring-indigo-500/10 focus:border-indigo-500 focus:bg-white transition-all resize-none max-h-32"
            style="overflow-y: auto; field-sizing: content;"
          ></textarea>
          <!-- Emoji -->
          <button class="absolute right-3 bottom-3 text-gray-400 hover:text-gray-600 transition-colors" title="Emoji">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                d="M14.828 14.828a4 4 0 01-5.656 0M9 10h.01M15 10h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
            </svg>
          </button>
        </div>

        <!-- Send button -->
        <button
          @click="sendMessage"
          :disabled="(!input.trim() && !selectedFiles.length) || isUploading"
          class="shrink-0 mb-0.5 p-2.5 flex items-center justify-center bg-indigo-600 hover:bg-indigo-700 disabled:bg-gray-100 disabled:text-gray-300 text-white font-semibold rounded-xl shadow-md shadow-indigo-600/10 transition-all enabled:hover:-translate-y-0.5 enabled:active:translate-y-0 disabled:cursor-not-allowed"
          title="Gửi tin nhắn"
        >
          <svg v-if="isUploading" class="w-5 h-5 animate-spin" fill="none" viewBox="0 0 24 24">
            <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"/>
            <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z"/>
          </svg>
          <svg v-else class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 19l9 2-9-18-9 18 9-2zm0 0v-8" />
          </svg>
        </button>
      </div>
      <p class="text-[11px] text-gray-400 font-medium mt-1.5 ml-1.5 flex items-center gap-1">
        Nhập <span class="text-indigo-600 font-bold bg-indigo-50 px-1 py-0.5 rounded">@AI</span> để hỏi trợ lý thông minh
      </p>
    </div>
  </div>
</template>