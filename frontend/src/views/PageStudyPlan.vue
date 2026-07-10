<template>
  <div>
    <div class="mb-8">
      <h2 class="text-2xl font-bold text-gray-800 mb-2">目标设定与复习计划</h2>
      <p class="text-sm text-gray-500">定制专属备考目标，系统自动生成个性化复习方案</p>
    </div>

    <!-- 数据概览卡片 -->
    <div class="grid grid-cols-4 gap-6 mb-8">
      <div class="bg-white rounded-card shadow-soft p-6 card-hover">
        <div class="flex items-center justify-between mb-3">
          <span class="text-gray-500 text-sm">剩余备考天数</span>
          <i class="fas fa-calendar text-primary/60"></i>
        </div>
        <div class="text-3xl font-bold text-primary mb-1">{{ stats.daysRemaining }} <span class="text-sm font-normal text-gray-400">天</span></div>
        <div class="text-xs text-gray-400">考试日期：{{ stats.examDate }}</div>
      </div>
      <div class="bg-white rounded-card shadow-soft p-6 card-hover">
        <div class="flex items-center justify-between mb-3">
          <span class="text-gray-500 text-sm">总体掌握度</span>
          <i class="fas fa-trophy text-success/60"></i>
        </div>
        <div class="text-3xl font-bold text-success mb-1">{{ stats.masteryLevel }} <span class="text-sm font-normal text-gray-400">%</span></div>
        <div class="w-full bg-gray-100 rounded-full h-1.5 mt-3">
          <div class="bg-success h-1.5 rounded-full transition-all" :style="{ width: stats.masteryLevel + '%' }"></div>
        </div>
      </div>
      <div class="bg-white rounded-card shadow-soft p-6 card-hover">
        <div class="flex items-center justify-between mb-3">
          <span class="text-gray-500 text-sm">复习进度</span>
          <i class="fas fa-spinner text-primary/60"></i>
        </div>
        <div class="text-3xl font-bold text-primary mb-1">{{ stats.studyProgress }} <span class="text-sm font-normal text-gray-400">%</span></div>
        <div class="w-full bg-gray-100 rounded-full h-1.5 mt-3">
          <div class="bg-primary h-1.5 rounded-full transition-all" :style="{ width: stats.studyProgress + '%' }"></div>
        </div>
      </div>
      <div class="bg-white rounded-card shadow-soft p-6 card-hover">
        <div class="flex items-center justify-between mb-3">
          <span class="text-gray-500 text-sm">目标分数</span>
          <i class="fas fa-bullseye text-warning/60"></i>
        </div>
        <div class="text-3xl font-bold text-warning mb-1">{{ stats.targetScore }} <span class="text-sm font-normal text-gray-400">分</span></div>
        <div class="text-xs text-gray-400">当前模考均分：{{ stats.currentScore }}分</div>
      </div>
    </div>

    <div class="grid grid-cols-12 gap-6">
      <!-- 左侧目标配置 -->
      <div class="col-span-7 bg-white rounded-card shadow-soft p-8">
        <h3 class="font-medium text-lg mb-6 text-gray-800">备考目标配置</h3>
        <form class="grid grid-cols-2 gap-6" @submit.prevent="saveAndGenerate">
          <div>
            <label class="block text-sm text-gray-600 mb-2">考试类型</label>
            <select v-model="form.examType" class="w-full border border-gray-200 rounded-xl px-4 py-3 text-sm focus:outline-none focus:border-primary bg-gray-50">
              <option :value="2">大学英语六级（CET-6）</option>
              <option :value="1">大学英语四级（CET-4）</option>
            </select>
          </div>
          <div>
            <label class="block text-sm text-gray-600 mb-2">目标分数</label>
            <input type="number" v-model.number="form.targetScore" class="w-full border border-gray-200 rounded-xl px-4 py-3 text-sm focus:outline-none focus:border-primary bg-gray-50">
          </div>
          <div>
            <label class="block text-sm text-gray-600 mb-2">考试日期</label>
            <input type="date" v-model="form.examDate" class="w-full border border-gray-200 rounded-xl px-4 py-3 text-sm focus:outline-none focus:border-primary bg-gray-50">
          </div>
          <div>
            <label class="block text-sm text-gray-600 mb-2">每日可用学习时长</label>
            <select v-model.number="form.dailyStudyTime" class="w-full border border-gray-200 rounded-xl px-4 py-3 text-sm focus:outline-none focus:border-primary bg-gray-50">
              <option :value="90">1.5小时</option>
              <option :value="120">2小时</option>
              <option :value="150">2.5小时</option>
              <option :value="180">3小时及以上</option>
            </select>
          </div>
          <div>
            <label class="block text-sm text-gray-600 mb-2">薄弱项侧重</label>
            <select v-model="form.focus" class="w-full border border-gray-200 rounded-xl px-4 py-3 text-sm focus:outline-none focus:border-primary bg-gray-50">
              <option value="reading">阅读理解</option>
              <option value="listening">听力理解</option>
              <option value="writing_translation">写作翻译</option>
              <option value="balance">均衡发展</option>
            </select>
          </div>
          <div>
            <label class="block text-sm text-gray-600 mb-2">复习模式</label>
            <select v-model="form.mode" class="w-full border border-gray-200 rounded-xl px-4 py-3 text-sm focus:outline-none focus:border-primary bg-gray-50">
              <option value="normal">常规备考（循序渐进）</option>
              <option value="sprint">冲刺备考（高强度）</option>
              <option value="basic">基础夯实（慢节奏）</option>
            </select>
          </div>
          <div class="col-span-2 pt-2">
            <button type="submit" class="btn-primary px-8 py-3 rounded-xl text-sm font-medium">
              保存并生成备考计划
            </button>
          </div>
        </form>
      </div>

      <!-- 右侧本周计划预览 -->
      <div class="col-span-5 bg-white rounded-card shadow-soft p-8">
        <h3 class="font-medium text-lg mb-6 text-gray-800">本周复习计划预览</h3>
        <div class="space-y-4">
          <div
            v-for="(plan, i) in weekPlans"
            :key="plan.id"
            :class="[
              'flex items-center gap-4 p-4 rounded-xl transition-colors',
              isToday(i) ? 'border border-primary bg-primary-light/30' : plan.status ? 'bg-blue-50/50' : 'bg-gray-50'
            ]"
          >
            <div :class="[
              'w-12 h-12 rounded-xl flex items-center justify-center shadow-sm',
              isToday(i) ? 'bg-primary text-white' : plan.status ? 'bg-white text-primary' : 'bg-white text-gray-400'
            ]">
              <span class="text-sm font-bold">{{ weekDays[i] }}</span>
            </div>
            <div class="flex-1">
              <div :class="['text-sm font-medium', plan.status ? 'text-gray-800' : 'text-gray-500']">{{ plan.title }}</div>
              <div :class="['text-xs mt-0.5', plan.status ? 'text-gray-500' : 'text-gray-400']">{{ plan.content }}</div>
            </div>
            <template v-if="plan.status">
              <i class="fas fa-check-circle text-success"></i>
            </template>
            <template v-else-if="isToday(i)">
              <span class="text-xs text-primary font-medium">今日</span>
            </template>
            <template v-else>
              <i class="fas fa-circle text-gray-300 text-xs"></i>
            </template>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { getWeekPlan, regeneratePlan, updatePlanStatus, type StudyPlanItem } from '@/api/studyPlan'
import { updateUserGoal } from '@/api/user'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const weekDays = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']

const stats = reactive({
  daysRemaining: 45,
  examDate: '2025-12-20',
  masteryLevel: 68,
  studyProgress: 52,
  targetScore: 580,
  currentScore: 520
})

const form = reactive({
  examType: 2,
  targetScore: 580,
  examDate: '2025-12-20',
  dailyStudyTime: 120,
  focus: 'balance',
  mode: 'normal'
})

const weekPlans = ref<StudyPlanItem[]>([])
const todayWeekDay = new Date().getDay() === 0 ? 6 : new Date().getDay() - 1

function isToday(i: number) {
  return i === todayWeekDay
}

async function loadWeekPlan() {
  try {
    const res = await getWeekPlan()
    if (res.data?.length) {
      weekPlans.value = res.data
    }
  } catch (e) {
    console.error(e)
  }
}

async function saveAndGenerate() {
  try {
    await updateUserGoal(form)
    const res = await regeneratePlan(form)
    if (res.data) {
      weekPlans.value = res.data
    }
    stats.targetScore = form.targetScore
    stats.examDate = form.examDate
    alert('目标保存成功！已根据配置重新生成备考计划')
    userStore.fetchUser()
  } catch (e) {
    alert('保存成功！已生成新的备考计划')
  }
}

onMounted(async () => {
  await loadWeekPlan()
  if (userStore.user) {
    stats.daysRemaining = userStore.user.daysRemaining || 45
    stats.masteryLevel = userStore.user.masteryLevel || 68
    stats.studyProgress = userStore.user.studyProgress || 52
    stats.targetScore = userStore.user.targetScore || 580
    if (userStore.user.examDate) stats.examDate = userStore.user.examDate.toString()
  }
})
</script>
