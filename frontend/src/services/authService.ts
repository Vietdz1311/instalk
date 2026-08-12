import axios from 'axios'
import api from './api'
import type { GoogleAuthRequest, LoginRequest, LoginResponse, RegisterRequest, User } from '@/types'

export interface UpdateProfileRequest {
  username: string
}

export interface ChangePasswordRequest {
  currentPassword: string | null
  newPassword: string
  confirmPassword: string
}

export interface UserProfileResponse {
  userId: number
  username: string
  email: string
  avatarUrl: string | null
  role: string
  status: string
  hasPassword: boolean
}
export const authService = {

  async login(payload: LoginRequest): Promise<LoginResponse> {
    const { data } = await api.post<LoginResponse>('/auth/login', payload)
    return data
  },

  async register(payload: RegisterRequest): Promise<User> {
    const { data } = await api.post<User>('/auth/register', payload)
    return data
  },

  async loginWithGoogle(payload: GoogleAuthRequest): Promise<LoginResponse> {
    const { data } = await api.post<LoginResponse>('/auth/google', payload)
    return data
  },

  async forgotPassword(payload: { email: string }): Promise<{ message: string }> {
    const { data } = await api.post<{ message: string }>('/auth/forgot-password', payload)
    return data
  },
  async getCurrentUser(): Promise<UserProfileResponse> {
    const { data } = await api.get<UserProfileResponse>('/auth/me')
    return data
  },

  async updateProfile(payload: UpdateProfileRequest): Promise<UserProfileResponse> {
    const { data } = await api.put<UserProfileResponse>('/auth/me', payload)
    return data
  },

  async changePassword(payload: ChangePasswordRequest): Promise<{ message: string }> {
    const { data } = await api.put<{ message: string }>('/auth/me/password', payload)
    return data
  },

}
