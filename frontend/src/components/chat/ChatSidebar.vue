<script setup lang="ts">
import { computed, ref } from 'vue'
import { useChatStore } from '@/stores/chatStore'
import { useAuthStore } from '@/stores/authStore'
import AddMemberModal from './AddMemberModal.vue'

const chatStore = useChatStore()
const authStore = useAuthStore()
const showAddMember = ref(false)
const confirmLeave = ref(false)
const removingUserId = ref<number | null>(null)

const room = computed(() => chatStore.activeRoom)
const isGroup = computed(() => room.value?.roomType === 'GROUP')
const myUserId = computed(() => authStore.currentUser?.userId)

const otherMembers = computed(() =>
  room.value?.members?.filter(m => m.userId !== myUserId.value) ?? [],
)

const amOwner = computed(() => room.value?.ownerId === myUserId.value)
const onlineMembersCount = computed(() =>
  (room.value?.members ?? []).filter(m => m.isOnline).length,
)

async function removeMember(userId: number) {
  if (!room.value) return
  removingUserId.value = userId
  try {
    await chatStore.removeMember(room.value.roomId, userId)
  } finally {
    removingUserId.value = null
  }
}

async function leaveGroup() {
  if (!room.value) return
  await chatStore.leaveGroup(room.value.roomId)
  confirmLeave.value = false
}
</script>

<template>
  <aside v-if="chatStore.activeRoomId"
    class="w-64 bg-white border-l border-gray-100 flex flex-col shrink-0 overflow-y-auto">

    <!-- Header -->
    <div class="p-5 border-b border-gray-100 flex flex-col items-center text-center">
      <div class="w-16 h-16 bg-indigo-50 border border-indigo-100 rounded-full flex items-center justify-center text-indigo-600 font-bold text-xl mb-3 shadow-sm">
        {{ (room?.roomName ?? otherMembers[0]?.username ?? 'C').charAt(0).toUpperCase() }}
      </div>
      <h3 class="text-sm font-bold text-gray-900">
        {{ isGroup ? (room?.roomName ?? 'Nhóm chat') : (otherMembers[0]?.username ?? 'Chat') }}
      </h3>
      <p class="text-xs text-gray-400 mt-0.5">
        <template v-if="isGroup">
          <span class="text-emerald-600 font-medium">{{ onlineMembersCount }} online</span>
          · {{ room?.members?.length ?? 0 }} thành viên
        </template>
        <template v-else>
          <span :class="otherMembers[0]?.isOnline ? 'text-emerald-600' : 'text-gray-400'">
            {{ otherMembers[0]?.isOnline ? 'Đang hoạt động' : 'Không hoạt động' }}
          </span>
        </template>
      </p>
    </div>

    <!-- Actions -->
    <div class="flex items-center justify-around px-4 py-3 border-b border-gray-100">
      <button class="flex flex-col items-center gap-1 text-gray-500 hover:text-indigo-600 transition-colors group">
        <div class="w-9 h-9 bg-gray-100 rounded-full flex items-center justify-center group-hover:bg-indigo-50 transition-colors">
          <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
          </svg>
        </div>
        <span class="text-[10px]">Tìm kiếm</span>
      </button>

      <!-- Add member (group admin only) -->
      <button
      v-if="isGroup && amOwner"
        @click="showAddMember = true"
        class="flex flex-col items-center gap-1 text-gray-500 hover:text-indigo-600 transition-colors group"
        title="Thêm thành viên"
      >
        <div class="w-9 h-9 bg-gray-100 rounded-full flex items-center justify-center group-hover:bg-indigo-50 transition-colors">
          <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M18 9v3m0 0v3m0-3h3m-3 0h-3m-2-5a4 4 0 11-8 0 4 4 0 018 0zM3 20a6 6 0 0112 0v1H3v-1z" />
          </svg>
        </div>
        <span class="text-[10px]">Thêm</span>
      </button>

      <!-- Leave group -->
      <button
        v-if="isGroup"
        @click="confirmLeave = true"
        class="flex flex-col items-center gap-1 text-gray-500 hover:text-red-500 transition-colors group"
        title="Rời nhóm"
      >
        <div class="w-9 h-9 bg-gray-100 rounded-full flex items-center justify-center group-hover:bg-red-50 transition-colors">
          <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1" />
          </svg>
        </div>
        <span class="text-[10px]">Rời nhóm</span>
      </button>

      <button v-if="!isGroup" class="flex flex-col items-center gap-1 text-gray-500 hover:text-red-500 transition-colors group">
        <div class="w-9 h-9 bg-gray-100 rounded-full flex items-center justify-center group-hover:bg-red-50 transition-colors">
          <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
              d="M18.364 18.364A9 9 0 005.636 5.636m12.728 12.728A9 9 0 015.636 5.636m12.728 12.728L5.636 5.636" />
          </svg>
        </div>
        <span class="text-[10px]">Chặn</span>
      </button>
    </div>

    <!-- Members list (group) -->
    <div v-if="isGroup" class="p-4 flex-1">
      <h4 class="text-xs font-semibold text-gray-500 uppercase tracking-wider mb-3 flex items-center justify-between">
        Thành viên
        <span class="text-[10px] normal-case text-gray-400 font-normal">{{ room?.members?.length ?? 0 }} người</span>
      </h4>
      <div class="flex flex-col gap-2">
        <div
          v-for="member in room?.members ?? []"
          :key="member.memberId"
          class="flex items-center gap-2.5 group rounded-xl p-1.5 hover:bg-gray-50 transition-colors"
        >
          <div class="relative shrink-0">
            <div class="w-8 h-8 rounded-full bg-indigo-100 flex items-center justify-center text-indigo-700 text-xs font-bold">
              {{ member.username.charAt(0).toUpperCase() }}
            </div>
            <span
              :class="member.isOnline ? 'bg-emerald-400' : 'bg-gray-300'"
              class="absolute bottom-0 right-0 w-2 h-2 border border-white rounded-full"
            />
          </div>
          <div class="flex-1 min-w-0">
            <p class="text-xs font-semibold text-gray-800 truncate">
              {{ member.username }}
              <span v-if="member.userId === myUserId" class="text-gray-400 font-normal">(bạn)</span>
            </p>
            <p class="text-[10px] flex items-center gap-1">
              <span
                v-if="member.memberRole === 'GROUP_ADMIN'"
                class="text-amber-600 font-semibold flex items-center gap-0.5"
              >
                <svg class="w-2.5 h-2.5" fill="currentColor" viewBox="0 0 20 20">
                  <path d="M9.049 2.927c.3-.921 1.603-.921 1.902 0l1.07 3.292a1 1 0 00.95.69h3.462c.969 0 1.371 1.24.588 1.81l-2.8 2.034a1 1 0 00-.364 1.118l1.07 3.292c.3.921-.755 1.688-1.54 1.118l-2.8-2.034a1 1 0 00-1.175 0l-2.8 2.034c-.784.57-1.838-.197-1.539-1.118l1.07-3.292a1 1 0 00-.364-1.118L2.98 8.72c-.783-.57-.38-1.81.588-1.81h3.461a1 1 0 00.951-.69l1.07-3.292z" />
                </svg>
                {{ member.userId === room?.ownerId ? 'Chủ nhóm' : 'Quản trị viên' }}
              </span>
              <span v-else class="text-gray-400">Thành viên</span>
            </p>
          </div>

          <!-- Remove button (only admin can remove non-admin members, can't remove self) -->
          <button
            v-if="amOwner && member.userId !== myUserId"
            @click="removeMember(member.userId)"
            :disabled="removingUserId === member.userId"
            class="opacity-0 group-hover:opacity-100 shrink-0 p-1 text-gray-400 hover:text-red-500 hover:bg-red-50 rounded-lg transition-all"
            title="Xóa khỏi nhóm"
          >
            <svg v-if="removingUserId !== member.userId" class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
            </svg>
            <svg v-else class="w-3.5 h-3.5 animate-spin" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
              <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8v8H4z"></path>
            </svg>
          </button>
        </div>
      </div>
    </div>

    <!-- Shared media placeholder -->
    <div class="p-4 border-t border-gray-100">
      <h4 class="text-xs font-semibold text-gray-500 uppercase tracking-wider mb-3">File đã chia sẻ</h4>
      <p class="text-xs text-gray-400 text-center py-4">Chưa có file nào được chia sẻ.</p>
    </div>
  </aside>

  <!-- Add Member Modal -->
  <AddMemberModal
    v-if="showAddMember && room"
    :group-id="room.roomId"
    @close="showAddMember = false"
  />

  <!-- Confirm Leave Dialog -->
  <div
    v-if="confirmLeave"
    class="fixed inset-0 z-50 flex items-center justify-center bg-black/60 backdrop-blur-sm"
    @click.self="confirmLeave = false"
  >
    <div class="bg-white rounded-2xl shadow-2xl max-w-sm w-full mx-4 p-6">
      <div class="flex items-center gap-3 mb-4">
        <div class="w-10 h-10 bg-red-50 rounded-full flex items-center justify-center text-red-500">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1" />
          </svg>
        </div>
        <div>
          <h3 class="text-sm font-bold text-gray-900">Rời khỏi nhóm?</h3>
          <p class="text-xs text-gray-500 mt-0.5">
            <template v-if="amOwner">Bạn là chủ nhóm. Quyền chủ sẽ được chuyển cho thành viên cũ nhất.</template>
            <template v-else>Bạn sẽ không thể xem tin nhắn nhóm này nữa.</template>
          </p>
        </div>
      </div>
      <div class="flex gap-3">
        <button
          @click="confirmLeave = false"
          class="flex-1 py-2 text-sm font-medium text-gray-600 bg-gray-100 hover:bg-gray-200 rounded-xl transition-colors"
        >
          Hủy
        </button>
        <button
          @click="leaveGroup"
          class="flex-1 py-2 text-sm font-semibold text-white bg-red-500 hover:bg-red-600 rounded-xl transition-colors"
        >
          Rời nhóm
        </button>
      </div>
    </div>
  </div>
</template>
