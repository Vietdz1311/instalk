<script setup lang="ts">
import { ref, onMounted, onUnmounted, computed, watch, nextTick } from 'vue'
import { adminService } from '@/services/adminService'
import { chatWs } from '@/services/websocketService'
import type { DashboardStats } from '@/services/adminService'

// ── State ──────────────────────────────────────────────────
const stats   = ref<DashboardStats | null>(null)
const loading = ref(false)
const error   = ref<string | null>(null)
const wsOnline = ref(chatWs.isConnected())
const msgRange = ref<'day' | 'week' | 'month'>('week')
let wsCheckInterval: ReturnType<typeof setInterval>
let Chart: any = null

// ── Fetch stats ────────────────────────────────────────────
async function fetchStats() {
  loading.value = true
  error.value   = null
  try {
    stats.value = await adminService.getDashboardStats()
    await nextTick()
    await renderCharts()
  } catch (e: any) {
    error.value = e.response?.data?.message ?? 'Không thể tải dữ liệu dashboard'
  } finally {
    loading.value = false
  }
}

// ── Computed message count for selected range ──────────────
const messageCountForRange = computed(() => {
  if (!stats.value) return 0
  if (msgRange.value === 'day')   return stats.value.messagesLast24h
  if (msgRange.value === 'week')  return stats.value.messagesLast7Days
  return stats.value.messagesLast30Days
})

// ── Chart.js lazy load + render ────────────────────────────
let chartMsgInstance: any = null
let chartUserInstance: any = null

async function loadChartJs() {
  if (Chart) return
  const { Chart: ChartClass, registerables } = await import('chart.js')
  ChartClass.register(...registerables)
  Chart = ChartClass
}

async function renderCharts() {
  if (!stats.value) return
  await loadChartJs()

  chartMsgInstance?.destroy()
  chartUserInstance?.destroy()

  const msgCanvas  = document.getElementById('chart-messages') as HTMLCanvasElement | null
  const userCanvas = document.getElementById('chart-users') as HTMLCanvasElement | null

  // ─ Message volume bar chart ─────────────────────────────
  if (msgCanvas && stats.value.messageVolume.length > 0) {
    const labels = stats.value.messageVolume.map(d => formatDate(d.date))
    const data   = stats.value.messageVolume.map(d => d.count)
    chartMsgInstance = new Chart(msgCanvas, {
      type: 'bar',
      data: {
        labels,
        datasets: [{
          label: 'Tin nhắn',
          data,
          backgroundColor: 'rgba(129,140,248,0.7)',
          borderColor: 'rgba(129,140,248,1)',
          borderWidth: 1,
          borderRadius: 4,
        }],
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: { legend: { display: false } },
        scales: {
          x: { grid: { display: false }, ticks: { color: '#94a3b8', font: { size: 11 } } },
          y: {
            beginAtZero: true,
            ticks: { color: '#94a3b8', precision: 0, font: { size: 11 } },
            grid: { color: 'rgba(255,255,255,0.06)' },
          },
        },
      },
    })
  }

  // ─ User growth line chart ────────────────────────────────
  if (userCanvas && stats.value.userGrowth.length > 0) {
    const labels = stats.value.userGrowth.map(d => formatDate(d.date))
    const data   = stats.value.userGrowth.map(d => d.count)
    const cumulative: number[] = []
    data.reduce((acc, v, i) => { cumulative[i] = acc + v; return cumulative[i] }, 0)

    chartUserInstance = new Chart(userCanvas, {
      type: 'line',
      data: {
        labels,
        datasets: [
          {
            label: 'Người dùng mới / ngày',
            data,
            borderColor: 'rgba(129,140,248,1)',
            backgroundColor: 'rgba(129,140,248,0.12)',
            borderWidth: 2,
            pointBackgroundColor: 'rgba(129,140,248,1)',
            pointRadius: 3,
            tension: 0.4,
            fill: true,
            yAxisID: 'y',
          },
          {
            label: 'Tổng tích lũy',
            data: cumulative,
            borderColor: 'rgba(52,211,153,1)',
            backgroundColor: 'transparent',
            borderWidth: 2,
            pointRadius: 2,
            tension: 0.4,
            borderDash: [5, 3],
            yAxisID: 'y1',
          },
        ],
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        interaction: { mode: 'index', intersect: false },
        plugins: {
          legend: {
            display: true,
            labels: { color: '#94a3b8', font: { size: 11 }, boxWidth: 12 },
          },
        },
        scales: {
          x: { grid: { display: false }, ticks: { color: '#94a3b8', font: { size: 11 } } },
          y: {
            beginAtZero: true, position: 'left',
            ticks: { color: '#94a3b8', precision: 0, font: { size: 11 } },
            grid: { color: 'rgba(255,255,255,0.06)' },
          },
          y1: {
            beginAtZero: true, position: 'right',
            ticks: { color: '#34d399', precision: 0, font: { size: 11 } },
            grid: { drawOnChartArea: false },
          },
        },
      },
    })
  }
}

function formatDate(iso: string) {
  const [, m, d] = iso.split('-')
  return `${d}/${m}`
}

// ── Lifecycle ──────────────────────────────────────────────
onMounted(async () => {
  await fetchStats()
  wsCheckInterval = setInterval(() => {
    wsOnline.value = chatWs.isConnected()
  }, 3000)
})

onUnmounted(() => {
  clearInterval(wsCheckInterval)
  chartMsgInstance?.destroy()
  chartUserInstance?.destroy()
})

watch(msgRange, () => {})
</script>

<template>
  <!-- Nền tối chuyển màu xanh lam mờ ảo, đồng bộ với các trang admin khác -->
  <div class="flex-1 min-h-0 overflow-y-auto bg-gradient-to-br from-gray-950 via-indigo-950 to-gray-900">
    <div class="max-w-7xl mx-auto px-6 py-6">

      <!-- Header -->
      <div class="flex items-center justify-between mb-6">
        <div>
          <h1 class="text-xl font-bold text-white">Dashboard</h1>
          <p class="text-sm text-slate-400 mt-0.5">Tổng quan hệ thống Instalk</p>
        </div>
        <div class="flex items-center gap-3">
          <!-- WS indicator -->
          <div class="flex items-center gap-2 px-3 py-1.5 rounded-full text-xs font-semibold border backdrop-blur-sm"
            :class="wsOnline
              ? 'bg-green-500/10 text-green-400 border-green-500/20'
              : 'bg-red-500/10 text-red-400 border-red-500/20'">
            <span class="w-2 h-2 rounded-full animate-pulse"
              :class="wsOnline ? 'bg-green-400' : 'bg-red-400'"></span>
            {{ wsOnline ? 'WebSocket: Online' : 'WebSocket: Offline' }}
          </div>
          <button
            @click="fetchStats"
            :disabled="loading"
            class="flex items-center gap-1.5 px-4 py-2.5 bg-indigo-500 hover:bg-indigo-400 disabled:bg-indigo-500/40 disabled:cursor-not-allowed text-white text-sm font-semibold rounded-xl transition-all shadow-lg shadow-indigo-500/25 hover:-translate-y-0.5 active:translate-y-0"
          >
            <svg v-if="loading" class="w-4 h-4 animate-spin" fill="none" viewBox="0 0 24 24">
              <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"/>
              <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z"/>
            </svg>
            <svg v-else class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15" />
            </svg>
            Làm mới
          </button>
        </div>
      </div>

      <!-- Error -->
      <div v-if="error" class="mb-6 bg-red-500/10 border border-red-500/20 rounded-2xl px-5 py-4 text-sm text-red-400 backdrop-blur-sm">
        {{ error }}
      </div>

      <!-- Loading skeleton -->
      <template v-if="loading && !stats">
        <div class="grid grid-cols-2 lg:grid-cols-5 gap-4 mb-8 animate-pulse">
          <div v-for="i in 5" :key="i" class="bg-white/5 border border-white/10 rounded-2xl h-28"></div>
        </div>
        <div class="grid grid-cols-1 lg:grid-cols-2 gap-6 animate-pulse">
          <div v-for="i in 2" :key="i" class="bg-white/5 border border-white/10 rounded-2xl h-64"></div>
        </div>
      </template>

      <template v-else-if="stats">
        <!-- ── Section 1: User stats cards ─────────────────────────── -->
        <section class="mb-8">
          <h2 class="text-xs font-bold uppercase tracking-widest text-slate-400 mb-4">Người dùng</h2>
          <div class="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-5 gap-4">

            <!-- Total users -->
            <div class="bg-white/5 border border-white/10 rounded-2xl p-5 backdrop-blur-sm shadow-xl hover:bg-white/[0.07] transition-colors">
              <div class="flex items-center justify-between mb-3">
                <span class="text-xs font-semibold text-slate-400 uppercase tracking-wider">Tổng</span>
                <div class="w-8 h-8 bg-indigo-500/10 border border-indigo-500/20 rounded-lg flex items-center justify-center">
                  <svg class="w-4 h-4 text-indigo-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                      d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0z" />
                  </svg>
                </div>
              </div>
              <p class="text-3xl font-extrabold text-white">{{ stats.totalUsers.toLocaleString() }}</p>
              <p class="text-xs text-slate-500 mt-1">người dùng</p>
            </div>

            <!-- Active -->
            <div class="bg-white/5 border border-white/10 rounded-2xl p-5 backdrop-blur-sm shadow-xl hover:bg-white/[0.07] transition-colors">
              <div class="flex items-center justify-between mb-3">
                <span class="text-xs font-semibold text-green-400 uppercase tracking-wider">Hoạt động</span>
                <div class="w-8 h-8 bg-green-500/10 border border-green-500/20 rounded-lg flex items-center justify-center">
                  <svg class="w-4 h-4 text-green-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
                  </svg>
                </div>
              </div>
              <p class="text-3xl font-extrabold text-green-400">{{ stats.activeUsers.toLocaleString() }}</p>
              <p class="text-xs text-slate-500 mt-1">tài khoản hoạt động</p>
            </div>

            <!-- Locked -->
            <div class="bg-white/5 border border-white/10 rounded-2xl p-5 backdrop-blur-sm shadow-xl hover:bg-white/[0.07] transition-colors">
              <div class="flex items-center justify-between mb-3">
                <span class="text-xs font-semibold text-red-400 uppercase tracking-wider">Bị khóa</span>
                <div class="w-8 h-8 bg-red-500/10 border border-red-500/20 rounded-lg flex items-center justify-center">
                  <svg class="w-4 h-4 text-red-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M18.364 18.364A9 9 0 005.636 5.636m12.728 12.728A9 9 0 015.636 5.636m12.728 12.728L5.636 5.636" />
                  </svg>
                </div>
              </div>
              <p class="text-3xl font-extrabold text-red-400">{{ stats.lockedUsers.toLocaleString() }}</p>
              <p class="text-xs text-slate-500 mt-1">tài khoản bị khóa</p>
            </div>

            <!-- Inactive -->
            <div class="bg-white/5 border border-white/10 rounded-2xl p-5 backdrop-blur-sm shadow-xl hover:bg-white/[0.07] transition-colors">
              <div class="flex items-center justify-between mb-3">
                <span class="text-xs font-semibold text-slate-400 uppercase tracking-wider">Không HĐ</span>
                <div class="w-8 h-8 bg-white/5 border border-white/10 rounded-lg flex items-center justify-center">
                  <svg class="w-4 h-4 text-slate-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M18.364 5.636a9 9 0 010 12.728m0 0l-2.829-2.829m2.829 2.829L21 21M15.536 8.464a5 5 0 010 7.072m0 0l-2.829-2.829m-4.243 2.829a4.978 4.978 0 01-1.414-2.83m-1.414 4.243a9 9 0 01-2.167-9.238m7.824 2.167a1 1 0 111.414 1.414m-1.414-1.414L10 10m6.586 6.586L21 21" />
                  </svg>
                </div>
              </div>
              <p class="text-3xl font-extrabold text-slate-300">{{ stats.inactiveUsers.toLocaleString() }}</p>
              <p class="text-xs text-slate-500 mt-1">không hoạt động</p>
            </div>

            <!-- Online now -->
            <div class="bg-gradient-to-br from-indigo-500/20 to-indigo-600/10 border border-indigo-500/30 rounded-2xl p-5 backdrop-blur-sm shadow-xl shadow-indigo-500/10 hover:-translate-y-0.5 transition-transform">
              <div class="flex items-center justify-between mb-3">
                <span class="text-xs font-semibold text-indigo-300 uppercase tracking-wider">Online</span>
                <span class="flex items-center gap-1">
                  <span class="w-2 h-2 rounded-full bg-green-400 animate-pulse"></span>
                </span>
              </div>
              <p class="text-3xl font-extrabold text-white">{{ stats.onlineUsers.toLocaleString() }}</p>
              <p class="text-xs text-indigo-300 mt-1">đang kết nối ngay</p>
            </div>
          </div>
        </section>

        <!-- ── Section 2: Message stats ─────────────────────────────── -->
        <section class="mb-8">
          <div class="flex items-center justify-between mb-4">
            <h2 class="text-xs font-bold uppercase tracking-widest text-slate-400">Tin nhắn</h2>
            <!-- Range selector -->
            <div class="flex bg-white/5 border border-white/10 rounded-xl p-1 gap-1">
              <button v-for="opt in [{v:'day',l:'Hôm nay'},{v:'week',l:'7 ngày'},{v:'month',l:'30 ngày'}]"
                :key="opt.v"
                @click="msgRange = opt.v as any"
                class="px-3 py-1.5 rounded-lg text-xs font-semibold transition-all"
                :class="msgRange === opt.v
                  ? 'bg-indigo-500 text-white shadow-md shadow-indigo-500/20'
                  : 'text-slate-400 hover:text-white hover:bg-white/5'"
              >{{ opt.l }}</button>
            </div>
          </div>

          <div class="grid grid-cols-1 sm:grid-cols-3 gap-4">
            <!-- Messages in range -->
            <div class="bg-white/5 border border-white/10 rounded-2xl p-5 backdrop-blur-sm shadow-xl">
              <p class="text-xs font-semibold text-slate-400 uppercase tracking-wider mb-2">Tin nhắn trong kỳ</p>
              <p class="text-4xl font-extrabold text-indigo-400">{{ messageCountForRange.toLocaleString() }}</p>
              <p class="text-xs text-slate-500 mt-1">
                {{ msgRange === 'day' ? '24 giờ qua' : msgRange === 'week' ? '7 ngày qua' : '30 ngày qua' }}
              </p>
            </div>

            <!-- Total messages -->
            <div class="bg-white/5 border border-white/10 rounded-2xl p-5 backdrop-blur-sm shadow-xl">
              <p class="text-xs font-semibold text-slate-400 uppercase tracking-wider mb-2">Tổng tin nhắn</p>
              <p class="text-4xl font-extrabold text-slate-200">{{ stats.totalMessages.toLocaleString() }}</p>
              <p class="text-xs text-slate-500 mt-1">toàn bộ lịch sử</p>
            </div>

            <!-- AI messages -->
            <div class="bg-gradient-to-br from-purple-500/20 to-violet-600/10 border border-purple-500/30 rounded-2xl p-5 backdrop-blur-sm shadow-xl shadow-purple-500/10 hover:-translate-y-0.5 transition-transform">
              <div class="flex items-center justify-between mb-2">
                <p class="text-xs font-semibold text-purple-300 uppercase tracking-wider">@AI Requests</p>
                <span class="text-lg">🤖</span>
              </div>
              <p class="text-4xl font-extrabold text-white">{{ stats.totalAiMessages.toLocaleString() }}</p>
              <p class="text-xs text-purple-300 mt-1">lượt dùng trợ lý AI</p>
            </div>
          </div>
        </section>

        <!-- ── Section 3: Charts ─────────────────────────────────────── -->
        <section>
          <h2 class="text-xs font-bold uppercase tracking-widest text-slate-400 mb-4">Biểu đồ phân tích</h2>
          <div class="grid grid-cols-1 xl:grid-cols-2 gap-6">

            <!-- Message volume chart -->
            <div class="bg-white/5 border border-white/10 rounded-2xl backdrop-blur-sm shadow-xl p-6">
              <div class="mb-5">
                <h3 class="text-sm font-bold text-slate-200">Lưu lượng tin nhắn</h3>
                <p class="text-xs text-slate-500">30 ngày gần nhất · theo ngày</p>
              </div>
              <div v-if="stats.messageVolume.length > 0" class="h-56 relative">
                <canvas id="chart-messages" class="w-full h-full"></canvas>
              </div>
              <div v-else class="h-56 flex items-center justify-center">
                <p class="text-sm text-slate-500">Chưa có dữ liệu tin nhắn</p>
              </div>
            </div>

            <!-- User growth chart -->
            <div class="bg-white/5 border border-white/10 rounded-2xl backdrop-blur-sm shadow-xl p-6">
              <div class="mb-5">
                <h3 class="text-sm font-bold text-slate-200">Tăng trưởng người dùng</h3>
                <p class="text-xs text-slate-500">30 ngày gần nhất · mới / ngày + tích lũy</p>
              </div>
              <div v-if="stats.userGrowth.length > 0" class="h-56 relative">
                <canvas id="chart-users" class="w-full h-full"></canvas>
              </div>
              <div v-else class="h-56 flex items-center justify-center">
                <p class="text-sm text-slate-500">Chưa có dữ liệu đăng ký</p>
              </div>
            </div>
          </div>
        </section>

      </template>
    </div>
  </div>
</template>