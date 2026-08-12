<script setup lang="ts">
import { ref, onMounted, watch, computed } from 'vue'
import { useAdminStore } from '@/stores/adminStore'
import type { User, AdminCreateUserRequest, UpdateUserRequest } from '@/types'
import UserFormModal from '@/components/admin/UserFormModal.vue'
import ConfirmDialog from '@/components/admin/ConfirmDialog.vue'
import BaseAlert from '@/components/ui/BaseAlert.vue'

const adminStore = useAdminStore()

// ── Search / Filter state ────────────────────────────────
const search   = ref('')
const filterStatus = ref<'' | 'ACTIVE' | 'LOCKED' | 'INACTIVE'>('')
const filterRole   = ref<'' | 'USER' | 'ADMIN' | 'AI'>('')

function doSearch() {
  adminStore.fetchUsers({
    keyword: search.value,
    status:  filterStatus.value,
    role:    filterRole.value,
    page:    0,
  })
}

// Debounce keyword search
let debounceTimer: ReturnType<typeof setTimeout>
watch(search, () => {
  clearTimeout(debounceTimer)
  debounceTimer = setTimeout(doSearch, 400)
})
watch([filterStatus, filterRole], doSearch)

onMounted(doSearch)

// ── Pagination ───────────────────────────────────────────
function goToPage(page: number) {
  adminStore.fetchUsers({
    keyword: search.value,
    status:  filterStatus.value,
    role:    filterRole.value,
    page,
  })
}

// ── UserFormModal ────────────────────────────────────────
const modalOpen    = ref(false)
const modalMode    = ref<'create' | 'edit'>('create')
const editingUser  = ref<User | null>(null)
const modalError   = ref<string | null>(null)

function openCreate() {
  modalMode.value   = 'create'
  editingUser.value = null
  modalError.value  = null
  modalOpen.value   = true
}

function openEdit(user: User) {
  modalMode.value   = 'edit'
  editingUser.value = user
  modalError.value  = null
  modalOpen.value   = true
}

function closeModal() {
  modalOpen.value = false
  adminStore.clearError()
}

async function handleSubmit(payload: AdminCreateUserRequest | UpdateUserRequest) {
  modalError.value = null
  try {
    if (modalMode.value === 'create') {
      await adminStore.createUser(payload as AdminCreateUserRequest)
    } else {
      await adminStore.updateUser(editingUser.value!.userId, payload as UpdateUserRequest)
    }
    closeModal()
    successMsg.value = modalMode.value === 'create'
      ? 'Tạo tài khoản thành công'
      : 'Cập nhật thông tin thành công'
    setTimeout(() => (successMsg.value = ''), 3000)
  } catch {
    modalError.value = adminStore.error
  }
}

// ── Lock / Unlock confirm ────────────────────────────────
const confirmOpen    = ref(false)
const confirmAction  = ref<'lock' | 'unlock'>('lock')
const confirmTarget  = ref<User | null>(null)
const successMsg     = ref('')

function openLock(user: User) {
  confirmTarget.value = user
  confirmAction.value = 'lock'
  confirmOpen.value   = true
}

function openUnlock(user: User) {
  confirmTarget.value = user
  confirmAction.value = 'unlock'
  confirmOpen.value   = true
}

async function handleConfirm() {
  if (!confirmTarget.value) return
  try {
    if (confirmAction.value === 'lock') {
      await adminStore.lockUser(confirmTarget.value.userId)
      successMsg.value = `Đã khóa tài khoản ${confirmTarget.value.username}`
    } else {
      await adminStore.unlockUser(confirmTarget.value.userId)
      successMsg.value = `Đã mở khóa tài khoản ${confirmTarget.value.username}`
    }
    confirmOpen.value = false
    setTimeout(() => (successMsg.value = ''), 3000)
  } catch {
    confirmOpen.value = false
  }
}

// ── Helpers ──────────────────────────────────────────────
function statusBadge(status: string) {
  const map: Record<string, string> = {
    ACTIVE:   'bg-green-500/10 text-green-400 border border-green-500/20',
    LOCKED:   'bg-red-500/10 text-red-400 border border-red-500/20',
    INACTIVE: 'bg-slate-500/10 text-slate-400 border border-white/5',
  }
  return map[status] ?? 'bg-slate-500/10 text-slate-400 border border-white/5'
}

function statusLabel(status: string) {
  const map: Record<string, string> = { ACTIVE: 'Hoạt động', LOCKED: 'Bị khóa', INACTIVE: 'Vô hiệu' }
  return map[status] ?? status
}

function roleBadge(role: string) {
  const map: Record<string, string> = {
    ADMIN: 'bg-purple-500/10 text-purple-400 border border-purple-500/20',
    USER:  'bg-blue-500/10 text-blue-400 border border-blue-500/20',
    AI:    'bg-violet-500/10 text-violet-400 border border-violet-500/20',
  }
  return map[role] ?? 'bg-slate-500/10 text-slate-400 border border-white/5'
}

function formatDate(d: string) {
  return new Date(d).toLocaleDateString('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric' })
}

// ── Computed props cho ConfirmDialog ─────────────────────
const confirmTitle = computed(() =>
  confirmAction.value === 'lock' ? 'Khóa tài khoản' : 'Mở khóa tài khoản'
)
const confirmMessage = computed(() =>
  confirmAction.value === 'lock'
    ? `Bạn có chắc muốn khóa tài khoản "${confirmTarget.value?.username}"? Người dùng sẽ không thể đăng nhập.`
    : `Bạn có chắc muốn mở khóa tài khoản "${confirmTarget.value?.username}"?`
)
const confirmLabel = computed(() =>
  confirmAction.value === 'lock' ? 'Khóa ngay' : 'Mở khóa'
)
const confirmBtnClass = computed(() =>
  confirmAction.value === 'lock'
    ? 'bg-red-500 text-white hover:bg-red-400 focus:ring-red-500/50 shadow-lg shadow-red-500/25 rounded-xl font-semibold transition-colors'
    : 'bg-green-500 text-white hover:bg-green-400 focus:ring-green-500/50 shadow-lg shadow-green-500/25 rounded-xl font-semibold transition-colors'
)
</script>

<template>
  <!-- Nền tối chuyển màu xanh lam mờ ảo -->
  <div class="flex-1 overflow-y-auto bg-gradient-to-br from-gray-950 via-indigo-950 to-gray-900">
    <div class="max-w-7xl mx-auto px-6 py-6">

      <!-- Page header -->
      <div class="flex items-center justify-between mb-6">
        <div>
          <h1 class="text-xl font-bold text-white">Quản lý người dùng</h1>
          <p class="text-sm text-slate-400 mt-0.5">
            Tổng cộng
            <span class="font-semibold text-indigo-400">{{ adminStore.totalElements }}</span>
            tài khoản
          </p>
        </div>
        <button 
          @click="openCreate" 
          class="bg-indigo-500 hover:bg-indigo-400 text-white font-semibold px-4 py-2.5 rounded-xl flex items-center justify-center gap-2 transition-all shadow-lg shadow-indigo-500/25 hover:-translate-y-0.5 active:translate-y-0"
        >
          <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4" />
          </svg>
          Tạo tài khoản
        </button>
      </div>

      <!-- Success / error toast -->
      <div v-if="successMsg" class="mb-4">
        <BaseAlert :message="successMsg" type="success" />
      </div>
      <div v-if="adminStore.error && !modalOpen" class="mb-4">
        <BaseAlert :message="adminStore.error" type="error" />
      </div>

      <!-- Search & Filter bar (Glassmorphism) -->
      <div class="bg-white/5 border border-white/10 rounded-2xl p-4 mb-4 flex flex-col sm:flex-row gap-3 backdrop-blur-sm shadow-xl">
        <!-- Search -->
        <div class="relative flex-1">
          <svg class="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400"
            fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
              d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
          </svg>
          <input
            v-model="search"
            type="search"
            placeholder="Tìm theo username hoặc email..."
            class="w-full pl-9 pr-4 py-2 bg-white/5 border border-white/10 rounded-xl text-sm text-slate-200 placeholder-slate-500 focus:outline-none focus:border-indigo-500/50 focus:bg-white/10 transition-all"
          />
        </div>
        <!-- Status filter -->
        <select 
          v-model="filterStatus" 
          class="w-full sm:w-44 px-3 py-2 bg-white/5 border border-white/10 rounded-xl text-sm text-slate-300 focus:outline-none focus:border-indigo-500/50 focus:bg-white/10 transition-all cursor-pointer"
        >
          <option value="" class="bg-slate-950 text-slate-300">Tất cả trạng thái</option>
          <option value="ACTIVE" class="bg-slate-950 text-slate-300">Hoạt động</option>
          <option value="LOCKED" class="bg-slate-950 text-slate-300">Bị khóa</option>
          <option value="INACTIVE" class="bg-slate-950 text-slate-300">Vô hiệu</option>
        </select>
        <!-- Role filter -->
        <select 
          v-model="filterRole" 
          class="w-full sm:w-36 px-3 py-2 bg-white/5 border border-white/10 rounded-xl text-sm text-slate-300 focus:outline-none focus:border-indigo-500/50 focus:bg-white/10 transition-all cursor-pointer"
        >
          <option value="" class="bg-slate-950 text-slate-300">Tất cả vai trò</option>
          <option value="USER" class="bg-slate-950 text-slate-300">User</option>
          <option value="ADMIN" class="bg-slate-950 text-slate-300">Admin</option>
          <option value="AI" class="bg-slate-950 text-slate-300">AI</option>
        </select>
      </div>

      <!-- Table Container (Glassmorphism) -->
      <div class="bg-white/5 border border-white/10 rounded-2xl overflow-hidden backdrop-blur-sm shadow-2xl">
        <div class="overflow-x-auto">
          <table class="w-full text-sm">
            <thead class="bg-white/5 border-b border-white/10">
              <tr>
                <th class="text-left px-5 py-3.5 text-xs font-semibold text-slate-400 uppercase tracking-wider w-10">#</th>
                <th class="text-left px-5 py-3.5 text-xs font-semibold text-slate-400 uppercase tracking-wider">Người dùng</th>
                <th class="text-left px-5 py-3.5 text-xs font-semibold text-slate-400 uppercase tracking-wider">Email</th>
                <th class="text-left px-5 py-3.5 text-xs font-semibold text-slate-400 uppercase tracking-wider">Vai trò</th>
                <th class="text-left px-5 py-3.5 text-xs font-semibold text-slate-400 uppercase tracking-wider">Trạng thái</th>
                <th class="text-left px-5 py-3.5 text-xs font-semibold text-slate-400 uppercase tracking-wider">Ngày tạo</th>
                <th class="text-right px-5 py-3.5 text-xs font-semibold text-slate-400 uppercase tracking-wider">Hành động</th>
              </tr>
            </thead>

            <tbody class="divide-y divide-white/5">
              <!-- Loading skeleton -->
              <template v-if="adminStore.loading">
                <tr v-for="i in 5" :key="i" class="animate-pulse">
                  <td class="px-5 py-4"><div class="h-3 bg-white/10 rounded w-4" /></td>
                  <td class="px-5 py-4">
                    <div class="flex items-center gap-3">
                      <div class="w-8 h-8 bg-white/10 rounded-full" />
                      <div class="h-3 bg-white/10 rounded w-28" />
                    </div>
                  </td>
                  <td class="px-5 py-4"><div class="h-3 bg-white/10 rounded w-40" /></td>
                  <td class="px-5 py-4"><div class="h-5 bg-white/10 rounded-full w-14" /></td>
                  <td class="px-5 py-4"><div class="h-5 bg-white/10 rounded-full w-20" /></td>
                  <td class="px-5 py-4"><div class="h-3 bg-white/10 rounded w-20" /></td>
                  <td class="px-5 py-4"><div class="h-7 bg-white/10 rounded w-20 ml-auto" /></td>
                </tr>
              </template>

              <!-- Empty state -->
              <tr v-else-if="!adminStore.users.length">
                <td colspan="7" class="px-5 py-16 text-center">
                  <div class="flex flex-col items-center gap-3">
                    <div class="w-14 h-14 bg-white/5 border border-white/10 rounded-full flex items-center justify-center">
                      <svg class="w-7 h-7 text-slate-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                          d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0z" />
                      </svg>
                    </div>
                    <p class="text-sm text-slate-400">Không tìm thấy tài khoản nào</p>
                  </div>
                </td>
              </tr>

              <!-- Data rows -->
              <tr
                v-else
                v-for="(user, idx) in adminStore.users"
                :key="user.userId"
                class="hover:bg-white/5 transition-colors"
              >
                <!-- STT -->
                <td class="px-5 py-4 text-slate-500 text-xs">
                  {{ adminStore.currentPage * adminStore.pageSize + idx + 1 }}
                </td>

                <!-- User -->
                <td class="px-5 py-4">
                  <div class="flex items-center gap-3">
                    <div class="w-8 h-8 rounded-full flex items-center justify-center text-xs font-bold shrink-0"
                      :class="roleBadge(user.role)">
                      {{ user.username.charAt(0).toUpperCase() }}
                    </div>
                    <span class="font-semibold text-slate-200">{{ user.username }}</span>
                  </div>
                </td>

                <!-- Email -->
                <td class="px-5 py-4 text-slate-400">{{ user.email }}</td>

                <!-- Role -->
                <td class="px-5 py-4">
                  <span class="px-2.5 py-1 text-xs font-semibold rounded-full border" :class="roleBadge(user.role)">
                    {{ user.role }}
                  </span>
                </td>

                <!-- Status -->
                <td class="px-5 py-4">
                  <span class="px-2.5 py-1 text-xs font-semibold rounded-full border" :class="statusBadge(user.status)">
                    {{ statusLabel(user.status) }}
                  </span>
                </td>

                <!-- Date -->
                <td class="px-5 py-4 text-slate-400 text-xs">{{ formatDate(user.createdAt) }}</td>

                <!-- Actions -->
                <td class="px-5 py-4">
                  <div class="flex items-center justify-end gap-1">
                    <!-- Edit -->
                    <button
                      @click="openEdit(user)"
                      class="inline-flex items-center gap-1.5 px-2.5 py-1.5 text-xs font-medium rounded-lg text-indigo-400 hover:bg-indigo-500/10 transition-colors disabled:opacity-40 disabled:cursor-not-allowed"
                      title="Chỉnh sửa"
                      :disabled="user.role === 'AI'"
                    >
                      <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                          d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" />
                      </svg>
                      Sửa
                    </button>

                    <!-- Lock / Unlock -->
                    <button
                      v-if="user.status !== 'LOCKED'"
                      @click="openLock(user)"
                      class="inline-flex items-center gap-1.5 px-2.5 py-1.5 text-xs font-medium rounded-lg text-red-400 hover:bg-red-500/10 transition-colors disabled:opacity-40 disabled:cursor-not-allowed"
                      :disabled="user.role === 'ADMIN' || user.role === 'AI'"
                      title="Khóa tài khoản"
                    >
                      <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                          d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z" />
                      </svg>
                      Khóa
                    </button>
                    <button
                      v-else
                      @click="openUnlock(user)"
                      class="inline-flex items-center gap-1.5 px-2.5 py-1.5 text-xs font-medium rounded-lg text-green-400 hover:bg-green-500/10 transition-colors"
                      title="Mở khóa tài khoản"
                    >
                      <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                          d="M8 11V7a4 4 0 118 0m-4 8v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2z" />
                      </svg>
                      Mở khóa
                    </button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- Pagination Bar (Glassmorphism Footer) -->
        <div v-if="adminStore.totalPages > 1"
          class="flex items-center justify-between px-5 py-4 border-t border-white/10 bg-white/5">
          <p class="text-xs text-slate-400">
            Trang {{ adminStore.currentPage + 1 }} / {{ adminStore.totalPages }}
            &nbsp;·&nbsp;
            {{ adminStore.totalElements }} kết quả
          </p>
          <div class="flex items-center gap-1">
            <button
              @click="goToPage(adminStore.currentPage - 1)"
              :disabled="adminStore.currentPage === 0"
              class="p-1.5 text-slate-400 hover:text-white hover:bg-white/10 rounded-lg transition-colors disabled:opacity-30 disabled:cursor-not-allowed"
            >
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7" />
              </svg>
            </button>

            <button
              v-for="p in adminStore.totalPages"
              :key="p"
              @click="goToPage(p - 1)"
              class="px-3 py-1 text-xs rounded-lg transition-all font-semibold"
              :class="adminStore.currentPage === p - 1
                ? 'bg-indigo-500 text-white shadow-md shadow-indigo-500/20'
                : 'text-slate-400 hover:bg-white/10 hover:text-white'"
            >
              {{ p }}
            </button>

            <button
              @click="goToPage(adminStore.currentPage + 1)"
              :disabled="adminStore.currentPage >= adminStore.totalPages - 1"
              class="p-1.5 text-slate-400 hover:text-white hover:bg-white/10 rounded-lg transition-colors disabled:opacity-30 disabled:cursor-not-allowed"
            >
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7" />
              </svg>
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>

  <!-- Create / Edit Modal -->
  <UserFormModal
    :open="modalOpen"
    :mode="modalMode"
    :user="editingUser"
    :loading="adminStore.loading"
    :server-error="modalError"
    @submit="handleSubmit"
    @close="closeModal"
  />

  <!-- Lock / Unlock confirm dialog -->
  <ConfirmDialog
    :open="confirmOpen"
    :title="confirmTitle"
    :message="confirmMessage"
    :confirm-label="confirmLabel"
    :confirm-class="confirmBtnClass"
    :loading="adminStore.loading"
    @confirm="handleConfirm"
    @cancel="confirmOpen = false"
  />
</template>