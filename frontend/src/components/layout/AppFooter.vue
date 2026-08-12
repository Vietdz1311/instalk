<script setup lang="ts">
const year = new Date().getFullYear()
</script>

<template>
  <footer class="h-12 bg-gray-900 border-t border-gray-700/50 flex items-center justify-between px-6 shrink-0">
    <span class="text-[11px] text-gray-500 font-medium tracking-wide">© {{ year }} Instalk. All rights reserved.</span>
    <div class="flex items-center gap-5">
      <a href="#" class="text-[11px] text-gray-400 hover:text-indigo-400 transition-colors font-medium">Điều khoản</a>
      <a href="#" class="text-[11px] text-gray-400 hover:text-indigo-400 transition-colors font-medium">Bảo mật</a>
      <a href="#" class="text-[11px] text-gray-400 hover:text-indigo-400 transition-colors font-medium">Hỗ trợ</a>
    </div>
  </footer>
</template>