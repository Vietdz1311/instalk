<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useAdminStore, type SystemNotification } from '@/stores/adminStore'
import NotificationFormModal from '@/components/admin/NotificationFormModal.vue'

const adminStore = useAdminStore()

// Internal state for search and pagination
const keyword = ref('')
const filterType = ref('')
const filterStatus = ref('')
const currentPage = ref(0)
const pageSize = ref(10)

// State for managing modal
const isModalOpen = ref(false)
const selectedNotification = ref<SystemNotification | null>(null)

// Load notifications when component is mounted
onMounted(() => {
  loadNotifications()
})

// Handle filter change
async function loadNotifications() {
  await adminStore.fetchNotifications({
    keyword: keyword.value || undefined,
    type: filterType.value || undefined,
    status: filterStatus.value || undefined,
    page: currentPage.value,
    size: pageSize.value
  })
}

// Handle filter change
function handleFilterChange() {
  currentPage.value = 0 // Reset to first page
  loadNotifications()
}

// Pagination
function changePage(page: number) {
  if (page < 0 || page >= adminStore.notifTotalPages) return
  currentPage.value = page
  loadNotifications()
}

// Open create modal
function openCreateModal() {
  selectedNotification.value = null
  isModalOpen.value = true
}

// Open edit modal
function openEditModal(notif: SystemNotification) {
  selectedNotification.value = notif
  isModalOpen.value = true
}

// Handle form submit (both create and edit)
async function handleFormSubmit(formData: Omit<SystemNotification, 'id' | 'createdAt' | 'createdBy'>) {
  try {
    if (selectedNotification.value) {
      // Edit notification
      await adminStore.updateNotification(selectedNotification.value.id, formData)
    } else {
      // Create new notification
      await adminStore.createNotification(formData)
    }
    isModalOpen.value = false
    loadNotifications() // Reload list after successful operation
  } catch (error) {
    console.error('Lỗi khi lưu thông báo:', error)
  }
}

async function handleArchive(id: number) {
  if (confirm('Bạn có chắc chắn muốn lưu trữ (ẩn) thông báo này không?')) {
    try {
      await adminStore.archiveNotification(id)
      loadNotifications()
    } catch (error) {
      console.error('Lỗi khi lưu trữ thông báo:', error)
    }
  }
}

// Helper functions to format labels & badge colors
function getTypeClass(type: string) {
  switch (type) {
    case 'SYSTEM': return 'bg-blue-500/10 text-blue-400 border-blue-500/20'
    case 'PERSONAL': return 'bg-purple-500/10 text-purple-400 border-purple-500/20'
    default: return 'bg-slate-500/10 text-slate-400 border-white/5'
  }
}

function getTargetClass(target: string) {
  switch (target) {
    case 'ALL': return 'bg-green-500/10 text-green-400 border-green-500/20'
    case 'USER': return 'bg-indigo-500/10 text-indigo-400 border-indigo-500/20'
    case 'ADMIN': return 'bg-red-500/10 text-red-400 border-red-500/20'
    case 'AI': return 'bg-amber-500/10 text-amber-400 border-amber-500/20'
    default: return 'bg-slate-500/10 text-slate-400 border-white/5'
  }
}

function getStatusClass(status: string) {
  switch (status) {
    case 'ACTIVE': return 'bg-emerald-500/10 text-emerald-400 border-emerald-500/20'
    case 'DRAFT': return 'bg-yellow-500/10 text-yellow-400 border-yellow-500/20'
    case 'ARCHIVED': return 'bg-slate-500/15 text-slate-400 border-white/5'
    default: return 'bg-slate-500/10 text-slate-400 border-white/5'
  }
}

function formatTime(timeStr: string) {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  return date.toLocaleString('vi-VN', {
    hour: '2-digit',
    minute: '2-digit',
    day: '2-digit',
    month: '2-digit',
    year: 'numeric'
  })
}
</script>

<template>
  <div class="flex-1 flex flex-col h-full bg-gradient-to-br from-gray-950 via-indigo-950 to-gray-900">
    <!-- Header (Blur Glassmorphism) -->
    <header class="h-16 border-b border-white/10 bg-slate-950/40 backdrop-blur-md flex items-center justify-between px-8 shrink-0">
      <div class="flex items-center gap-3">
        <h1 class="text-xl font-bold text-white">Thông báo hệ thống</h1>
        <span class="px-2.5 py-0.5 rounded-full text-xs font-semibold bg-indigo-500/10 text-indigo-400 border border-indigo-500/20">
          {{ adminStore.notifTotalElements }} thông báo
        </span>
      </div>
      <button
        @click="openCreateModal"
        class="flex items-center gap-2 px-4 py-2 bg-indigo-500 hover:bg-indigo-400 text-white font-semibold rounded-xl text-sm shadow-lg shadow-indigo-500/25 transition-all hover:-translate-y-0.5 active:translate-y-0"
      >
        <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4" />
        </svg>
        Tạo thông báo mới
      </button>
    </header>

    <!-- Content & Filters -->
    <div class="flex-1 overflow-y-auto p-8 space-y-6">
      
      <!-- Filters Panel (Glassmorphism) -->
      <div class="bg-white/5 p-5 rounded-2xl border border-white/10 shadow-xl backdrop-blur-sm flex flex-col sm:flex-row gap-4 items-center justify-between">
        <div class="w-full sm:w-96 relative">
          <span class="absolute inset-y-0 left-0 flex items-center pl-3 pointer-events-none text-slate-400">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
            </svg>
          </span>
          <input
            v-model="keyword"
            @keyup.enter="handleFilterChange"
            type="text"
            placeholder="Tìm kiếm theo tiêu đề hoặc nội dung..."
            class="w-full pl-9 pr-4 py-2 bg-white/5 border border-white/10 rounded-xl text-sm text-slate-200 placeholder-slate-500 focus:outline-none focus:border-indigo-500/50 focus:bg-white/10 transition-all"
          />
        </div>

        <div class="flex w-full sm:w-auto gap-3 items-center">
          <select
            v-model="filterType"
            @change="handleFilterChange"
            class="w-full sm:w-40 px-3 py-2 bg-white/5 border border-white/10 rounded-xl text-sm text-slate-300 focus:outline-none focus:border-indigo-500/50 focus:bg-white/10 transition-all cursor-pointer"
          >
            <option value="" class="bg-slate-950 text-slate-300">Tất cả loại</option>
            <option value="SYSTEM" class="bg-slate-950 text-slate-300">Hệ thống</option>
            <option value="PERSONAL" class="bg-slate-950 text-slate-300">Cá nhân</option>
          </select>

          <select
            v-model="filterStatus"
            @change="handleFilterChange"
            class="w-full sm:w-40 px-3 py-2 bg-white/5 border border-white/10 rounded-xl text-sm text-slate-300 focus:outline-none focus:border-indigo-500/50 focus:bg-white/10 transition-all cursor-pointer"
          >
            <option value="" class="bg-slate-950 text-slate-300">Tất cả trạng thái</option>
            <option value="ACTIVE" class="bg-slate-950 text-slate-300">Kích hoạt</option>
            <option value="DRAFT" class="bg-slate-950 text-slate-300">Nháp</option>
            <option value="ARCHIVED" class="bg-slate-950 text-slate-300">Archived</option>
          </select>
        </div>
      </div>

      <!-- Main data table (Glassmorphism Container) -->
      <div class="bg-white/5 border border-white/10 rounded-2xl shadow-2xl backdrop-blur-sm overflow-hidden">
        
        <!-- Loading State -->
        <div v-if="adminStore.loading && adminStore.notifications.length === 0" class="flex flex-col items-center justify-center py-24">
          <svg class="animate-spin h-8 w-8 text-indigo-500 mb-4" fill="none" viewBox="0 0 24 24">
            <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4" />
            <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z" />
          </svg>
          <span class="text-sm font-medium text-slate-400">Đang đồng bộ dữ liệu...</span>
        </div>

        <!-- Empty State -->
        <div v-else-if="adminStore.notifications.length === 0" class="flex flex-col items-center justify-center py-20 text-center px-4">
          <div class="w-12 h-12 bg-white/5 border border-white/10 rounded-full flex items-center justify-center text-slate-400 mb-4">
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M20 13V6a2 2 0 00-2-2H6a2 2 0 00-2 2v7m16 0a2 2 0 01-2 2H6a2 2 0 01-2-2m16 0V9a2 2 0 00-2-2H6a2 2 0 00-2 2v2m4.586 1H12M9 16h6" />
            </svg>
          </div>
          <h3 class="text-sm font-bold text-slate-200 mb-1">Không tìm thấy thông báo</h3>
          <p class="text-xs text-slate-400 max-w-sm">Không có thông báo nào khớp với các tiêu chí tìm kiếm hoặc dữ liệu trống.</p>
        </div>

        <!-- Table View -->
        <div v-else class="overflow-x-auto">
          <table class="w-full text-left border-collapse">
            <thead>
              <tr class="bg-white/5 border-b border-white/10 text-xs font-semibold text-slate-400 uppercase tracking-wider">
                <th class="px-6 py-4">Thông tin thông báo</th>
                <th class="px-6 py-4 w-32 text-center">Phân loại</th>
                <th class="px-6 py-4 w-32 text-center">Đối tượng nhận</th>
                <th class="px-6 py-4 w-32 text-center">Trạng thái</th>
                <th class="px-6 py-4 w-44">Ngày tạo</th>
                <th class="px-6 py-4 w-32 text-right">Thao tác</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-white/5 text-sm text-slate-300">
              <tr 
                v-for="notif in adminStore.notifications" 
                :key="notif.id"
                class="hover:bg-white/5 transition-colors"
              >
                <!-- Title & Content preview -->
                <td class="px-6 py-4 max-w-xs md:max-w-md">
                  <div class="font-semibold text-slate-100 truncate mb-1">{{ notif.title }}</div>
                  <div class="text-xs text-slate-400 line-clamp-2 leading-relaxed">{{ notif.content }}</div>
                </td>
                
                <!-- Notification type -->
                <td class="px-6 py-4 text-center">
                  <span 
                    class="inline-block px-2.5 py-1 text-xs font-semibold rounded-full border"
                    :class="getTypeClass(notif.type)"
                  >
                    {{ notif.type }}
                  </span>
                </td>

                <!-- Target group -->
                <td class="px-6 py-4 text-center">
                  <span 
                    class="inline-block px-2.5 py-1 text-xs font-semibold rounded-full border"
                    :class="getTargetClass(notif.targetGroup)"
                  >
                    {{ notif.targetGroup }}
                  </span>
                </td>

                <!-- Status -->
                <td class="px-6 py-4 text-center">
                  <span 
                    class="inline-block px-2.5 py-1 text-xs font-semibold rounded-full border"
                    :class="getStatusClass(notif.status)"
                  >
                    {{ notif.status }}
                  </span>
                </td>

                <!-- Created time & creator -->
                <td class="px-6 py-4 text-xs">
                  <div class="font-medium text-slate-300">{{ formatTime(notif.createdAt) }}</div>
                  <div class="text-slate-500 mt-0.5">Bởi: {{ notif.createdBy || 'Hệ thống' }}</div>
                </td>

                <!-- Actions -->
                <td class="px-6 py-4 text-right">
                  <div class="flex items-center justify-end gap-1.5">
                    <!-- Edit Button -->
                    <button
                      @click="openEditModal(notif)"
                      v-if="notif.status !== 'ARCHIVED'"
                      class="p-1.5 rounded-lg hover:bg-white/10 text-slate-400 hover:text-indigo-400 transition-colors"
                      title="Chỉnh sửa thông báo"
                    >
                      <svg class="w-4.5 h-4.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15.232 5.232l3.536 3.536m-2.036-5.036a2.5 2.5 0 113.536 3.536L6.5 21.036H3v-3.572L16.732 3.732z" />
                      </svg>
                    </button>

                    <!-- Archive Button -->
                    <button
                      @click="handleArchive(notif.id)"
                      v-if="notif.status !== 'ARCHIVED'"
                      class="p-1.5 rounded-lg hover:bg-red-500/10 text-slate-400 hover:text-red-400 transition-colors"
                      title="Lưu trữ thông báo"
                    >
                      <svg class="w-4.5 h-4.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                      </svg>
                    </button>
                    
                    <span v-else class="text-xs text-slate-500 italic pr-2">Không khả dụng</span>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- Footer Pagination (Glassmorphism Footer) -->
        <div 
          v-if="adminStore.notifTotalPages > 1" 
          class="h-16 px-6 border-t border-white/10 bg-white/5 flex items-center justify-between"
        >
          <div class="text-xs font-semibold text-slate-400 uppercase tracking-wider">
            Trang {{ currentPage + 1 }} / {{ adminStore.notifTotalPages }}
          </div>
          <div class="flex items-center gap-1">
            <button
              @click="changePage(currentPage - 1)"
              :disabled="currentPage === 0"
              class="p-1.5 rounded-lg border border-white/10 hover:bg-white/10 text-slate-400 disabled:opacity-30 disabled:cursor-not-allowed disabled:hover:bg-transparent transition-colors"
            >
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7" />
              </svg>
            </button>
            <button
              @click="changePage(currentPage + 1)"
              :disabled="currentPage === adminStore.notifTotalPages - 1"
              class="p-1.5 rounded-lg border border-white/10 hover:bg-white/10 text-slate-400 disabled:opacity-30 disabled:cursor-not-allowed disabled:hover:bg-transparent transition-colors"
            >
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7" />
              </svg>
            </button>
          </div>
        </div>

      </div>
    </div>

    <!-- Modal Form Create & Edit -->
    <NotificationFormModal
      :is-open="isModalOpen"
      :notification="selectedNotification"
      :loading="adminStore.loading"
      @close="isModalOpen = false"
      @submit="handleFormSubmit"
    />
  </div>
</template>