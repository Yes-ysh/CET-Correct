<template>
  <div>
    <div class="flex justify-between mb-6 items-center">
      <h1 class="text-2xl font-bold cursor-pointer hover:text-primary transition-colors" @click="goBack">
        <i class="fas fa-arrow-left mr-2 text-gray-400"></i>
        {{ (mistake?.questionType || mistake?.examType || '阅读') + '错题详情' }}
      </h1>
      <span class="text-gray-400 text-sm">记录时间 {{ formatDate(mistake?.lastErrorDate) }}</span>
    </div>

    <div v-if="mistake" class="space-y-6">
      <!-- 顶部：考试类型 / 题型 / 错误次数 （无掌握程度） -->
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
        </div>
      </div>

      <!-- 中部：OCR识别原题 / AI错因分析 两列 -->
      <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <!-- OCR 识别原题（与错题匹配，不再写死） -->
        <section class="bg-white rounded-3xl p-6 shadow-sm">
          <div class="flex justify-between items-center">
            <h2 class="font-bold text-lg"><i class="fas fa-file-alt mr-2"></i>OCR识别原题</h2>
            <span class="text-xs px-3 py-1 rounded-full" :class="mistake.ocrStatus === '识别完成' ? 'bg-green-100 text-green-600':'bg-amber-100 text-amber-600'">{{ mistake.ocrStatus }}</span>
          </div>

          <div class="mt-5 bg-gray-100 rounded-xl p-5">
            <div class="bg-white rounded-xl shadow-sm p-6 leading-8 min-h-[180px]">
              <p v-if="mistake.passageTitle" class="font-medium text-primary">{{ mistake.passageTitle }}</p>
              <p v-if="mistake.passageContent" class="mt-4 text-gray-700 whitespace-pre-line correct-content">{{ mistake.passageContent }}</p>
              <p v-if="mistake.questionStem" class="mt-4 font-medium text-gray-800">{{ mistake.questionStem }}</p>
              <div v-if="mistake.options && mistake.options.length" class="mt-5 space-y-2 text-gray-700">
                <p v-for="(opt, i) in mistake.options" :key="i">{{ opt }}</p>
              </div>
              <p v-if="!mistake.options?.length && (!mistake.passageContent || !mistake.questionStem)" class="mt-3 text-gray-400">
                （题库信息缺失，question_id={{ mistake.questionId }}）
              </p>
            </div>
          </div>

          <div class="mt-5 flex gap-3 text-xs flex-wrap">
            <span class="bg-blue-50 text-blue-600 px-3 py-2 rounded-lg">
              <i class="fas fa-bookmark mr-1"></i>题目来源：{{ mistake.source }}
            </span>
            <span class="bg-blue-50 text-blue-600 px-3 py-2 rounded-lg">
              <i class="fas fa-calendar-day mr-1"></i>最近做错：{{ mistake.lastErrorDate }}
            </span>
            <span class="bg-blue-50 text-blue-600 px-3 py-2 rounded-lg">
              <i class="fas fa-hashtag mr-1"></i>错题ID：{{ mistake.mistakeId }}
            </span>
          </div>
        </section>

        <!-- AI 错因分析（接后台 AiChatService.analyzeMistake 返回真实内容） -->
        <section class="bg-white rounded-3xl p-6 shadow-sm">
          <h2 class="font-bold text-lg"><i class="fas fa-robot mr-2"></i>AI错因分析</h2>

          <div class="mt-5 grid grid-cols-2 gap-4">
            <div class="bg-red-50 rounded-xl p-4">
              <p class="text-gray-400 text-sm">你的答案</p>
              <b class="text-red-500 text-2xl font-bold mt-1 inline-block break-all leading-tight">{{ mistake.userAnswer }}</b>
            </div>
            <div class="bg-green-50 rounded-xl p-4">
              <p class="text-gray-400 text-sm">正确答案</p>
              <b class="text-green-600 text-2xl font-bold mt-1 inline-block break-all leading-tight">{{ mistake.correctAnswer }}</b>
            </div>
          </div>

          <div class="mt-5 bg-red-50 rounded-xl p-5">
            <h3 class="font-bold text-red-500"><i class="fas fa-times-circle mr-2"></i>错误原因 · {{ mistake.errorType }}</h3>
            <p class="mt-3 leading-7 whitespace-pre-line text-gray-800">
              {{ mistake.errorReason }}
              <template v-if="mistake.userFocus || mistake.passageFocus">
                <br><br>
                你关注了：<span class="text-red-500 font-medium">{{ mistake.userFocus || '(未作答)' }}</span>
                <br>
                题目重点：<span class="text-green-600 font-medium">{{ mistake.passageFocus || '(无)' }}</span>
              </template>
            </p>
          </div>

          <div class="mt-5 bg-blue-50 rounded-xl p-5">
            <h3 class="font-bold text-blue-600"><i class="fas fa-book-open mr-2"></i>长难句拆解</h3>
            <p class="mt-3 leading-7 whitespace-pre-line">
              <span class="font-medium text-gray-800">{{ mistake.longSentence }}</span><br>
              <span class="text-blue-500 text-sm">{{ mistake.longSentenceAnalysis }}</span><br>
              句子核心：<b>{{ mistake.longSentenceCore }}</b>
            </p>
          </div>

          <div class="mt-5 bg-yellow-50 rounded-xl p-5">
            <h3 class="font-bold text-yellow-600"><i class="fas fa-book mr-2"></i>生词解析</h3>
            <div class="mt-3 space-y-2">
              <p v-for="(v, i) in mistake.vocabList" :key="i">
                <b>{{ v.word }}</b>
                <span class="text-gray-500 text-sm ml-2">{{ v.pos }} {{ v.meaning }}</span>
              </p>
              <div v-if="!mistake.vocabList?.length" class="text-gray-400 text-sm">
                本题未抽取到生词，建议把作答时不认识的词手动加入个人词本。
              </div>
            </div>
          </div>
        </section>
      </div>

      <!-- 底部操作（能力分析卡片已删除） -->
      <div class="flex gap-4 items-center flex-wrap">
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
