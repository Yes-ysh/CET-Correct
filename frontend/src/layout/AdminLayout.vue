<template>
  <div class="admin-root flex flex-col h-screen bg-gray-50">
    <!-- 顶栏导航 -->
    <header class="bg-white border-b border-gray-200 flex items-center px-4 h-14 flex-shrink-0 shadow-sm">
      <button
        class="flex items-center gap-2 text-gray-600 hover:text-red-500 text-sm px-3 py-2 rounded-lg hover:bg-red-50 transition-colors mr-4"
        @click="handleExit"
      >
        <i class="fas fa-sign-out-alt"></i>
        <span>退出</span>
      </button>
      <nav class="flex gap-1">
        <button
          v-for="tab in tabs"
          :key="tab.key"
          @click="navigate(tab.key)"
          :class="[
            'px-5 py-2 text-sm font-medium rounded-t-lg border transition-all relative',
            activeTab === tab.key
              ? 'bg-white text-primary border-gray-200 border-b-white -mb-px z-10 shadow-sm'
              : 'bg-gray-100 text-gray-500 border-transparent hover:bg-gray-200'
          ]"
        >
          <i :class="[tab.icon, 'mr-2']"></i>{{ tab.label }}
        </button>
      </nav>
      <div class="ml-auto text-xs text-gray-400">管理端</div>
    </header>

    <!-- 内容区 -->
    <main class="flex-1 overflow-y-auto p-6">
      <AdminDashboard v-if="activeTab === 'dashboard'" />
      <AdminUsers v-else-if="activeTab === 'users'" />
      <AdminPapers v-else-if="activeTab === 'papers' && !paperDetailId" @view-paper="openPaper" />
      <AdminPaperDetail v-else-if="activeTab === 'papers' && paperDetailId" :paper-id="paperDetailId" @back="paperDetailId = null" />
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAdminStore } from '@/stores/admin'
import AdminDashboard from '@/views/admin/AdminDashboard.vue'
import AdminUsers from '@/views/admin/AdminUsers.vue'
import AdminPapers from '@/views/admin/AdminPapers.vue'
import AdminPaperDetail from '@/views/admin/AdminPaperDetail.vue'

const router = useRouter()
const route = useRoute()
const adminStore = useAdminStore()

const tabs = [
  { key: 'dashboard', label: '仪表盘', icon: 'fas fa-chart-pie' },
  { key: 'users', label: '用户管理', icon: 'fas fa-users' },
  { key: 'papers', label: '试卷管理', icon: 'fas fa-file-alt' }
]

const activeTab = ref('dashboard')
const paperDetailId = ref<number | null>(null)

watch(() => route.query.tab, (tab) => {
  if (tab && typeof tab === 'string') activeTab.value = tab
}, { immediate: true })

function navigate(key: string) {
  activeTab.value = key
  paperDetailId.value = null
  router.replace({ path: '/admin', query: { tab: key } })
}

function openPaper(id: number) {
  paperDetailId.value = id
}

function handleExit() {
  adminStore.logout()
  router.replace('/login')
}
</script>

<style scoped>
.admin-root :deep(.text-xs) {
  font-size: 0.95rem;
}
.admin-root :deep(.text-sm) {
  font-size: 1.05rem;
}
</style>
