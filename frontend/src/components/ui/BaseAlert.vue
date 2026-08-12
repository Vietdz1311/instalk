<script setup lang="ts">
defineProps<{
  type?: 'error' | 'success' | 'info' | 'warning'
  message: string
}>()
</script>

<template>
  <div
    class="flex items-start gap-3 px-4 py-3 rounded-lg text-sm"
    :class="{
      'bg-red-50 text-red-700 border border-red-100': !type || type === 'error',
      'bg-green-50 text-green-700 border border-green-100': type === 'success',
      'bg-blue-50 text-blue-700 border border-blue-100': type === 'info',
      'bg-yellow-50 text-yellow-700 border border-yellow-100': type === 'warning',
    }"
  >
    <svg class="w-4 h-4 mt-0.5 shrink-0" fill="currentColor" viewBox="0 0 20 20">
      <path fill-rule="evenodd"
        d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7 4a1 1 0 11-2 0 1 1 0 012 0zm-1-9a1 1 0 00-1 1v4a1 1 0 102 0V6a1 1 0 00-1-1z"
        clip-rule="evenodd" />
    </svg>
    <span>{{ message }}</span>
  </div>
</template>
