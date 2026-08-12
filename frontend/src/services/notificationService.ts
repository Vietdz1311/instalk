import api from './api'
import type { Notification } from '@/types'

export const notificationService = {
  // Get active notifications for the current user
  async getUserNotifications(): Promise<Notification[]> {
    const { data } = await api.get<Notification[]>('/notifications')
    return data
  },

  // Mark a specific notification as read
  async markAsRead(id: number): Promise<Notification> {
    const { data } = await api.patch<Notification>(`/notifications/${id}/read`)
    return data
  },

  // Mark all notifications as read
  async markAllAsRead(): Promise<{ message: string }> {
    const { data } = await api.post<{ message: string }>('/notifications/read-all')
    return data
  }
}
