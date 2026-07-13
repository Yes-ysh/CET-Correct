<template>
  <div>
    <div class="mb-6 flex items-center justify-between">
      <h2 class="text-xl font-bold text-gray-800">智能批改</h2>
      <div class="flex gap-3">
        <button class="border border-gray-200 bg-white px-5 py-2.5 rounded-xl text-sm hover:border-primary hover:text-primary transition-colors" @click="showHistory = true">
          <i class="fas fa-history mr-1"></i>批改历史
        </button>
      </div>
    </div>

    <!-- 批改类型切换 -->
    <div class="bg-white rounded-card shadow-soft p-2 mb-6 inline-flex">
      <button
        v-for="t in correctionTypes"
        :key="t.type"
        @click="switchCorrectionType(t.type)"
        :class="[
          'px-6 py-2 rounded-xl text-sm font-medium transition-colors',
          currentType === t.type ? 'tab-active' : 'text-gray-500 hover:text-gray-700'
        ]"
      >{{ t.label }}</button>
    </div>

    <div class="grid grid-cols-12 gap-6">
      <!-- 左侧输入区 / 识别题目卡片区 -->
      <div class="col-span-8 space-y-6">
        <!-- 未批改：拍照上传 / 手动输入 + 开始智能批改按钮 -->
        <div v-if="!correctionDone" class="bg-white rounded-card shadow-soft p-6">
          <div v-if="currentType !== 'paper'" class="flex border-b border-gray-100 pb-4 mb-6">
            <button
              v-for="m in inputModes"
              :key="m.mode"
              @click="inputMode = m.mode"
              :class="[
                'px-5 py-2 rounded-xl text-sm font-medium mr-2 transition-colors',
                inputMode === m.mode ? 'tab-active' : 'text-gray-500 hover:text-gray-700'
              ]"
            >
              <i :class="m.icon" class="mr-1"></i>{{ m.label }}
            </button>
          </div>

          <!-- 拍照上传模式 -->
          <div v-show="currentType === 'paper' || inputMode === 'photo'">
            <div class="border-2 border-dashed border-gray-200 rounded-2xl p-12 text-center bg-gray-50/30 hover:border-primary hover:bg-primary-light/20 transition-colors cursor-pointer" @click="photoInput?.click()">
              <div class="w-16 h-16 bg-primary-light rounded-full flex items-center justify-center mx-auto mb-4">
                <i class="fas fa-cloud-upload-alt text-3xl text-primary"></i>
              </div>
              <div class="text-base font-medium text-gray-800 mb-2">
                {{ currentType === 'paper' ? '上传试卷图片，一键智能批改' : '点击或拖拽上传图片' }}
              </div>
              <div class="text-sm text-gray-500 mb-4">
                {{ currentType === 'paper' ? '支持整卷多图上传，系统将自动识别题号并匹配答案' : '支持 JPG/PNG 格式，单张不超过 10MB' }}
              </div>
              <div class="flex justify-center gap-4">
                <button class="btn-primary px-6 py-2 rounded-xl text-sm" @click.stop="photoInput?.click()">
                  <i class="fas fa-camera mr-1"></i>{{ currentType === 'paper' ? '拍照上传试卷' : '拍照上传' }}
                </button>
                <button class="border border-gray-200 bg-white px-6 py-2 rounded-xl text-sm text-gray-600 hover:border-primary hover:text-primary transition-colors" @click.stop="photoInput?.click()">
                  <i class="fas fa-image mr-1"></i>选择本地图片
                </button>
              </div>
              <div class="mt-6 text-xs text-gray-400">
                {{ currentType === 'paper'
                  ? '提示：拍摄时保持试卷平铺、光线充足、四角完整，自动识别效果更佳；支持一次上传多张试卷图'
                  : '提示：保持拍摄光线充足、文字清晰，效果更佳' }}
              </div>
            </div>
            <input
              type="file"
              accept="image/*"
              ref="photoInput"
              style="display:none"
              :multiple="currentType === 'paper'"
              @change="onPhotoUpload"
            />

            <!-- 已上传预览 -->
            <div v-if="uploadedImages.length" class="mt-6">
              <div class="text-sm text-gray-600 mb-3 font-medium">
                已上传图片（{{ uploadedImages.length }}张）
              </div>
              <div class="flex gap-4 flex-wrap">
                <div v-for="(img, i) in uploadedImages" :key="i" class="relative w-28 h-20 rounded-xl overflow-hidden border border-gray-200">
                  <img :src="img" class="w-full h-full object-cover">
                  <div class="absolute top-1 right-1 w-5 h-5 bg-black/50 rounded-full flex items-center justify-center text-white text-xs cursor-pointer hover:bg-black/70" @click="removeImage(i)">
                    <i class="fas fa-times"></i>
                  </div>
                </div>
                <div v-if="currentType === 'paper'" class="w-28 h-20 rounded-xl border border-dashed border-gray-200 flex items-center justify-center text-gray-400 cursor-pointer hover:border-primary hover:text-primary transition-colors" @click="photoInput?.click()">
                  <i class="fas fa-plus"></i>
                </div>
              </div>
            </div>
          </div>

          <!-- 手动输入模式 -->
          <div v-show="currentType !== 'paper' && inputMode === 'manual'">
            <div class="mb-3 flex items-center justify-between">
              <label class="text-sm text-gray-600 font-medium">请输入待批改内容</label>
              <span class="text-xs text-gray-400">{{ manualContent.length }} / 500 词</span>
            </div>
            <textarea
              v-model="manualContent"
              class="w-full h-64 border border-gray-200 rounded-2xl p-5 text-sm leading-relaxed focus:outline-none focus:border-primary bg-gray-50/30 resize-none"
              :placeholder="currentType === 'essay' ? '请粘贴或输入英文作文内容...' : '请粘贴或输入中文翻译原文...'"
            ></textarea>
            <div class="mt-3 flex items-center justify-between">
              <div class="flex gap-3">
                <button class="text-xs text-gray-500 hover:text-primary" @click="pasteContent">
                  <i class="fas fa-clipboard mr-1"></i>粘贴文本
                </button>
                <button class="text-xs text-gray-500 hover:text-primary" @click="manualContent = ''">
                  <i class="fas fa-trash-alt mr-1"></i>清空
                </button>
              </div>
              <div class="text-xs text-gray-400">支持直接粘贴 Word / PDF 文本</div>
            </div>
          </div>

          <!-- 批改按钮 -->
          <div class="mt-8 pt-6 border-t border-gray-100 flex justify-end">
            <button
              class="btn-primary px-8 py-3 rounded-xl text-sm font-medium"
              @click="startCorrect"
              :disabled="isCorrecting || progressVisible"
            >
              <i v-if="isCorrecting" class="fas fa-spinner fa-spin mr-1"></i>
              <template v-else-if="currentType === 'paper'">
                <i class="fas fa-magic mr-1"></i>
              </template>
              {{
                isCorrecting ? '批改中...' :
                currentType === 'paper' ? '开始拍照批改' :
                '开始智能批改'
              }}
            </button>
          </div>
        </div>

        <!-- 批改完成：识别到的题目卡片列表（替代原本拍照上传卡片） -->
        <template v-else>
          <div class="bg-white rounded-card shadow-soft p-6 mb-4">
            <div class="flex items-center justify-between flex-wrap gap-4">
              <div>
                <h3 class="text-xl font-bold text-gray-800">
                  <i class="fas fa-magic text-primary mr-2"></i>识别结果 · 共 {{ recognizedItems.length }} 条
                </h3>
                <p class="text-sm text-gray-500 mt-1">
                  {{ currentType === 'paper' ? '以下为 OCR 识别并解析出的题目，按 1、2、3… 顺序排列'
                     : currentType === 'essay' ? '以下为作文批改系统按段落识别与解析出的内容，每段 1 张卡片'
                     : '以下为翻译批改系统识别出的原文与译文（各 1 张卡片）' }}
                </p>
              </div>
              <div class="flex gap-3">
                <button class="border border-gray-200 bg-white px-5 py-2.5 rounded-xl text-sm hover:border-primary hover:text-primary transition-colors" @click="resetToInput">
                  <i class="fas fa-redo mr-1"></i>重新批改
                </button>
                <button
                  v-if="currentType === 'paper'"
                  class="btn-primary px-5 py-2.5 rounded-xl text-sm"
                  @click="jumpToDetail"
                >
                  <i class="fas fa-eye mr-1"></i>查看批改详情
                </button>
              </div>
            </div>
          </div>

          <!-- 识别题目卡片 -->
          <div class="space-y-4">
            <div
              v-for="item in recognizedItems"
              :key="item.id"
              class="bg-white rounded-card shadow-soft p-5 card-hover cursor-pointer transition-all"
              :class="selectedRecognizedId === item.id ? 'ring-2 ring-primary ring-offset-2' : ''"
              @click="selectedRecognizedId = item.id"
            >
              <div class="flex items-start gap-4">
                <!-- 序号圆形徽章 1、2、3... -->
                <div class="w-10 h-10 rounded-full bg-primary text-white flex items-center justify-center flex-shrink-0 font-bold shadow-sm">
                  {{ item.no }}
                </div>

                <div class="flex-1 min-w-0">
                  <!-- 标题 + 得分徽章 -->
                  <div class="flex items-start justify-between gap-4 flex-wrap mb-2">
                    <div>
                      <div class="font-bold text-gray-800 text-lg truncate">{{ item.title }}</div>
                      <div v-if="item.category" class="text-xs text-primary mt-0.5">
                        <i class="fas fa-tag mr-1"></i>{{ item.category }}
                      </div>
                    </div>
                    <div v-if="item.score !== undefined" class="flex items-center gap-2 flex-shrink-0">
                      <div class="w-24 bg-gray-100 rounded-full h-2 mt-1.5 mr-2 overflow-hidden">
                        <div
                          :class="item.score >= 80 ? 'bg-green-500' : item.score >= 60 ? 'bg-yellow-500' : 'bg-red-500'"
                          class="h-2 rounded-full"
                          :style="{ width: item.score + '%' }"
                        ></div>
                      </div>
                      <span
                        :class="item.score >= 80 ? 'bg-green-100 text-green-600'
                              : item.score >= 60 ? 'bg-yellow-100 text-yellow-700'
                              : 'bg-red-100 text-red-600'"
                        class="px-3 py-0.5 rounded-full text-xs font-bold min-w-[72px] text-center"
                      >{{ item.score }}%</span>
                    </div>
                  </div>

                  <!-- 题目/内容区 -->
                  <div class="text-sm text-gray-700 leading-loose bg-gray-50/50 border border-gray-100 rounded-2xl p-5 correct-content" v-html="item.content"></div>

                  <!-- 错误标注 -->
                  <div v-if="item.errors && item.errors.length" class="mt-4">
                    <div class="text-xs text-gray-500 mb-2 font-medium">
                      <i class="fas fa-exclamation-triangle text-warning mr-1"></i>标注错误（{{ item.errors.length }} 处）
                    </div>
                    <div class="flex flex-wrap gap-2">
                      <span
                        v-for="(e, i) in item.errors"
                        :key="i"
                        class="px-3 py-1.5 bg-red-50 text-red-600 text-xs rounded-xl border border-red-100"
                      >
                        <span class="line-through mr-1 text-red-400">{{ e.original }}</span>
                        <i class="fas fa-long-arrow-alt-right mx-1 text-red-400"></i>
                        <span class="font-bold text-green-600 mr-1">{{ e.corrected }}</span>
                        <span class="text-red-400 ml-1">· {{ e.tag }}</span>
                      </span>
                    </div>
                  </div>

                  <!-- 单题评语 -->
                  <div v-if="item.comment" class="mt-4 text-xs text-gray-600 bg-blue-50 rounded-xl p-4 border border-blue-100 leading-relaxed">
                    <i class="fas fa-comment-dots mr-1 text-primary"></i>{{ item.comment }}
                  </div>
                </div>
              </div>
            </div>
            <div v-if="recognizedItems.length === 0" class="bg-white rounded-card shadow-soft p-12 text-center text-gray-400">
              <i class="fas fa-inbox text-5xl mb-3 text-gray-300"></i>
              <div class="font-medium">暂无识别结果</div>
            </div>
          </div>
        </template>

        <!-- 批改结果：原文标注（仅批改完成时展开，作为细节补充） -->
        <div v-if="correctionResult && correctionDone" class="bg-white rounded-card shadow-soft p-6">
          <div class="flex items-center justify-between mb-6">
            <h3 class="font-medium text-lg">批改原文 · 2024年12月六级真题</h3>
            <div class="flex gap-3">
              <button class="text-sm text-gray-500 hover:text-primary px-4 py-2 border border-gray-200 rounded-xl" @click="resetToInput">
                <i class="fas fa-redo mr-1"></i>重新批改
              </button>
              <button class="btn-primary px-4 py-2 text-sm rounded-xl" @click="saveToErrorBook">
                <i class="fas fa-bookmark mr-1"></i>已存入错题本
              </button>
            </div>
          </div>

          <!-- 作文模式内容 -->
          <div v-show="currentType === 'essay'" class="correct-content">
            <div class="border border-gray-100 rounded-2xl p-8 bg-gray-50/50 font-sans text-sm leading-loose">
              <p v-for="(p, i) in essayParagraphs" :key="i" class="mb-4" v-html="p"></p>
            </div>
          </div>

          <!-- 翻译模式内容 -->
          <div v-show="currentType === 'translation'" class="correct-content">
            <div class="space-y-6">
              <div>
                <div class="text-sm text-gray-500 mb-2 font-medium">原文</div>
                <div class="border border-gray-100 rounded-2xl p-6 bg-gray-50/50 text-sm leading-loose text-gray-700" v-html="translationSourceText"></div>
              </div>
              <div>
                <div class="text-sm text-gray-500 mb-2 font-medium">用户译文</div>
                <div class="border border-gray-100 rounded-2xl p-6 bg-gray-50/50 text-sm leading-loose" v-html="translationContent"></div>
              </div>
            </div>
          </div>

          <div class="mt-6 pt-6 border-t border-gray-100">
            <div class="text-sm text-gray-600 mb-3 font-medium">错误类型标注</div>
            <div class="flex flex-wrap gap-2">
              <span
                v-for="tag in errorTags"
                :key="tag"
                @click="toggleTag(tag)"
                :class="[
                  'px-4 py-1.5 text-xs rounded-full cursor-pointer transition-colors',
                  activeTags.includes(tag) ? 'bg-primary-light text-primary' : 'bg-gray-100 text-gray-500 hover:bg-primary-light hover:text-primary'
                ]"
              >{{ tag }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧评分区域 -->
      <div class="col-span-4 space-y-6">
        <div class="bg-white rounded-card shadow-soft p-6 text-center">
          <div class="text-5xl font-bold text-primary mb-2">
            <span v-show="currentType === 'essay'">{{ essayScore }}</span>
            <span v-show="currentType === 'translation'">{{ translationScore }}</span>
          </div>
          <div class="text-sm text-gray-400 mb-6">总分评级：{{ level }}</div>

          <!-- 作文评分维度 -->
          <div v-show="currentType === 'essay'" class="space-y-5">
            <div v-for="(d, i) in essayDims" :key="i">
              <div class="flex justify-between text-sm mb-2">
                <span>{{ d.label }}</span>
                <span :class="d.score >= 70 ? 'text-primary' : 'text-warning'" class="font-medium">{{ d.score }}%</span>
              </div>
              <div class="w-full bg-gray-100 rounded-full h-2">
                <div :class="d.score >= 70 ? 'bg-primary' : 'bg-warning'" class="h-2 rounded-full transition-all duration-500" :style="{ width: d.score + '%' }"></div>
              </div>
            </div>
          </div>

          <!-- 翻译评分维度 -->
          <div v-show="currentType === 'translation'" class="space-y-5">
            <div v-for="(d, i) in translationDims" :key="i">
              <div class="flex justify-between text-sm mb-2">
                <span>{{ d.label }}</span>
                <span :class="d.score >= 70 ? 'text-primary' : 'text-warning'" class="font-medium">{{ d.score }}%</span>
              </div>
              <div class="w-full bg-gray-100 rounded-full h-2">
                <div :class="d.score >= 70 ? 'bg-primary' : 'bg-warning'" class="h-2 rounded-full transition-all duration-500" :style="{ width: d.score + '%' }"></div>
              </div>
            </div>
          </div>
        </div>

        <div class="bg-white rounded-card shadow-soft p-6">
          <h4 class="font-medium mb-4">总评建议</h4>
          <ul class="text-sm text-gray-600 space-y-3">
            <li class="flex gap-3" v-for="(s, i) in suggestions" :key="i">
              <i :class="s.icon" :style="{ color: s.color }" class="mt-0.5"></i>
              <span>{{ s.text }}</span>
            </li>
          </ul>
        </div>

        <div class="bg-white rounded-card shadow-soft p-6">
          <h4 class="font-medium mb-4">推荐学习</h4>
          <div class="space-y-3">
            <div class="flex items-center gap-3 p-3 rounded-xl hover:bg-blue-50 cursor-pointer transition-colors">
              <div class="w-9 h-9 bg-primary-light rounded-lg flex items-center justify-center text-primary">
                <i class="fas fa-play-circle"></i>
              </div>
              <div class="flex-1">
                <div class="text-sm font-medium">高分句型精讲</div>
                <div class="text-xs text-gray-400">10 分钟 · 作文提分</div>
              </div>
            </div>
            <div class="flex items-center gap-3 p-3 rounded-xl hover:bg-blue-50 cursor-pointer transition-colors">
              <div class="w-9 h-9 bg-primary-light rounded-lg flex items-center justify-center text-primary">
                <i class="fas fa-file-alt"></i>
              </div>
              <div class="flex-1">
                <div class="text-sm font-medium">同类错题练习</div>
                <div class="text-xs text-gray-400">15 道专项训练</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 拍照批改三阶段进度条弹窗 -->
    <Teleport to="body">
      <div
        v-if="progressVisible"
        class="fixed inset-0 bg-black/50 backdrop-blur-sm flex items-center justify-center z-[9999]"
      >
        <div class="bg-white rounded-3xl shadow-2xl w-[480px] p-8 animate-[fadein_.2s]">
          <div class="text-center mb-6">
            <div class="w-20 h-20 mx-auto mb-5 relative">
              <svg class="w-full h-full -rotate-90">
                <circle cx="80" cy="80" r="70" stroke="#e5e7eb" stroke-width="10" fill="none"/>
                <circle
                  cx="80" cy="80" r="70" stroke="#2563eb" stroke-width="10"
                  stroke-linecap="round" fill="none"
                  :stroke-dasharray="progressCircum"
                  :stroke-dashoffset="progressOffset"
                  style="transition: stroke-dashoffset 0.35s ease;"/>
              </svg>
              <div class="absolute inset-0 flex items-center justify-center">
                <i :class="progressIcon" :style="{ color: progressIconColor }" class="text-3xl"></i>
              </div>
            </div>
            <h3 class="text-xl font-bold mb-1">{{ progressTitle }}</h3>
            <p class="text-sm text-gray-500">{{ progressHint }}</p>
          </div>

          <div class="space-y-4 mb-6">
            <div
              v-for="(s, i) in progressStages"
              :key="i"
              :class="[
                'flex items-center gap-4 p-3 rounded-xl transition-all',
                progressStage > i ? 'bg-green-50' : progressStage === i ? 'bg-blue-50' : 'bg-gray-50'
              ]"
            >
              <div
                :class="[
                  'w-10 h-10 rounded-full flex items-center justify-center flex-shrink-0 transition-all',
                  progressStage > i ? 'bg-green-500 text-white' :
                  progressStage === i ? 'bg-blue-600 text-white' :
                  'bg-gray-200 text-gray-500'
                ]"
              >
                <i v-if="progressStage > i" class="fas fa-check"></i>
                <i v-else :class="s.icon"></i>
              </div>
              <div class="flex-1 min-w-0">
                <div
                  :class="[
                    'font-medium',
                    progressStage > i ? 'text-green-600' :
                    progressStage === i ? 'text-blue-600' :
                    'text-gray-400'
                  ]"
                >{{ s.label }}</div>
                <div class="text-xs text-gray-400 mt-1 truncate">{{ s.hint }}</div>
              </div>
              <div
                v-if="progressStage === i"
                class="flex-shrink-0 ml-2"
              >
                <div class="w-36 bg-gray-200 rounded-full h-1.5 overflow-hidden">
                  <div
                    class="bg-blue-600 h-1.5 rounded-full animate-[pulse_1s_infinite]"
                    :style="{ width: stageProgress + '%', transition: 'width .3s' }"
                  ></div>
                </div>
                <div class="text-xs text-right text-gray-500 mt-1">{{ stageProgress }}%</div>
              </div>
            </div>
          </div>

          <div class="w-full bg-gray-100 rounded-full h-2 overflow-hidden">
            <div
              class="bg-blue-600 h-2 rounded-full"
              :style="{ width: overallProgress + '%', transition: 'width .3s' }"
            ></div>
          </div>
          <div class="flex justify-between text-xs text-gray-400 mt-2">
            <span>整体进度</span>
            <span class="font-medium text-blue-600">{{ overallProgress }}%</span>
          </div>
        </div>
      </div>
    </Teleport>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { useAppStore } from '@/stores/app'
import {
  correctEssay,
  correctTranslation,
  correctByPhoto,
  correctEssayByPhoto,
  correctTranslationByPhoto,
  type Correction,
  type CorrectionResult,
  type PhotoCorrectionResp
} from '@/api/correction'

const router = useRouter()
const appStore = useAppStore()

const showHistory = ref(false)
const currentType = ref<'essay' | 'translation' | 'paper'>('paper')
const inputMode = ref<'photo' | 'manual'>('photo')
const manualContent = ref('')
const uploadedImages = ref<string[]>([])
const uploadedFiles = ref<File[]>([])
const photoInput = ref<HTMLInputElement | null>(null)
const isCorrecting = ref(false)
const correctionResult = ref<Correction | null>(null)
const latestPaperResult = ref<CorrectionResult | null>(null)
const lastHandwriting = ref<PhotoCorrectionResp['handwriting']>(null)
const lastOcrText = ref('')

// ========== 识别结果卡片状态 ==========
const correctionDone = ref(false)
const selectedRecognizedId = ref<number | null>(null)
interface RecognizedError { tag: string; original: string; corrected: string }
interface RecognizedItem {
  id: number
  no: number
  type: 'essay-paragraph' | 'translation-source' | 'translation-target' | 'paper-question'
  title: string
  category?: string
  content: string
  errors?: RecognizedError[]
  score?: number
  comment?: string
}
const recognizedItems = ref<RecognizedItem[]>([])

function resetToInput() {
  correctionDone.value = false
  recognizedItems.value = []
  selectedRecognizedId.value = null
  correctionResult.value = null
  latestPaperResult.value = null
  lastHandwriting.value = null
  lastOcrText.value = ''
  essayParagraphs.value = defaultEssayParagraphs
  translationSourceText.value = defaultTranslationSource
  translationContent.value = defaultTranslationContent
  essayScore.value = '11/15'
  translationScore.value = '10/15'
  level.value = '良好'
  essayDims.value = [
    { label: '切题度', score: 85 }, { label: '篇章结构', score: 75 },
    { label: '语法正误', score: 65 }, { label: '词汇层级', score: 70 }
  ]
  translationDims.value = [
    { label: '准确度', score: 80 }, { label: '流畅度', score: 72 },
    { label: '词汇丰富度', score: 60 }, { label: '句式多样性', score: 68 }
  ]
}

function jumpToDetail() {
  if (latestPaperResult.value) appStore.setCurrentPage('page7')
  else toast('暂无批改详情，请先完成拍照批改')
}

const correctionTypes = [
  { type: 'paper' as const, label: '整卷拍照批改' },
  { type: 'essay' as const, label: '作文批改' },
  { type: 'translation' as const, label: '翻译批改' }
]

// ========== 拍照批改三阶段进度条 ==========
const progressVisible = ref(false)
const progressStage = ref(0) // 0:上传 1:OCR 2:AI批改
const stageProgress = ref(0)
const progressStages = [
  { label: '上传中', hint: '正在上传试卷图片到服务器...', icon: 'fas fa-cloud-upload-alt' },
  { label: 'OCR 识别中', hint: '正在识别文字与题号，提取选项内容...', icon: 'fas fa-eye' },
  { label: 'AI 批改中', hint: '智能匹配标准答案、判定扣分并生成解析...', icon: 'fas fa-brain' }
]
const progressCircum = 2 * Math.PI * 70

const overallProgress = computed(() => {
  if (!progressVisible.value) return 0
  const each = 100 / progressStages.length
  return Math.min(100, Math.round(progressStage.value * each + (stageProgress.value / 100) * each))
})
const progressOffset = computed(() => Math.round(progressCircum * (1 - overallProgress.value / 100)))
const progressIcon = computed(() =>
  progressStage.value >= progressStages.length ? 'fas fa-check' : progressStages[progressStage.value]?.icon || 'fas fa-cog'
)
const progressIconColor = computed(() =>
  progressStage.value >= progressStages.length ? '#10B981' : '#2563EB'
)
const progressTitle = computed(() =>
  progressStage.value >= progressStages.length ? '批改完成' : progressStages[progressStage.value]?.label || '处理中'
)
const progressHint = computed(() =>
  progressStage.value >= progressStages.length
    ? '已自动收录错题，正在跳转到批改详情页...'
    : progressStages[progressStage.value]?.hint || ''
)

let _progressTimer: number | null = null
function runStageTimer(targetStage: number, durationMs: number, done?: () => void) {
  const start = Date.now()
  if (_progressTimer) clearInterval(_progressTimer)
  _progressTimer = window.setInterval(() => {
    const ratio = Math.min(1, (Date.now() - start) / durationMs)
    stageProgress.value = Math.round(ratio * 100)
    if (ratio >= 1) {
      if (_progressTimer) { clearInterval(_progressTimer); _progressTimer = null }
      progressStage.value = targetStage + 1
      stageProgress.value = 0
      done && done()
    }
  }, 40)
}

function switchCorrectionType(t: 'essay' | 'translation' | 'paper') {
  currentType.value = t
  correctionResult.value = null
  uploadedImages.value = []
  uploadedFiles.value = []
  manualContent.value = ''
  correctionDone.value = false
  recognizedItems.value = []
  selectedRecognizedId.value = null
  latestPaperResult.value = null
  if (t === 'paper') inputMode.value = 'photo'
}
const inputModes = [
  { mode: 'photo' as const, label: '拍照上传', icon: 'fas fa-camera' },
  { mode: 'manual' as const, label: '手动输入', icon: 'fas fa-keyboard' }
]

const essayScore = ref('11/15')
const translationScore = ref('10/15')
const level = ref('良好')

const essayDims = ref([
  { label: '切题度', score: 85 },
  { label: '篇章结构', score: 75 },
  { label: '语法正误', score: 65 },
  { label: '词汇层级', score: 70 }
])

const translationDims = ref([
  { label: '准确度', score: 80 },
  { label: '流畅度', score: 72 },
  { label: '词汇丰富度', score: 60 },
  { label: '句式多样性', score: 68 }
])

const suggestions = ref([
  { icon: 'fas fa-check-circle', color: '#34D399', text: '整体切题，观点明确，三段式结构清晰' },
  { icon: 'fas fa-exclamation-circle', color: '#FF9A3C', text: '语法错误较多，注意主谓一致和固定搭配' },
  { icon: 'fas fa-lightbulb', color: '#2563EB', text: '建议增加高级词汇和复合句式，提升表达丰富度' }
])

const errorTags = ['语法错误', '拼写错误', '用词不当', '审题偏差', '粗心失误']
const activeTags = ref(['语法错误'])

const defaultEssayParagraphs = [
  `<span class="text-danger line-through">Nowadays</span><span class="text-success font-medium">Nowadays,</span> with the rapid development of digital technology, online learning has become more and more popular among college students.`,
  `From my perspective, online learning <span class="text-danger line-through">have</span><span class="text-success font-medium">has</span> both advantages and disadvantages. On the one hand, it is very convenient. We can study at any time and any place. We can also <span class="text-danger line-through">watch</span><span class="text-success font-medium">replay</span> the course if we don't understand.`,
  `On the other hand, online learning requires strong self-discipline. <span class="text-danger line-through">Many students can not</span><span class="text-success font-medium">Many students cannot</span> focus on study when there are many distractions at home.`,
  `<span class="text-danger line-through">In conclude</span><span class="text-success font-medium">In conclusion</span>, we should make good use of online learning and avoid its shortcomings.`
]
const defaultTranslationSource = '中国的茶文化源远流长，是中华民族传统文化的重要组成部分。茶叶不仅是一种健康饮品，更承载着深厚的历史底蕴与人文精神。从古至今，茶在中国人的日常生活中都扮演着不可或缺的角色。'
const defaultTranslationContent = `<span class="text-danger line-through">China tea culture</span><span class="text-success font-medium">Chinese tea culture</span> has a long history and is an important part of Chinese traditional culture. Tea is not only a healthy drink, but also <span class="text-danger line-through">has</span><span class="text-success font-medium">carries</span> deep historical and humanistic spirit. <span class="text-danger line-through">From old to now</span><span class="text-success font-medium">Since ancient times</span>, tea has played an indispensable role in Chinese people's daily life.`

const essayParagraphs = ref<string[]>(defaultEssayParagraphs.slice())
const translationSourceText = ref(defaultTranslationSource)
const translationContent = ref(defaultTranslationContent)

function toggleTag(tag: string) {
  const idx = activeTags.value.indexOf(tag)
  if (idx > -1) activeTags.value.splice(idx, 1)
  else activeTags.value.push(tag)
}

function onPhotoUpload(e: Event) {
  const inp = (e.target as HTMLInputElement)
  const files = inp.files
  if (!files || files.length === 0) return
  for (let i = 0; i < files.length; i++) {
    const f = files[i]
    uploadedFiles.value.push(f)
    const reader = new FileReader()
    reader.onload = () => uploadedImages.value.push(reader.result as string)
    reader.readAsDataURL(f)
  }
  nextTick(() => { if (inp) inp.value = '' })
}

function removeImage(i: number) {
  uploadedImages.value.splice(i, 1)
  uploadedFiles.value.splice(i, 1)
}

async function pasteContent() {
  try {
    const text = await navigator.clipboard.readText()
    manualContent.value = text
  } catch (e) {
    alert('请使用 Ctrl+V 粘贴')
  }
}

// ========== 识别题目卡片构建：替代原本拍照上传卡片 ==========
function extractCorrectionErrors(html: string): RecognizedError[] {
  const errors: RecognizedError[] = []
  const re = /<span class="text-danger line-through">([^<]*)<\/span><span class="text-success font-medium">([^<]*)<\/span>/g
  let m: RegExpExecArray | null
  while ((m = re.exec(html)) !== null) {
    errors.push({
      tag: errorTags[errors.length % errorTags.length],
      original: m[1].trim(),
      corrected: m[2].trim()
    })
  }
  return errors
}

function buildRecognizedItems() {
  const list: RecognizedItem[] = []
  if (currentType.value === 'essay') {
    essayParagraphs.value.forEach((html, i) => {
      const errs = extractCorrectionErrors(html)
      const dimScore = essayDims.value.length ? essayDims.value[i % essayDims.value.length].score : undefined
      const dimLabel = essayDims.value.length ? essayDims.value[i % essayDims.value.length].label : '段落批改'
      list.push({
        id: i + 1,
        no: i + 1,
        type: 'essay-paragraph',
        title: `第 ${i + 1} 段 · 作文内容批改`,
        category: `CET英语作文批改 · ${dimLabel}维度`,
        content: html,
        errors: errs,
        score: dimScore,
        comment: errs.length
          ? `本段落共识别出 ${errs.length} 处错误：${errs.slice(0, 3).map(e => e.original + '→' + e.corrected).join('、')}${errs.length > 3 ? '…' : ''}。建议重点检查${[...new Set(errs.map(e => e.tag))].slice(0, 2).join('、')}相关语法与拼写。`
          : '本段落语法正确、表达自然、衔接流畅，未发现需要修改的错误，继续保持。'
      })
    })
  } else if (currentType.value === 'translation') {
    const srcHtml = translationSourceText.value ? translationSourceText.value.replace(/\n/g, '<br>') : ''
    list.push({
      id: 1,
      no: 1,
      type: 'translation-source',
      title: '第 1 条 · 中文原文（手写OCR识别）',
      category: 'CET汉译英原文识别 · 拍照上传',
      content: srcHtml || '<span class="text-gray-400">（原文需结合译文手动核对，以下为手写识别文本）</span>',
      errors: [],
      score: 100,
      comment: lastHandwriting.value && lastHandwriting.value.fullText
        ? `共识别 ${lastHandwriting.value.wordsResultNum} 行手写文本${lastHandwriting.value.languageType ? '，识别语言：' + lastHandwriting.value.languageType : ''}。若原文与译文在同一页，请在上方批改卡片手动区分并修正。`
        : '原文识别正常，请结合译文核对语义一致性。'
    })
    const errs = extractCorrectionErrors(translationContent.value)
    const avgDim = translationDims.value.reduce((s, d) => s + d.score, 0) / Math.max(1, translationDims.value.length)
    list.push({
      id: 2,
      no: 2,
      type: 'translation-target',
      title: '第 2 条 · 用户英文译文（批改标注）',
      category: 'CET汉译英译文批改 · 术语搭配/表达流畅度',
      content: translationContent.value,
      errors: errs,
      score: Math.round(avgDim),
      comment: errs.length
        ? `共识别出 ${errs.length} 处翻译问题：核心术语搭配（${errs.map(e => e.corrected).join('、')}）需加强；固定表达、主谓一致要重点训练。`
        : '译文准确流畅、专业术语翻译全部正确、句式多样。'
    })
  } else if (currentType.value === 'paper' && latestPaperResult.value?.questions?.length) {
    latestPaperResult.value.questions.forEach((q, i) => {
      const statusText = q.status === 'correct' ? '回答正确' : q.status === 'wrong' ? '回答错误' : '待判/未作答'
      const errors: RecognizedError[] = q.status === 'wrong'
        ? [{ tag: statusText, original: q.userAnswer || '(未作答)', corrected: q.correctAnswer || '' }]
        : []
      list.push({
        id: (q.questionId as number) || i + 1,
        no: i + 1,
        type: 'paper-question',
        title: q.title || `第 ${i + 1} 题 · ${q.category || '客观题'}`,
        category: q.category || 'CET整卷拍照OCR识别',
        content: q.questionContent || q.questionStem || '<span class="text-gray-400">（题干内容未识别到）</span>',
        errors,
        score: q.status === 'correct' ? 100 : q.status === 'pending' ? 60 : 40,
        comment: q.knowledgePoint || (q.matchSource
          ? `答案来源：${q.matchSource}${q.matchScore ? '（置信度 ' + Math.round(q.matchScore * 100) + '%）' : ''}`
          : statusText)
      })
    })
  }
  recognizedItems.value = list
  if (list.length > 0) selectedRecognizedId.value = list[0].id
}

function showResult(result: CorrectionResult) {
  latestPaperResult.value = result
  appStore.setCurrentPage('page7')
}

function toast(msg: string) {
  const el = document.createElement('div')
  el.textContent = msg
  el.className = 'fixed top-24 left-1/2 -translate-x-1/2 bg-gray-800 text-white px-5 py-2.5 rounded-xl shadow-lg z-[10000] text-sm'
  el.style.animation = 'fadein .2s'
  document.body.appendChild(el)
  setTimeout(() => {
    el.style.opacity = '0'
    el.style.transition = '.3s'
    setTimeout(() => el.remove(), 300)
  }, 1600)
}

function escapeHtml(s: string) {
  return (s || '').replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c] as string))
}

function splitCorrectedContentToParagraphs(corrected: string | null | undefined, fallback: string | null | undefined): string[] {
  const raw = corrected || fallback || ''
  if (!raw) return []
  if (/<\/?[a-z][\s\S]*>/i.test(raw)) {
    const splitted = raw.split(/\s*(?:<br\s*\/?>|<\/p>\s*<p[^>]*>|[\r\n]{2,})\s*/i).map(s => s.replace(/^<p[^>]*>|<\/p>$/gi, '').trim())
    return splitted.filter(s => !!s)
  }
  const paras = raw.split(/\n{2,}/).map(s => s.trim()).filter(Boolean)
  const arr = paras.length ? paras : [raw]
  return arr.map(p => escapeHtml(p))
}

function parseDimensions(dims: any, defaults: Array<{ label: string; score: number }>, essayLabels: string[]) {
  if (!dims) return defaults.slice()
  let entries: Array<[string, number]> = []
  if (typeof dims === 'string') {
    try { entries = Object.entries(JSON.parse(dims)) as Array<[string, number]> }
    catch { entries = [] }
  } else if (Array.isArray(dims)) {
    entries = dims.map((d: any) => [d.label || d.name || '维度', Number(d.score ?? d.value ?? 70)])
  } else if (dims && typeof dims === 'object') {
    entries = Object.entries(dims) as Array<[string, number]>
  }
  if (!entries.length) return defaults.slice()
  return entries.map(([k, v]) => ({ label: k, score: Number.isFinite(Number(v)) ? Number(v) : 70 }))
}

function applyCorrectionResultToUi(correction: Correction | null | undefined, handwriting: PhotoCorrectionResp['handwriting'] | null | undefined) {
  if (handwriting) {
    lastHandwriting.value = handwriting
    lastOcrText.value = handwriting.fullText || ''
  } else {
    lastHandwriting.value = null
    lastOcrText.value = correction?.originalContent || ''
  }
  correctionResult.value = correction || null
  if (!correction) return

  const sc = correction.score != null ? Number(correction.score) : null
  const st = (correction.scoreTotal ?? 15)
  if (currentType.value === 'essay') {
    essayScore.value = sc != null ? `${sc}/${st}` : essayScore.value
    essayParagraphs.value = splitCorrectedContentToParagraphs(
      correction.correctedContent,
      correction.originalContent
    )
    if (!essayParagraphs.value.length) essayParagraphs.value = defaultEssayParagraphs.slice()
    essayDims.value = parseDimensions(correction.dimensions, essayDims.value, ['切题度', '篇章结构', '语法正误', '词汇层级'])
  } else {
    translationScore.value = sc != null ? `${sc}/${st}` : translationScore.value
    const cHtml = correction.correctedContent || correction.originalContent || ''
    translationContent.value = /<\/?[a-z][\s\S]*>/i.test(cHtml) ? cHtml : escapeHtml(cHtml) || defaultTranslationContent
    const ocrFull = (handwriting && handwriting.fullText) || correction.originalContent || ''
    const lines = ocrFull.split(/\n/).map(s => s.trim()).filter(Boolean)
    const chineseLines = lines.filter(l => /[\u4e00-\u9fa5]/.test(l))
    const nonChineseLines = lines.filter(l => !/[\u4e00-\u9fa5]/.test(l))
    const fallback = chineseLines.join('\n') || ocrFull
    translationSourceText.value = chineseLines.length ? chineseLines.join('\n') : (ocrFull ? '（无明确中文原文，以下为手写识别全文供参考）\n' + ocrFull : defaultTranslationSource)
    if (nonChineseLines.length && !/[a-zA-Z]/.test(translationContent.value || '')) {
      translationContent.value = escapeHtml(nonChineseLines.join(' '))
    }
    translationDims.value = parseDimensions(correction.dimensions, translationDims.value, ['准确度', '流畅度', '词汇丰富度', '句式多样性'])
  }
  if (correction.level) level.value = correction.level
}

async function startCorrect() {
  if (currentType.value === 'paper') {
    if (!uploadedFiles.value.length) {
      toast('请先上传至少一张试卷图片')
      return
    }
    await startPaperCorrect()
    return
  }
  isCorrecting.value = true
  correctionDone.value = false
  recognizedItems.value = []
  try {
    const isPhoto = inputMode.value === 'photo'
    if (isPhoto) {
      if (!uploadedFiles.value.length) {
        toast('请先上传作文或翻译手写图片')
        isCorrecting.value = false
        return
      }
      const file = uploadedFiles.value[0]
      const resp: any = currentType.value === 'essay'
        ? await correctEssayByPhoto(file)
        : await correctTranslationByPhoto(file)
      const body = resp && resp.data ? resp.data : resp
      const correction: Correction = body && body.correction ? body.correction : (body as Correction)
      const handwriting = body && typeof body.handwriting === 'object' ? (body.handwriting as PhotoCorrectionResp['handwriting']) : null
      applyCorrectionResultToUi(correction, handwriting)
    } else {
      const content = manualContent.value || ''
      if (!content) {
        toast('请先输入批改内容')
        isCorrecting.value = false
        return
      }
      let res
      if (currentType.value === 'essay') {
        res = await correctEssay(content, inputMode.value)
      } else {
        res = await correctTranslation(content, inputMode.value)
      }
      applyCorrectionResultToUi(res && res.data ? res.data : null, null)
    }

    buildRecognizedItems()
    correctionDone.value = true
    toast(currentType.value === 'essay' ? '作文批改完成！下方卡片按段展示识别结果' : '翻译批改完成！下方卡片按原文/译文分别展示')
  } catch (e) {
    console.error(e)
    alert('批改失败，请稍后重试')
  } finally {
    isCorrecting.value = false
  }
}

async function startPaperCorrect() {
  progressVisible.value = true
  progressStage.value = 0
  stageProgress.value = 0
  correctionDone.value = false
  recognizedItems.value = []
  try {
    await new Promise<void>(res => runStageTimer(0, 1500, res))
    await new Promise<void>(res => runStageTimer(1, 2200, res))
    const file = uploadedFiles.value[0]
    const r = await correctByPhoto(file)
    await new Promise<void>(res => runStageTimer(2, 1800, res))
    progressStage.value = progressStages.length
    stageProgress.value = 100
    if (r.code === 200 && r.data) {
      latestPaperResult.value = r.data
      correctionResult.value = {
        inputType: 'photo',
        score: Number(r.data.score) || 0,
        scoreTotal: Number(r.data.scoreTotal) || 100,
        level: r.data.level || '未识别',
        suggestions: [],
        dimensions: {}
      } as Correction
      buildRecognizedItems()
      correctionDone.value = true
      toast('批改完成！下方已按 1、2、3… 顺序展示识别到的题目卡片，可点击「查看批改详情」跳转')
    } else {
      toast(r.message || '批改失败，请稍后重试')
    }
  } catch (e) {
    console.error(e)
    toast('批改失败，请检查网络后重试')
  } finally {
    if (_progressTimer) { clearInterval(_progressTimer); _progressTimer = null }
    setTimeout(() => { progressVisible.value = false; progressStage.value = 0 }, 500)
  }
}

function saveToErrorBook() {
  toast('已成功存入错题本！')
}
</script>
