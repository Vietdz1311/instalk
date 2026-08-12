<script setup lang="ts">
import { computed, ref } from 'vue'
import { useAuthStore } from '@/stores/authStore'
import { useChatStore } from '@/stores/chatStore'
import type { MessageItem } from '@/stores/chatStore'

const props = defineProps<{
  message: MessageItem
  showAvatar?: boolean
}>()

const authStore  = useAuthStore()
const chatStore  = useChatStore()

const isMine  = computed(() => props.message.senderId === authStore.currentUser?.userId)
const isAI    = computed(() => props.message.isAiTriggered || props.message.senderUsername === 'AI Assistant')
const deleted = computed(() => props.message.isDeleted)
const edited  = computed(() => !!props.message.editedAt && !deleted.value)
const hasAttachments = computed(() => (props.message.attachments?.length ?? 0) > 0)

// ── Edit state ────────────────────────────────────────────
const editing     = ref(false)
const editContent = ref('')
const saving      = ref(false)

function startEdit() {
  editContent.value = props.message.content ?? ''
  editing.value = true
}

function cancelEdit() {
  editing.value = false
}

async function submitEdit() {
  const text = editContent.value.trim()
  if (!text || text === props.message.content) { editing.value = false; return }
  saving.value = true
  try {
    await chatStore.editMessage(props.message.messageId, text)
    editing.value = false
  } finally {
    saving.value = false
  }
}

function handleEditKey(e: KeyboardEvent) {
  if (e.key === 'Enter' && !e.shiftKey) { e.preventDefault(); submitEdit() }
  if (e.key === 'Escape') cancelEdit()
}

// ── Delete ────────────────────────────────────────────────
async function handleDelete() {
  if (!confirm('Bạn có chắc muốn xóa tin nhắn này?')) return
  await chatStore.deleteMessage(props.message.messageId)
}

// ── Attachments ───────────────────────────────────────────
function openImage(url: string) {
  window.open(url, '_blank')
}

function formatTime(dateStr: string) {
  return new Date(dateStr).toLocaleTimeString('vi-VN', { hour: '2-digit', minute: '2-digit' })
}
</script>

<template>
  <div
    class="flex gap-2.5 group/row"
    :class="isMine ? 'flex-row-reverse' : 'flex-row'"
  >
    <!-- Avatar -->
    <div v-if="!isMine" class="shrink-0 self-end mb-1 w-8">
      <div
        v-if="showAvatar"
        class="w-8 h-8 rounded-full overflow-hidden flex items-center justify-center"
        :class="isAI ? 'bg-violet-100' : 'bg-indigo-100'"
      >
        <img
          v-if="message.senderAvatarUrl"
          :src="message.senderAvatarUrl"
          :alt="message.senderUsername"
          class="w-full h-full object-cover"
        />
        <svg v-else-if="isAI" class="w-4 h-4 text-violet-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
            d="M9.75 17L9 20l-1 1h8l-1-1-.75-3M3 13h18M5 17H3a2 2 0 01-2-2V5a2 2 0 012-2h16a2 2 0 012 2v10a2 2 0 01-2 2h-2" />
        </svg>
        <span v-else class="text-indigo-700 font-semibold text-xs">
          {{ message.senderUsername.charAt(0).toUpperCase() }}
        </span>
      </div>
    </div>

    <!-- Bubble + actions wrapper -->
    <div
      class="flex items-end gap-1.5 max-w-[72%]"
      :class="isMine ? 'flex-row-reverse' : 'flex-row'"
    >
      <!-- Action buttons — show when hover -->
      <div
        v-if="isMine && !deleted"
        class="flex flex-col gap-0.5 opacity-0 group-hover/row:opacity-100 transition-opacity shrink-0 mb-1"
      >
        <!-- Edit: only for text content -->
        <button
          v-if="message.content"
          @click="startEdit"
          title="Sửa tin nhắn"
          class="p-1 rounded-lg text-gray-400 hover:text-indigo-600 hover:bg-indigo-50 transition-colors"
        >
          <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
              d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5
                 m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" />
          </svg>
        </button>
        <!-- Delete -->
        <button
          @click="handleDelete"
          title="Xóa tin nhắn"
          class="p-1 rounded-lg text-gray-400 hover:text-red-500 hover:bg-red-50 transition-colors"
        >
          <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
              d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7
                 m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
          </svg>
        </button>
      </div>

      <!-- Bubble column -->
      <div class="flex flex-col" :class="isMine ? 'items-end' : 'items-start'">
        <!-- Sender name (group chat) -->
        <span
          v-if="!isMine && showAvatar"
          class="text-xs mb-1 ml-1"
          :class="isAI ? 'text-violet-600 font-semibold' : 'text-gray-500'"
        >
          {{ isAI ? '🤖 AI Assistant' : message.senderUsername }}
        </span>

        <!-- ── Editing ── -->
        <div v-if="editing" class="w-64">
          <textarea
            v-model="editContent"
            @keydown="handleEditKey"
            rows="2"
            class="w-full px-3 py-2 text-sm bg-white border-2 border-indigo-400 rounded-xl resize-none focus:outline-none"
            autofocus
          />
          <div class="flex gap-2 mt-1.5 justify-end">
            <button
              @click="cancelEdit"
              class="text-xs px-2.5 py-1 rounded-lg bg-gray-100 text-gray-600 hover:bg-gray-200 transition-colors"
            >Hủy</button>
            <button
              @click="submitEdit"
              :disabled="saving"
              class="text-xs px-2.5 py-1 rounded-lg bg-indigo-600 text-white hover:bg-indigo-700 disabled:opacity-50 transition-colors"
            >
              {{ saving ? 'Đang lưu...' : 'Lưu' }}
            </button>
          </div>
        </div>

        <!-- ── message deleted ── -->
        <div
          v-else-if="deleted"
          class="px-4 py-2 rounded-2xl text-sm italic text-gray-400 bg-gray-100 border border-gray-200"
          :class="isMine ? 'rounded-br-sm' : 'rounded-bl-sm'"
        >
          <span class="flex items-center gap-1.5">
            <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                d="M18.364 18.364A9 9 0 005.636 5.636m12.728 12.728A9 9 0 015.636 5.636
                   m12.728 12.728L5.636 5.636" />
            </svg>
            Tin nhắn đã bị xóa
          </span>
        </div>

        <template v-else>
          <div
            v-if="hasAttachments"
            class="grid gap-1"
            :class="[
              message.attachments!.length === 1 ? 'grid-cols-1' : 'grid-cols-2',
              message.content ? 'mb-1' : '',
            ]"
            style="max-width: 260px"
          >
            <img
              v-for="att in message.attachments"
              :key="att.attachmentId"
              :src="att.fileUrl"
              class="rounded-xl object-cover w-full h-auto max-h-64 cursor-pointer hover:opacity-90 transition-opacity border border-gray-100"
              @click="openImage(att.fileUrl)"
            />
          </div>

          <div
            v-if="message.content"
            class="px-4 py-2.5 rounded-2xl text-sm leading-relaxed break-words whitespace-pre-wrap"
            :class="{
              'bg-indigo-600 text-white rounded-br-sm shadow-sm shadow-indigo-600/20': isMine,
              'bg-white border border-gray-100 text-gray-800 rounded-bl-sm shadow-xs': !isMine && !isAI,
              'bg-violet-50 border border-violet-100 text-gray-800 rounded-bl-sm': !isMine && isAI,
            }"
          >
            {{ message.content }}
          </div>
        </template>

        <div
          class="flex items-center gap-1.5 mt-1 mx-1 opacity-0 group-hover/row:opacity-100 transition-opacity"
        >
          <span v-if="edited" class="text-[10px] text-gray-400 italic">đã chỉnh sửa ·</span>
          <span class="text-[10px] text-gray-400">{{ formatTime(message.sentAt) }}</span>

          <template v-if="isMine && !deleted">
            <svg v-if="message.status === 'SENT'" class="w-3.5 h-3.5 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M5 13l4 4L19 7" />
            </svg>
            <svg v-else-if="message.status === 'DELIVERED'" class="w-3.5 h-3.5 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M4 13l4 4L18 7M9 13l4 4L23 7" />
            </svg>
            <svg v-else class="w-3.5 h-3.5 text-indigo-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M4 13l4 4L18 7M9 13l4 4L23 7" />
            </svg>
          </template>
        </div>
      </div>
    </div>
  </div>
</template>