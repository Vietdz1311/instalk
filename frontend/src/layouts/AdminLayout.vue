<script setup lang="ts">
import AdminSidebar from '@/components/admin/AdminSidebar.vue'
</script>

<template>
  <div class="flex h-screen overflow-hidden bg-gray-50">
    <AdminSidebar />
    <main class="flex-1 flex flex-col min-w-0 overflow-hidden">
      <RouterView />
    </main>
  </div>
</template>
