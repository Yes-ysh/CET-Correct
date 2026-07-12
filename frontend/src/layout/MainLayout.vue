<template>
  <div class="flex flex-col h-full">
    <!-- 顶部渐变通栏 -->
    <header class="gradient-header h-16 flex items-center justify-between px-6 text-white flex-shrink-0">
      <div class="flex items-center gap-2">
        <i class="fas fa-graduation-cap text-xl"></i>
        <span class="text-xl font-bold">{{ appStore.getPageTitle(appStore.currentPage) }}</span>
      </div>
      <div class="flex items-center gap-6">
        <div class="text-sm">
          今日学习进度 <span class="font-bold ml-1">{{ dashboardData.todayProgress }}%</span>
        </div>
        <!-- 右上角头像悬浮菜单 -->
        <div class="relative group">
          <div class="flex items-center gap-2 cursor-pointer">
            <span class="text-sm">剩余备考天数 {{ dashboardData.daysRemaining }}</span>
            <img :src="userStore.user?.avatar || 'https://picsum.photos/id/64/36/36'" alt="用户头像" class="w-9 h-9 rounded-full border-2 border-white/30 object-cover">
            <i class="fas fa-angle-down text-xs text-white/80"></i>
          </div>
          <!-- 下拉菜单 -->
          <div class="absolute right-0 top-full mt-2 w-52 bg-white rounded-xl shadow-dropdown py-2 hidden group-hover:block z-50 text-gray-700">
            <a href="#" @click.prevent="navigateTo('page9')" class="flex items-center gap-3 px-4 py-2.5 text-sm hover:bg-blue-50 hover:text-primary transition-colors">
              <i class="fas fa-user w-4 text-center"></i>
              <span>个人中心</span>
            </a>
            <a href="#" class="flex items-center gap-3 px-4 py-2.5 text-sm hover:bg-blue-50 hover:text-primary transition-colors">
              <i class="fas fa-shield-alt w-4 text-center"></i>
              <span>账号登录管理</span>
            </a>
            <a href="#" class="flex items-center gap-3 px-4 py-2.5 text-sm hover:bg-blue-50 hover:text-primary transition-colors">
              <i class="fas fa-cogs w-4 text-center"></i>
              <span>软件版本管理</span>
            </a>
            <a href="#" @click.prevent="navigateTo('page9')" class="flex items-center gap-3 px-4 py-2.5 text-sm hover:bg-blue-50 hover:text-primary transition-colors">
              <i class="fas fa-paint-brush w-4 text-center"></i>
              <span>设计规范</span>
            </a>
            <div class="border-t border-gray-100 my-1"></div>
            <a href="#" @click.prevent="handleLogout" class="flex items-center gap-3 px-4 py-2.5 text-sm text-gray-500 hover:bg-gray-50 transition-colors">
              <i class="fas fa-sign-out-alt w-4 text-center"></i>
              <span>退出登录</span>
            </a>
          </div>
        </div>
      </div>
    </header>

    <div class="flex flex-1 overflow-hidden">
      <!-- 左侧固定侧边导航 -->
      <aside class="w-56 bg-white p-4 flex flex-col border-r border-gray-100">
        <nav class="flex-1 space-y-2">
          <a
            v-for="item in menuItems"
            :key="item.page"
            href="#"
            @click.prevent="navigateTo(item.page)"
            :class="[
              'sidebar-item flex items-center gap-3 px-4 py-3 text-sm transition-colors rounded-btn',
              appStore.currentPage === item.page
                ? 'sidebar-item-active'
                : 'text-gray-600 hover:bg-blue-50'
            ]"
          >
            <i :class="[item.icon, 'w-5 text-center']"></i>
            <span>{{ item.label }}</span>
          </a>
        </nav>

        <!-- 底部用户信息 -->
        <div class="pt-4 border-t border-gray-100">
          <div class="flex items-center gap-3 px-2">
            <img :src="userStore.user?.avatar || 'https://picsum.photos/id/64/40/40'" alt="用户头像" class="w-10 h-10 rounded-full object-cover">
            <div class="flex-1 min-w-0">
              <div class="text-sm font-medium truncate">{{ userStore.user?.nickname || '同学小王' }}</div>
              <div class="text-xs text-gray-400 truncate">六级备考中</div>
            </div>
          </div>
        </div>
      </aside>

      <!-- 右侧主内容区 -->
      <main class="flex-1 overflow-y-auto p-6">
        <PageHomework v-if="appStore.currentPage === 'page1'" @navigate="navigateTo" :dashboard="dashboardData" />
        <PageCorrection v-else-if="appStore.currentPage === 'page2'" />
        <PageErrorBook v-else-if="appStore.currentPage === 'page3'" />
        <PageStudyPlan v-else-if="appStore.currentPage === 'page4'" />
        <PageLibrary v-else-if="appStore.currentPage === 'page5'" />
        <PageAiChat v-else-if="appStore.currentPage === 'page6'" />
        <PageCorrectionResult v-else-if="appStore.currentPage === 'page7'" />
        <PageMistakeDetail v-else-if="appStore.currentPage === 'page8'" />
        <PageMistakeRetry v-else-if="appStore.currentPage === 'page10'" />
        <PageDesign v-else-if="appStore.currentPage === 'page9'" />
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useAppStore } from '@/stores/app'
import { useUserStore } from '@/stores/user'
import { getUserDashboard, type DashboardData } from '@/api/user'

const router = useRouter()
const userStore = useUserStore()
const appStore = useAppStore()
import PageHomework from '@/views/PageHomework.vue'
import PageCorrection from '@/views/PageCorrection.vue'
import PageErrorBook from '@/views/PageErrorBook.vue'
import PageStudyPlan from '@/views/PageStudyPlan.vue'
import PageLibrary from '@/views/PageLibrary.vue'
import PageAiChat from '@/views/PageAiChat.vue'
import PageCorrectionResult from '@/views/PageCorrectionResult.vue'
import PageMistakeDetail from '@/views/PageMistakeDetail.vue'
import PageMistakeRetry from '@/views/PageMistakeRetry.vue'
import PageDesign from '@/views/PageDesign.vue'

const menuItems = [
  { page: 'page1', label: '拍照作业台', icon: 'fas fa-home' },
  { page: 'page2', label: '智能批改', icon: 'fas fa-edit' },
  { page: 'page3', label: '错题本', icon: 'fas fa-book' },
  { page: 'page4', label: '目标设定与复习计划', icon: 'fas fa-flag' },
  { page: 'page5', label: '我的题库', icon: 'fas fa-database' },
  { page: 'page6', label: 'AI助教', icon: 'fas fa-comments' }
]

const dashboardData = reactive<DashboardData>({
  user: {} as any,
  todayProgress: 72,
  daysRemaining: 45,
  latestCorrection: {
    score: 86,
    correctRate: 72,
    correct: 18,
    wrong: 3
  }
})

function navigateTo(page: string) {
  appStore.setCurrentPage(page)
}

async function handleLogout() {
  if (!confirm('确定要退出登录吗？')) return
  await userStore.logout()
  router.replace('/login')
}

onMounted(async () => {
  try {
    const res = await getUserDashboard()
    if (res.data) {
      Object.assign(dashboardData, res.data)
    }
  } catch (e) {
    console.error('Failed to load dashboard:', e)
  }
})
</script>
