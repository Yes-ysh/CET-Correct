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
        @click="currentType = t.type"
        :class="[
          'px-6 py-2 rounded-xl text-sm font-medium transition-colors',
          currentType === t.type ? 'tab-active' : 'text-gray-500 hover:text-gray-700'
        ]"
      >{{ t.label }}</button>
    </div>

    <div class="grid grid-cols-12 gap-6">
      <!-- 左侧输入区 -->
      <div class="col-span-8 space-y-6">
        <!-- 输入方式切换 -->
        <div class="bg-white rounded-card shadow-soft p-6">
          <div class="flex border-b border-gray-100 pb-4 mb-6">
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
          <div v-show="inputMode === 'photo'">
            <div class="border-2 border-dashed border-gray-200 rounded-2xl p-12 text-center bg-gray-50/30 hover:border-primary hover:bg-primary-light/20 transition-colors cursor-pointer" @click="photoInput?.click()">
              <div class="w-16 h-16 bg-primary-light rounded-full flex items-center justify-center mx-auto mb-4">
                <i class="fas fa-cloud-upload-alt text-3xl text-primary"></i>
              </div>
              <div class="text-base font-medium text-gray-800 mb-2">点击或拖拽上传图片</div>
              <div class="text-sm text-gray-500 mb-4">支持 JPG/PNG 格式，单张不超过 10MB</div>
              <div class="flex justify-center gap-4">
                <button class="btn-primary px-6 py-2 rounded-xl text-sm" @click.stop="photoInput?.click()">
                  <i class="fas fa-camera mr-1"></i>拍照上传
                </button>
                <button class="border border-gray-200 bg-white px-6 py-2 rounded-xl text-sm text-gray-600 hover:border-primary hover:text-primary transition-colors" @click.stop="photoInput?.click()">
                  <i class="fas fa-image mr-1"></i>选择图片
                </button>
              </div>
              <div class="mt-6 text-xs text-gray-400">
                提示：保持拍摄光线充足、文字清晰，效果更佳
              </div>
            </div>
            <input type="file" accept="image/*" ref="photoInput" style="display:none" @change="onPhotoUpload" />

            <!-- 已上传预览 -->
            <div v-if="uploadedImages.length" class="mt-6">
              <div class="text-sm text-gray-600 mb-3 font-medium">已上传图片</div>
              <div class="flex gap-4">
                <div v-for="(img, i) in uploadedImages" :key="i" class="relative w-28 h-20 rounded-xl overflow-hidden border border-gray-200">
                  <img :src="img" class="w-full h-full object-cover">
                  <div class="absolute top-1 right-1 w-5 h-5 bg-black/50 rounded-full flex items-center justify-center text-white text-xs cursor-pointer hover:bg-black/70" @click="removeImage(i)">
                    <i class="fas fa-times"></i>
                  </div>
                </div>
                <div class="w-28 h-20 rounded-xl border border-dashed border-gray-200 flex items-center justify-center text-gray-400 cursor-pointer hover:border-primary hover:text-primary transition-colors" @click="photoInput?.click()">
                  <i class="fas fa-plus"></i>
                </div>
              </div>
            </div>
          </div>

          <!-- 手动输入模式 -->
          <div v-show="inputMode === 'manual'">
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
            <button class="btn-primary px-8 py-3 rounded-xl text-sm font-medium" @click="startCorrect" :disabled="isCorrecting">
              <i v-if="isCorrecting" class="fas fa-spinner fa-spin mr-1"></i>
              {{ isCorrecting ? '批改中...' : '开始智能批改' }}
            </button>
          </div>
        </div>

        <!-- 批改结果：原文标注 -->
        <div v-if="correctionResult" class="bg-white rounded-card shadow-soft p-6">
          <div class="flex items-center justify-between mb-6">
            <h3 class="font-medium text-lg">批改原文 · 2024年12月六级真题</h3>
            <div class="flex gap-3">
              <button class="text-sm text-gray-500 hover:text-primary px-4 py-2 border border-gray-200 rounded-xl" @click="startCorrect">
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
                <div class="border border-gray-100 rounded-2xl p-6 bg-gray-50/50 text-sm leading-loose text-gray-700">
                  中国的茶文化源远流长，是中华民族传统文化的重要组成部分。茶叶不仅是一种健康饮品，更承载着深厚的历史底蕴与人文精神。从古至今，茶在中国人的日常生活中都扮演着不可或缺的角色。
                </div>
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
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { correctEssay, correctTranslation, type Correction } from '@/api/correction'

const showHistory = ref(false)
const currentType = ref<'essay' | 'translation'>('essay')
const inputMode = ref<'photo' | 'manual'>('photo')
const manualContent = ref('')
const uploadedImages = ref<string[]>([])
const photoInput = ref<HTMLInputElement | null>(null)
const isCorrecting = ref(false)
const correctionResult = ref<Correction | null>(null)

const correctionTypes = [
  { type: 'essay' as const, label: '作文批改' },
  { type: 'translation' as const, label: '翻译批改' }
]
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

const essayParagraphs = [
  `<span class="text-danger line-through">Nowadays</span><span class="text-success font-medium">Nowadays,</span> with the rapid development of digital technology, online learning has become more and more popular among college students.`,
  `From my perspective, online learning <span class="text-danger line-through">have</span><span class="text-success font-medium">has</span> both advantages and disadvantages. On the one hand, it is very convenient. We can study at any time and any place. We can also <span class="text-danger line-through">watch</span><span class="text-success font-medium">replay</span> the course if we don't understand.`,
  `On the other hand, online learning requires strong self-discipline. <span class="text-danger line-through">Many students can not</span><span class="text-success font-medium">Many students cannot</span> focus on study when there are many distractions at home.`,
  `<span class="text-danger line-through">In conclude</span><span class="text-success font-medium">In conclusion</span>, we should make good use of online learning and avoid its shortcomings.`
]

const translationContent = `<span class="text-danger line-through">China tea culture</span><span class="text-success font-medium">Chinese tea culture</span> has a long history and is an important part of Chinese traditional culture. Tea is not only a healthy drink, but also <span class="text-danger line-through">has</span><span class="text-success font-medium">carries</span> deep historical and humanistic spirit. <span class="text-danger line-through">From old to now</span><span class="text-success font-medium">Since ancient times</span>, tea has played an indispensable role in Chinese people's daily life.`

function toggleTag(tag: string) {
  const idx = activeTags.value.indexOf(tag)
  if (idx > -1) activeTags.value.splice(idx, 1)
  else activeTags.value.push(tag)
}

function onPhotoUpload(e: Event) {
  const file = (e.target as HTMLInputElement).files?.[0]
  if (file) {
    const reader = new FileReader()
    reader.onload = () => uploadedImages.value.push(reader.result as string)
    reader.readAsDataURL(file)
  }
}

function removeImage(i: number) {
  uploadedImages.value.splice(i, 1)
}

async function pasteContent() {
  try {
    const text = await navigator.clipboard.readText()
    manualContent.value = text
  } catch (e) {
    alert('请使用 Ctrl+V 粘贴')
  }
}

async function startCorrect() {
  isCorrecting.value = true
  try {
    const content = inputMode.value === 'manual' ? manualContent.value : uploadedImages.value.length ? '[图片OCR内容]' : ''
    if (!content) {
      alert('请先上传图片或输入内容')
      isCorrecting.value = false
      return
    }

    let res
    if (currentType.value === 'essay') {
      res = await correctEssay(content, inputMode.value)
    } else {
      res = await correctTranslation(content, inputMode.value)
    }
    correctionResult.value = res.data

    if (res.data) {
      const score = res.data.score
      const total = res.data.scoreTotal
      if (currentType.value === 'essay') {
        essayScore.value = `${score}/${total}`
      } else {
        translationScore.value = `${score}/${total}`
      }
      level.value = res.data.level || '良好'
    }
  } catch (e) {
    console.error(e)
  } finally {
    isCorrecting.value = false
  }
}

function saveToErrorBook() {
  alert('已成功存入错题本！')
}
</script>
