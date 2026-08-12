<script setup lang="ts">
import { ref } from 'vue'
import { useAuthStore } from '@/stores/authStore'

const authStore = useAuthStore()
const user = authStore.currentUser

// ----- Đổi tên -----
const username = ref(user?.username ?? '')
const savingProfile = ref(false)

async function saveProfile() {
  if (!username.value.trim()) {
    alert('Tên người dùng không được để trống')
    return
  }
  savingProfile.value = true
  try {
    await authStore.updateUsername(username.value.trim())
    alert('Cập nhật thông tin thành công')
  } catch (err: any) {
    alert(err.response?.data?.message ?? 'Có lỗi xảy ra, vui lòng thử lại')
  } finally {
    savingProfile.value = false
  }
}

// ----- Đổi mật khẩu -----
const currentPassword = ref('')
const newPassword = ref('')
const confirmPassword = ref('')
const savingPassword = ref(false)

async function changePassword() {
  if (!newPassword.value || newPassword.value.length < 6) {
    alert('Mật khẩu mới phải có ít nhất 6 ký tự')
    return
  }
  if (newPassword.value !== confirmPassword.value) {
    alert('Mật khẩu xác nhận không khớp')
    return
  }
  savingPassword.value = true
  try {
    await authStore.changePassword({
      currentPassword: currentPassword.value || null,
      newPassword: newPassword.value,
      confirmPassword: confirmPassword.value,
    })
    alert('Đổi mật khẩu thành công')
    currentPassword.value = ''
    newPassword.value = ''
    confirmPassword.value = ''
  } catch (err: any) {
    alert(err.response?.data?.message ?? 'Có lỗi xảy ra, vui lòng thử lại')
  } finally {
    savingPassword.value = false
  }
}

async function handleSave() {
  await saveProfile()
  if (newPassword.value || confirmPassword.value) {
    await changePassword()
  }
}

function handleCancel() {
  username.value = user?.username ?? ''
  currentPassword.value = ''
  newPassword.value = ''
  confirmPassword.value = ''
}
</script>

<template>
  <div class="flex-1 min-h-screen overflow-y-auto bg-gradient-to-br from-gray-950 via-indigo-950 to-gray-900 p-6 md:p-8">
    <div class="max-w-xl mx-auto">
      
      <div class="mb-8">
        <h1 class="text-2xl font-bold text-white tracking-tight">Hồ sơ cá nhân</h1>
        <p class="text-xs text-gray-400 mt-1">Xem, cập nhật thông tin nhận diện tài khoản và bảo mật mật khẩu.</p>
      </div>

      <div class="bg-white/5 border border-white/10 rounded-2xl backdrop-blur-sm p-6 md:p-8 shadow-xl shadow-black/10">
        
        <div class="flex items-center gap-5 pb-6 border-b border-white/5 mb-6">
          <div class="relative">
            <div class="w-20 h-20 bg-indigo-500/15 border border-indigo-500/20 rounded-2xl flex items-center justify-center text-indigo-400 font-bold text-3xl shadow-inner select-none">
              {{ user?.username?.charAt(0).toUpperCase() ?? 'U' }}
            </div>
            <span class="absolute -bottom-1 -right-1 w-4 h-4 bg-green-400 border-2 border-gray-950 rounded-full shadow-sm animate-pulse" />
          </div>
          <div>
            <h2 class="text-xl font-bold text-white tracking-wide">{{ user?.username }}</h2>
            <span class="inline-block mt-1.5 text-[10px] font-bold uppercase tracking-wider px-2.5 py-0.5 rounded-full bg-indigo-500/10 text-indigo-400 border border-indigo-500/20 select-none">
              {{ user?.role }}
            </span>
          </div>
        </div>

        <div class="space-y-5">
          
          <div class="flex flex-col gap-1.5">
            <label class="text-xs font-semibold text-gray-300 tracking-wide uppercase">Tên người dùng</label>
            <input 
              type="text" 
              v-model="username"
              placeholder="Nhập tên người dùng..."
              class="w-full px-4 py-3 bg-white/5 border border-white/10 rounded-xl text-sm text-white placeholder-gray-500 focus:outline-none focus:border-indigo-500/50 focus:bg-white/8 focus:ring-4 focus:ring-indigo-500/10 transition-all duration-200" 
            />
          </div>

          <div class="flex flex-col gap-1.5">
            <label class="text-xs font-semibold text-gray-300 tracking-wide uppercase">ID người dùng</label>
            <div class="relative">
              <input 
                type="text" 
                :value="user?.userId" 
                disabled 
                class="w-full px-4 py-3 bg-white/[0.02] border border-white/5 rounded-xl text-sm text-gray-500 cursor-not-allowed select-none"
              />
              <span class="absolute right-3.5 top-1/2 -translate-y-1/2 text-gray-600">
                <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z" />
                </svg>
              </span>
            </div>
          </div>

          <div class="flex flex-col gap-1.5">
            <label class="text-xs font-semibold text-gray-300 tracking-wide uppercase">Vai trò quyền hạn</label>
            <div class="relative">
              <input 
                type="text" 
                :value="user?.role" 
                disabled 
                class="w-full px-4 py-3 bg-white/[0.02] border border-white/5 rounded-xl text-sm text-gray-500 cursor-not-allowed select-none"
              />
              <span class="absolute right-3.5 top-1/2 -translate-y-1/2 text-gray-600">
                <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z" />
                </svg>
              </span>
            </div>
          </div>

          <div class="pt-5 mt-2 border-t border-white/5">
            <div class="mb-4">
              <h3 class="text-sm font-semibold text-white tracking-tight">Đổi mật khẩu</h3>
              <p class="text-[11px] text-gray-400 mt-0.5">Để trống vùng này nếu bạn không có nhu cầu đổi mật khẩu mới.</p>
            </div>
            
            <div class="space-y-3">
              <input 
                type="password" 
                placeholder="Mật khẩu hiện tại" 
                v-model="currentPassword"
                class="w-full px-4 py-3 bg-white/5 border border-white/10 rounded-xl text-sm text-white placeholder-gray-500 focus:outline-none focus:border-indigo-500/50 focus:bg-white/8 focus:ring-4 focus:ring-indigo-500/10 transition-all duration-200" 
              />
              <input 
                type="password" 
                placeholder="Mật khẩu mới (tối thiểu 6 ký tự)" 
                v-model="newPassword"
                class="w-full px-4 py-3 bg-white/5 border border-white/10 rounded-xl text-sm text-white placeholder-gray-500 focus:outline-none focus:border-indigo-500/50 focus:bg-white/8 focus:ring-4 focus:ring-indigo-500/10 transition-all duration-200" 
              />
              <input 
                type="password" 
                placeholder="Xác nhận lại mật khẩu mới" 
                v-model="confirmPassword"
                class="w-full px-4 py-3 bg-white/5 border border-white/10 rounded-xl text-sm text-white placeholder-gray-500 focus:outline-none focus:border-indigo-500/50 focus:bg-white/8 focus:ring-4 focus:ring-indigo-500/10 transition-all duration-200" 
              />
            </div>
          </div>

          <div class="flex gap-3 pt-4 border-t border-white/5 justify-end">
            <button 
              type="button"
              @click="handleCancel"
              class="px-5 py-2.5 border border-white/10 bg-white/5 hover:bg-white/10 text-white font-medium text-sm rounded-xl transition-all backdrop-blur-sm active:scale-98"
            >
              Hủy
            </button>

            <!-- Cancel button (Style Indigo glowing) -->
            <button 
              type="button"
              @click="handleSave"
              :disabled="savingProfile || savingPassword"
              class="px-5 py-2.5 bg-indigo-500 hover:bg-indigo-400 text-white font-semibold text-sm rounded-xl transition-all shadow-lg shadow-indigo-500/25 hover:shadow-indigo-400/30 hover:-translate-y-0.5 active:translate-y-0 disabled:opacity-40 disabled:cursor-not-allowed disabled:transform-none"
            >
              {{ savingProfile || savingPassword ? 'Đang lưu...' : 'Lưu thay đổi' }}
            </button>
          </div>
          
        </div>
      </div>
      
    </div>
  </div>
</template>