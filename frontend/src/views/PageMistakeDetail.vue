<template>
  <div>
    <div class="flex justify-between mb-6 items-center">
      <h1 class="text-2xl font-bold cursor-pointer hover:text-primary transition-colors" @click="goBack">
        <i class="fas fa-arrow-left mr-2 text-gray-400"></i>
        {{ mistake?.examType?.replace('CET-6','').replace('CET-4','') || '阅读' }}错题详情
      </h1>
      <span class="text-gray-400 text-sm">记录时间 {{ formatDate(mistake?.lastErrorDate) }}</span>
    </div>

    <div v-if="mistake" class="space-y-6">
      <div class="bg-white rounded-3xl p-6 shadow-sm">
        <div class="flex flex-wrap gap-y-4">
          <div class="flex-1 min-w-[180px]">
          <p class="text-gray-400 text-sm">考试类型</p>
          <b class="text-lg mt-1 inline-block">{{ mistake.examType }}</b>
        </div>
        <div class="flex-1 min-w-[180px]">
          <p class="text-gray-400 text-sm">题型</p>
          <b class="text-lg mt-1 inline-block">{{ mistake.questionType }}</b>
        </div>
        <div class="flex-1 min-w-[180px]">
          <p class="text-gray-400 text-sm">错误次数</p>
          <b class="text-lg text-red-500 mt-1 inline-block">{{ mistake.errorCount }}次</b>
        </div>
        <div class="flex-1 min-w-[180px]">
          <p class="text-gray-400 text-sm">掌握程度</p>
          <b class="text-lg mt-1 inline-block tracking-wider">{{ mistake.masteryLevel }}</b>
        </div>
      </div>
    </div>

      <div class="grid grid-cols-2 gap-6">
        <section class="bg-white rounded-3xl p-6 shadow-sm">
          <div class="flex justify-between items-center">
            <h2 class="font-bold text-lg"><i class="fas fa-file-alt mr-2"></i>OCR识别原题</h2>
            <span class="text-xs bg-green-100 text-green-600 px-3 py-1 rounded-full">{{ mistake.ocrStatus }}</span>
          </div>

          <div class="mt-5 bg-gray-100 rounded-xl p-5">
            <div class="bg-white rounded-xl shadow-sm p-6 leading-8">
              <p class="font-medium">{{ mistake.passageTitle }}</p>
              <p class="mt-4 text-gray-700 whitespace-pre-line">{{ mistake.passageContent }}</p>
              <p class="mt-4 font-medium">{{ mistake.questionStem }}</p>
              <div class="mt-5 space-y-2 text-gray-700">
                <p v-for="(opt, i) in mistake.options" :key="i">{{ opt }}</p>
              </div>
            </div>
          </div>

          <div class="mt-5 flex gap-3 text-xs">
            <span class="bg-blue-50 text-blue-600 px-3 py-2 rounded-lg">
              <i class="fas fa-check-circle mr-1"></i>英文分句完成
            </span>
            <span class="bg-blue-50 text-blue-600 px-3 py-2 rounded-lg">
              <i class="fas fa-check-circle mr-1"></i>生词提取完成
            </span>
          </div>
        </section>

        <section class="bg-white rounded-3xl p-6 shadow-sm">
          <h2 class="font-bold text-lg"><i class="fas fa-robot mr-2"></i>AI错因分析</h2>

          <div class="mt-5 grid grid-cols-2 gap-4">
            <div class="bg-red-50 rounded-xl p-4">
              <p class="text-gray-400 text-sm">你的答案</p>
              <b class="text-red-500 text-3xl font-bold mt-1 inline-block">{{ mistake.userAnswer }}</b>
            </div>
            <div class="bg-green-50 rounded-xl p-4">
              <p class="text-gray-400 text-sm">正确答案</p>
              <b class="text-green-600 text-3xl font-bold mt-1 inline-block">{{ mistake.correctAnswer }}</b>
            </div>
          </div>

          <div class="mt-5 bg-red-50 rounded-xl p-5">
            <h3 class="font-bold text-red-500"><i class="fas fa-times-circle mr-2"></i>错误原因</h3>
            <p class="mt-3 leading-7">
              {{ mistake.errorReason }}：<b>{{ mistake.errorType }}</b>
              <br><br>
              你关注了：<span class="text-red-500 font-medium">{{ mistake.userFocus }}</span>
              <br>
              但是文章重点：<span class="text-green-600 font-medium">{{ mistake.passageFocus }}</span>
            </p>
          </div>

          <div class="mt-5 bg-blue-50 rounded-xl p-5">
            <h3 class="font-bold text-blue-600"><i class="fas fa-book-open mr-2"></i>长难句拆解</h3>
            <p class="mt-3 leading-7">
              <span class="font-medium">{{ mistake.longSentence }}</span><br>
              <span class="text-blue-500 text-sm">although：表示让步关系</span><br>
              核心：<b>{{ mistake.longSentenceCore }}</b>
            </p>
          </div>

          <div class="mt-5 bg-yellow-50 rounded-xl p-5">
            <h3 class="font-bold text-yellow-600"><i class="fas fa-book mr-2"></i>生词解析</h3>
            <div class="mt-3 space-y-2">
              <p v-for="(v, i) in mistake.vocabList" :key="i">
                <b>{{ v.word }}</b>
                <span class="text-gray-500 text-sm ml-2">{{ v.pos }} {{ v.meaning }}</span>
              </p>
            </div>
          </div>
        </section>
      </div>

      <div class="bg-white rounded-3xl p-6 shadow-sm">
        <h2 class="font-bold text-lg"><i class="fas fa-chart-bar mr-2"></i>我的四六级能力分析</h2>
        <div class="grid grid-cols-4 gap-6 mt-5">
          <div v-for="(a, i) in mistake.abilities" :key="i">
            <p class="text-gray-700 text-sm mb-2">{{ a.name }}</p>
            <div class="bg-gray-200 rounded-full h-3">
              <div class="bg-blue-600 h-3 rounded-full transition-all duration-700"
                   :style="{ width: a.score + '%' }"></div>
            </div>
            <p class="text-sm mt-2 text-gray-600 font-medium">{{ a.score }}%</p>
          </div>
        </div>
      </div>

      <div class="flex gap-4 items-center">
        <button class="bg-blue-600 hover:bg-blue-700 text-white px-10 py-4 rounded-xl font-medium transition-colors"
                @click="startRetry">
          开始同类题训练 <i class="fas fa-arrow-right ml-2"></i>
        </button>
        <button class="border border-gray-200 bg-white px-8 py-4 rounded-xl font-medium hover:border-primary hover:text-primary transition-colors"
                @click="goBack">
          返回错题本
        </button>
        <div v-if="loading" class="ml-4 text-gray-400 text-sm">
          <i class="fas fa-spinner fa-spin mr-1"></i>加载中...
        </div>
      </div>
    </div>

    <div v-else class="flex justify-center py-20 text-gray-400">
      <i class="fas fa-spinner fa-spin mr-3 text-primary text-2xl"></i>
      <span>正在加载错题详情...</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useAppStore } from '@/stores/app'
import { getMistakeDetail, retryMistake, type MistakeDetail, errorBookRouter } from '@/api/errorQuestion'

const appStore = useAppStore()

const loading = ref(false)
const mistake = ref<MistakeDetail | null>(null)

function goBack() {
  appStore.setCurrentPage('page3')
}

function startRetry() {
  if (mistake.value) errorBookRouter.currentMistakeId = mistake.value.mistakeId
  appStore.setCurrentPage('page10')
}

function formatDate(d?: string) {
  if (!d) return '2025.05.26'
  return d.replace(/-/g, '.')
}

onMounted(async () => {
  loading.value = true
  try {
    const id = errorBookRouter.currentMistakeId || 1
    const res = await getMistakeDetail(id)
    if (res.data) mistake.value = res.data
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
})
</script>
