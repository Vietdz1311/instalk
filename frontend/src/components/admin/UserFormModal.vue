<script setup lang="ts">
import { reactive, watch, computed } from 'vue'
import type { User, AdminCreateUserRequest, UpdateUserRequest } from '@/types'
import BaseInput from '@/components/ui/BaseInput.vue'
import BaseAlert from '@/components/ui/BaseAlert.vue'

const props = defineProps<{
  open: boolean
  mode: 'create' | 'edit'
  user?: User | null
  loading?: boolean
  serverError?: string | null
}>()

const emit = defineEmits<{
  submit: [payload: AdminCreateUserRequest | UpdateUserRequest]
  close: []
}>()

const title = computed(() => props.mode === 'create' ? 'Tạo tài khoản mới' : 'Chỉnh sửa thông tin')

// ── Form state ──────────────────────────────────────────────
const form = reactive({
  username: '',
  email: '',
  password: '',
  role: 'USER' as 'USER' | 'ADMIN',
})

const errors = reactive({ username: '', email: '', password: '' })

// Fill form when open edit
watch(() => [props.open, props.user], () => {
  if (props.open && props.mode === 'edit' && props.user) {
    form.username = props.user.username
    form.email    = props.user.email
    form.role     = props.user.role === 'ADMIN' ? 'ADMIN' : 'USER'
    form.password = ''
  }
  if (props.open && props.mode === 'create') {
    form.username = ''
    form.email    = ''
    form.password = ''
    form.role     = 'USER'
  }
  // Reset errors
  errors.username = ''
  errors.email    = ''
  errors.password = ''
}, { immediate: true })

function validate(): boolean {
  errors.username = ''
  errors.email    = ''
  errors.password = ''
  let ok = true

  if (!form.username.trim()) {
    errors.username = 'Username không được để trống'; ok = false
  } else if (form.username.length < 3) {
    errors.username = 'Username tối thiểu 3 ký tự'; ok = false
  }

  if (props.mode === 'create') {
    if (!form.email.trim()) {
      errors.email = 'Email không được để trống'; ok = false
    } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email)) {
      errors.email = 'Email không hợp lệ'; ok = false
    }
    if (!form.password) {
      errors.password = 'Mật khẩu không được để trống'; ok = false
    } else if (form.password.length < 8) {
      errors.password = 'Mật khẩu tối thiểu 8 ký tự'; ok = false
    } else if (!/(?=.*[A-Za-z])(?=.*\d)/.test(form.password)) {
      errors.password = 'Mật khẩu phải có chữ và số'; ok = false
    }
  }
  return ok
}

function handleSubmit() {
  if (!validate()) return
  if (props.mode === 'create') {
    emit('submit', {
      username: form.username,
      email: form.email,
      password: form.password,
      role: form.role,
    } as AdminCreateUserRequest)
  } else {
    emit('submit', {
      username: form.username,
      role: form.role,
    } as UpdateUserRequest)
  }
}
</script>

<template>
  <Teleport to="body">
    <Transition
      enter-active-class="transition duration-150 ease-out"
      enter-from-class="opacity-0"
      enter-to-class="opacity-100"
      leave-active-class="transition duration-100 ease-in"
      leave-from-class="opacity-100"
      leave-to-class="opacity-0"
    >
      <div v-if="open" class="fixed inset-0 z-50 flex items-start justify-center p-4 pt-16 overflow-y-auto">
        <!-- Backdrop -->
        <div class="absolute inset-0 bg-black/40 backdrop-blur-sm" @click="$emit('close')" />

        <!-- Modal -->
        <div class="relative w-full max-w-lg bg-white rounded-2xl shadow-2xl z-10">
          <!-- Header -->
          <div class="flex items-center justify-between px-6 py-4 border-b border-gray-100">
            <h2 class="text-base font-semibold text-gray-900">{{ title }}</h2>
            <button @click="$emit('close')" class="btn-ghost p-1.5">
              <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
              </svg>
            </button>
          </div>

          <!-- Body -->
          <form @submit.prevent="handleSubmit" class="p-6 flex flex-col gap-4">
            <BaseAlert v-if="serverError" :message="serverError" type="error" />

            <BaseInput
              v-model="form.username"
              label="Username"
              placeholder="Ví dụ: nguyen_van_a"
              :error="errors.username"
              autocomplete="off"
            />

            <!-- Email — only show when create new, don't allow edit -->
            <BaseInput
              v-if="mode === 'create'"
              v-model="form.email"
              label="Email"
              type="email"
              placeholder="user@example.com"
              :error="errors.email"
              autocomplete="off"
            />
            <div v-else class="flex flex-col gap-1.5">
              <label class="text-sm font-medium text-gray-700">Email</label>
              <input
                type="email"
                :value="user?.email"
                disabled
                class="input-field bg-gray-50 cursor-not-allowed text-gray-400"
              />
              <p class="text-xs text-gray-400">Email không thể thay đổi</p>
            </div>

            <!-- Password — only when create new -->
            <BaseInput
              v-if="mode === 'create'"
              v-model="form.password"
              label="Mật khẩu"
              type="password"
              placeholder="Tối thiểu 8 ký tự, có chữ và số"
              :error="errors.password"
              autocomplete="new-password"
            />
            <div v-else class="flex flex-col gap-1.5">
              <label class="text-sm font-medium text-gray-700">Mật khẩu</label>
              <input
                type="password"
                value="••••••••"
                disabled
                class="input-field bg-gray-50 cursor-not-allowed text-gray-400"
              />
              <p class="text-xs text-gray-400">Admin không thể thay đổi mật khẩu của người dùng</p>
            </div>

            <!-- Role -->
            <div class="flex flex-col gap-1.5">
              <label class="text-sm font-medium text-gray-700">Vai trò</label>
              <select v-model="form.role" class="input-field">
                <option value="USER">User</option>
                <option value="ADMIN">Admin</option>
              </select>
            </div>
          </form>

          <!-- Footer -->
          <div class="flex items-center justify-end gap-3 px-6 py-4 border-t border-gray-100">
            <button @click="$emit('close')" class="btn-secondary" :disabled="loading">
              Hủy
            </button>
            <button @click="handleSubmit" class="btn-primary" :disabled="loading">
              <svg v-if="loading" class="w-4 h-4 animate-spin" fill="none" viewBox="0 0 24 24">
                <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4" />
                <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z" />
              </svg>
              {{ mode === 'create' ? 'Tạo tài khoản' : 'Lưu thay đổi' }}
            </button>
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>
