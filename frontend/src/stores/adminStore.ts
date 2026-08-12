import { defineStore } from 'pinia'
import { ref } from 'vue'
import { adminService } from '@/services/adminService'
import type {
  User,
  AdminCreateUserRequest,
  UpdateUserRequest,
  UserSearchParams,
  PageResponse
} from '@/types'

// System notification data interface
export interface SystemNotification {
  id: number
  title: string
  content: string
  type: 'SYSTEM' | 'PERSONAL'
  targetGroup: 'ALL' | 'USER' | 'ADMIN' | 'AI'
  status: 'ACTIVE' | 'DRAFT' | 'ARCHIVED'
  createdAt: string
  createdBy: string
}

// Params for filter notifications
export interface NotificationSearchParams {
  keyword?: string
  type?: string
  status?: string
  page?: number
  size?: number
}

export const useAdminStore = defineStore('admin', () => {
  // ── State all ────────────────────────────────────────────
  const loading = ref(false)
  const error = ref<string | null>(null)

  // ── State for Users ──────────────────────────────
  const users = ref<User[]>([])
  const totalElements = ref(0)
  const totalPages = ref(0)
  const currentPage = ref(0)
  const pageSize = ref(10)

  // ── State for Notifications ────────────────────────────────
  const notifications = ref<SystemNotification[]>([])
  const notifTotalElements = ref(0)
  const notifTotalPages = ref(0)
  const notifCurrentPage = ref(0)
  const notifPageSize = ref(10)

  // ── Actions for Users ────────────────────────────
  async function fetchUsers(params: UserSearchParams = {}) {
    loading.value = true
    error.value = null
    try {
      const res: PageResponse<User> = await adminService.getUsers({
        ...params,
        page: params.page ?? currentPage.value,
        size: params.size ?? pageSize.value,
      })
      users.value = res.content
      totalElements.value = res.totalElements
      totalPages.value = res.totalPages
      currentPage.value = res.page
    } catch (err: any) {
      error.value = err.response?.data?.message ?? err.message ?? 'Lỗi tải danh sách user'
    } finally {
      loading.value = false
    }
  }

  async function createUser(payload: AdminCreateUserRequest): Promise<User> {
    loading.value = true
    error.value = null
    try {
      const user = await adminService.createUser(payload)
      await fetchUsers({ page: currentPage.value })
      return user
    } catch (err: any) {
      error.value = err.response?.data?.message ?? err.message ?? 'Tạo user thất bại'
      throw err
    } finally {
      loading.value = false
    }
  }

  async function updateUser(id: number, payload: UpdateUserRequest): Promise<User> {
    loading.value = true
    error.value = null
    try {
      const updated = await adminService.updateUser(id, payload)
      const idx = users.value.findIndex(u => u.userId === id)
      if (idx !== -1) users.value[idx] = updated
      return updated
    } catch (err: any) {
      error.value = err.response?.data?.message ?? err.message ?? 'Cập nhật thất bại'
      throw err
    } finally {
      loading.value = false
    }
  }

  async function lockUser(id: number): Promise<void> {
    loading.value = true
    error.value = null
    try {
      const updated = await adminService.lockUser(id)
      const idx = users.value.findIndex(u => u.userId === id)
      if (idx !== -1) users.value[idx] = updated
    } catch (err: any) {
      error.value = err.response?.data?.message ?? err.message ?? 'Khóa user thất bại'
      throw err
    } finally {
      loading.value = false
    }
  }

  async function unlockUser(id: number): Promise<void> {
    loading.value = true
    error.value = null
    try {
      const updated = await adminService.unlockUser(id)
      const idx = users.value.findIndex(u => u.userId === id)
      if (idx !== -1) users.value[idx] = updated
    } catch (err: any) {
      error.value = err.response?.data?.message ?? err.message ?? 'Mở khóa user thất bại'
      throw err
    } finally {
      loading.value = false
    }
  }

  // ── Actions for Notifications ──────────────────────────────
  async function fetchNotifications(params: NotificationSearchParams = {}) {
    loading.value = true
    error.value = null
    try {
      const res: PageResponse<SystemNotification> = await adminService.getNotifications({
        ...params,
        page: params.page ?? notifCurrentPage.value,
        size: params.size ?? notifPageSize.value,
      })
      notifications.value = res.content
      notifTotalElements.value = res.totalElements
      notifTotalPages.value = res.totalPages
      notifCurrentPage.value = res.page
    } catch (err: any) {
      error.value = err.response?.data?.message ?? err.message ?? 'Lỗi tải danh sách thông báo'
    } finally {
      loading.value = false
    }
  }

  async function createNotification(payload: Omit<SystemNotification, 'id' | 'createdAt' | 'createdBy'>): Promise<SystemNotification> {
    loading.value = true
    error.value = null
    try {
      const notif = await adminService.createNotification(payload)
      await fetchNotifications({ page: notifCurrentPage.value })
      return notif
    } catch (err: any) {
      error.value = err.response?.data?.message ?? err.message ?? 'Tạo thông báo thất bại'
      throw err
    } finally {
      loading.value = false
    }
  }

  async function updateNotification(id: number, payload: Partial<SystemNotification>): Promise<SystemNotification> {
    loading.value = true
    error.value = null
    try {
      const updated = await adminService.updateNotification(id, payload)
      const idx = notifications.value.findIndex(n => n.id === id)
      if (idx !== -1) notifications.value[idx] = updated
      return updated
    } catch (err: any) {
      error.value = err.response?.data?.message ?? err.message ?? 'Cập nhật thông báo thất bại'
      throw err
    } finally {
      loading.value = false
    }
  }

  async function archiveNotification(id: number): Promise<void> {
    loading.value = true
    error.value = null
    try {
      const updated = await adminService.archiveNotification(id)
      const idx = notifications.value.findIndex(n => n.id === id)
      if (idx !== -1) notifications.value[idx] = updated
    } catch (err: any) {
      error.value = err.response?.data?.message ?? err.message ?? 'Lưu trữ thông báo thất bại'
      throw err
    } finally {
      loading.value = false
    }
  }

  // ── Reset Error ────────────────────────────────────────────
  function clearError() {
    error.value = null
  }

  return {
    // State all
    loading,
    error,
    clearError,

    // State & Actions for Users
    users,
    totalElements,
    totalPages,
    currentPage,
    pageSize,
    fetchUsers,
    createUser,
    updateUser,
    lockUser,
    unlockUser,

    // State & Actions for Notifications
    notifications,
    notifTotalElements,
    notifTotalPages,
    notifCurrentPage,
    notifPageSize,
    fetchNotifications,
    createNotification,
    updateNotification,
    archiveNotification,
  }
})