import api from './api'
import type { CreateGroupRequest, ContactUser } from '@/types'

export const chatService = {
  async getRooms(): Promise<any[]> {
    const { data } = await api.get<any[]>('/chat/rooms')
    return data
  },

  async getMessages(roomId: number): Promise<any[]> {
    const { data } = await api.get<any[]>(`/chat/rooms/${roomId}/messages`)
    return data
  },

  async createGroup(req: CreateGroupRequest): Promise<any> {
    const { data } = await api.post<any>('/chat/groups', req)
    return data
  },

  async addMember(groupId: number, userId: number): Promise<any> {
    const { data } = await api.post<any>(`/chat/groups/${groupId}/members`, { userId })
    return data
  },

  async removeMember(groupId: number, userId: number): Promise<void> {
    await api.delete(`/chat/groups/${groupId}/members/${userId}`)
  },

  async leaveGroup(groupId: number): Promise<void> {
    await api.post(`/chat/groups/${groupId}/leave`)
  },

  async getUsers(): Promise<ContactUser[]> {
    const { data } = await api.get<ContactUser[]>('/chat/users')
    return data
  },
}
