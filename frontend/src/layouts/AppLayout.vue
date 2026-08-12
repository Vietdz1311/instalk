<script setup lang="ts">
import { onMounted, onUnmounted } from 'vue'
import AppHeader from '@/components/layout/AppHeader.vue'
import AppFooter from '@/components/layout/AppFooter.vue'
import AppSidebar from '@/components/layout/AppSidebar.vue'
import { useChatStore } from '@/stores/chatStore'

const chatStore = useChatStore()

onMounted(() => chatStore.initWebSocket())
onUnmounted(() => chatStore.disconnectWebSocket())
</script>

<template>
  <div class="flex flex-col h-screen overflow-hidden bg-gray-50">
    <AppHeader />
    <div class="flex flex-1 min-h-0">
      <AppSidebar />
      <main class="flex-1 flex flex-col min-w-0 overflow-hidden">
        <RouterView />
      </main>
    </div>
    <AppFooter />
  </div>
</template>
