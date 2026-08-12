import api from './api'
import type {
  AdminCreateUserRequest,
  UpdateUserRequest,
  User,
  PageResponse,
  UserSearchParams,
} from '@/types'
import type { SystemNotification, NotificationSearchParams } from '@/stores/adminStore'

// ── Dashboard Types ──────────────────────────────────────────
export interface DailyCount {
  date: string   // "yyyy-MM-dd"
  count: number
}

export interface DashboardStats {
  // User stats
  totalUsers: number
  activeUsers: number
  lockedUsers: number
  inactiveUsers: number
  onlineUsers: number
  // Message stats
  totalMessages: number
  totalAiMessages: number
  messagesLast24h: number
  messagesLast7Days: number
  messagesLast30Days: number
  // Chart data
  messageVolume: DailyCount[]
  userGrowth: DailyCount[]
}

export const adminService = {
  // UC-07: Get list users (pagination + search)
  async getUsers(params: UserSearchParams = {}): Promise<PageResponse<User>> {
    const { data } = await api.get<PageResponse<User>>('/admin/users', { params })
    return data
  },

  // Get 1 user by id
  async getUser(id: number): Promise<User> {
    const { data } = await api.get<User>(`/admin/users/${id}`)
    return data
  },

  // UC-08: Create new user
  async createUser(payload: AdminCreateUserRequest): Promise<User> {
    const { data } = await api.post<User>('/admin/users', payload)
    return data
  },

  // UC-09: Update user info (not including password)
  async updateUser(id: number, payload: UpdateUserRequest): Promise<User> {
    const { data } = await api.put<User>(`/admin/users/${id}`, payload)
    return data
  },

  // UC-09: Lock account
  async lockUser(id: number): Promise<User> {
    const { data } = await api.patch<User>(`/admin/users/${id}/lock`)
    return data
  },

  // UC-09: Unlock account
  async unlockUser(id: number): Promise<User> {
    const { data } = await api.patch<User>(`/admin/users/${id}/unlock`)
    return data
  },

  // ── UC-10: Notifications Management ──────────────────────────────
  async getNotifications(params: NotificationSearchParams = {}): Promise<PageResponse<SystemNotification>> {
    const { data } = await api.get<PageResponse<SystemNotification>>('/admin/notifications', { params })
    return data
  },

  async createNotification(payload: Omit<SystemNotification, 'id' | 'createdAt' | 'createdBy'>): Promise<SystemNotification> {
    const { data } = await api.post<SystemNotification>('/admin/notifications', payload)
    return data
  },

  async updateNotification(id: number, payload: Partial<SystemNotification>): Promise<SystemNotification> {
    const { data } = await api.put<SystemNotification>(`/admin/notifications/${id}`, payload)
    return data
  },

  async archiveNotification(id: number): Promise<void> {
    const { data } = await api.patch<void>(`/admin/notifications/${id}/archive`)
    return data
  },

  // ── Dashboard ─────────────────────────────────────────────
  async getDashboardStats(): Promise<DashboardStats> {
    const { data } = await api.get<DashboardStats>('/admin/dashboard')
    return data
  },
}
