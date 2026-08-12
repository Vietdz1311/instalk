import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authService } from '@/services/authService'
import type { LoginRequest, LoginResponse, RegisterRequest } from '@/types'

export const useAuthStore = defineStore('auth', () => {
  // ── State ──────────────────────────────────────────────────
  const token = ref<string | null>(localStorage.getItem('token'))
  const user = ref<LoginResponse | null>(
    JSON.parse(localStorage.getItem('user') ?? 'null'),
  )
  const loading = ref(false)
  const error = ref<string | null>(null)

  // ── Getters ────────────────────────────────────────────────
  const isAuthenticated = computed(() => !!token.value)
  const currentUser = computed(() => user.value)
  const isAdmin = computed(() => user.value?.role === 'ADMIN')

  function persistSession(response: LoginResponse) {
    token.value = response.token
    user.value = response
    localStorage.setItem('token', response.token)
    localStorage.setItem('user', JSON.stringify(response))
  }

  // ── Actions ────────────────────────────────────────────────
  async function login(payload: LoginRequest) {
    loading.value = true
    error.value = null
    try {
      const response = await authService.login(payload)
      persistSession(response)
      return response
    } catch (err: any) {
      error.value = err.response?.data?.message ?? err.message ?? 'Đăng nhập thất bại'
      throw err
    } finally {
      loading.value = false
    }
  }

  async function register(payload: RegisterRequest) {
    loading.value = true
    error.value = null
    try {
      return await authService.register(payload)
    } catch (err: any) {
      error.value = err.response?.data?.message ?? err.message ?? 'Đăng ký thất bại'
      throw err
    } finally {
      loading.value = false
    }
  }

  async function loginWithGoogle(idToken: string) {
    loading.value = true
    error.value = null
    try {
      const response = await authService.loginWithGoogle({ idToken })
      persistSession(response)
      return response
    } catch (err: any) {
      error.value = err.response?.data?.message ?? err.message ?? 'Đăng nhập Google thất bại'
      throw err
    } finally {
      loading.value = false
    }
  }

  async function forgotPassword(email: string) {
    loading.value = true
    error.value = null
    try {
      return await authService.forgotPassword({ email })
    } catch (err: any) {
      if (err.code === 'ECONNABORTED') {
        error.value = 'Yêu cầu đang xử lý lâu hơn bình thường, vui lòng kiểm tra email hoặc thử lại sau.'
      } else {
        error.value = err.response?.data?.message ?? 'Gửi yêu cầu thất bại, vui lòng thử lại.'
      }
      throw err
    } finally {
      loading.value = false
    }
  }

  async function updateUsername(username: string) {
    loading.value = true
    error.value = null
    try {
      const profile = await authService.updateProfile({ username })
      if (user.value) {
        user.value = { ...user.value, username: profile.username }
        localStorage.setItem('user', JSON.stringify(user.value))
      }
      return profile
    } catch (err: any) {
      error.value = err.response?.data?.message ?? 'Cập nhật tên người dùng thất bại'
      throw err
    } finally {
      loading.value = false
    }
  }

  async function changePassword(payload: { currentPassword: string | null; newPassword: string; confirmPassword: string }) {
    loading.value = true
    error.value = null
    try {
      return await authService.changePassword(payload)
    } catch (err: any) {
      error.value = err.response?.data?.message ?? 'Đổi mật khẩu thất bại'
      throw err
    } finally {
      loading.value = false
    }
  }

  function logout() {
    token.value = null
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  function clearError() {
    error.value = null
  }

  return {
    token,
    user,
    loading,
    error,
    isAuthenticated,
    currentUser,
    isAdmin,
    login,
    register,
    loginWithGoogle,
    forgotPassword,
    updateUsername,
    changePassword,
    logout,
    clearError,
  }
})
