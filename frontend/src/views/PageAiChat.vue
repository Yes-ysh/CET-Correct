<template>
  <div>
    <div class="mb-6">
      <h2 class="text-xl font-bold text-gray-800">AI 学习助教</h2>
      <p class="text-sm text-gray-500 mt-1">随时问我，英语学习、备考规划、题目讲解都可以！</p>
    </div>

    <div class="grid grid-cols-12 gap-6 h-[calc(100vh-260px)]">
      <!-- 左侧历史会话列表 -->
      <div class="col-span-3 bg-white rounded-card shadow-soft flex flex-col overflow-hidden">
        <div class="p-5 border-b border-gray-100">
          <button class="w-full btn-primary py-3 rounded-xl text-sm font-medium" @click="newChat">
            <i class="fas fa-plus mr-1"></i> 新建对话
          </button>
        </div>
        <div class="p-3 border-b border-gray-100">
          <input type="text" v-model="searchKeyword" placeholder="搜索历史会话" class="w-full border border-gray-100 bg-gray-50 rounded-xl px-4 py-2 text-sm focus:outline-none focus:border-primary">
        </div>
        <div class="flex-1 overflow-y-auto p-3 space-y-1">
          <div
            v-for="chat in filteredHistory"
            :key="chat.id"
            @click="loadChat(chat)"
            :class="[
              'px-4 py-3 rounded-xl text-sm cursor-pointer transition-colors',
              currentChatId === chat.id
                ? 'bg-primary-light text-primary font-medium'
                : 'hover:bg-blue-50 text-gray-600'
            ]"
          >
            <div class="truncate">{{ chat.title }}</div>
            <div class="text-xs text-gray-400 mt-1">{{ formatTime(chat.createdAt) }}</div>
          </div>
        </div>
        <div class="p-4 border-t border-gray-100 bg-gray-50/50">
          <button class="w-full text-xs text-gray-500 hover:text-primary py-2 rounded-xl hover:bg-white transition-colors">
            <i class="fas fa-trash-alt mr-1"></i> 清空历史会话
          </button>
        </div>
      </div>

      <!-- 右侧对话区 -->
      <div class="col-span-9 bg-white rounded-card shadow-soft flex flex-col overflow-hidden">
        <!-- 对话区 -->
        <div class="flex-1 overflow-y-auto p-8 space-y-6" ref="chatContainer">
          <template v-for="msg in messages" :key="msg.id">
            <!-- 用户消息 -->
            <div v-if="msg.role === 'user'" class="flex gap-4 justify-end">
              <div class="max-w-[70%]">
                <div class="bg-primary-light text-primary rounded-2xl rounded-tr-sm px-5 py-3 text-sm leading-relaxed whitespace-pre-wrap">
                  {{ msg.content }}
                </div>
                <div class="text-xs text-gray-400 mt-1 text-right">{{ formatTime(msg.createdAt) }}</div>
              </div>
              <img :src="avatar" alt="用户头像" class="w-9 h-9 rounded-full object-cover flex-shrink-0">
            </div>
            <!-- AI消息 -->
            <div v-else class="flex gap-4">
              <div class="w-9 h-9 rounded-full bg-primary flex items-center justify-center flex-shrink-0 text-white">
                <i class="fas fa-robot"></i>
              </div>
              <div class="max-w-[70%]">
                <div class="bg-gray-50 rounded-2xl rounded-tl-sm px-5 py-4 text-sm leading-relaxed whitespace-pre-wrap text-gray-700" v-if="!msg.loading">
                  {{ msg.content }}
                  <div v-if="msg.relatedQuestionId" class="mt-3 pt-3 border-t border-gray-200/50">
                    <div class="text-xs text-gray-400 mb-2">相关推荐</div>
                    <div class="flex gap-2 flex-wrap">
                      <span class="px-3 py-1.5 text-xs rounded-xl bg-white border border-gray-200 text-gray-600 cursor-pointer hover:border-primary hover:text-primary transition-colors">
                        📖 类似练习题3道
                      </span>
                      <span class="px-3 py-1.5 text-xs rounded-xl bg-white border border-gray-200 text-gray-600 cursor-pointer hover:border-primary hover:text-primary transition-colors">
                        🎬 语法讲解视频
                      </span>
                      <span class="px-3 py-1.5 text-xs rounded-xl bg-white border border-gray-200 text-gray-600 cursor-pointer hover:border-primary hover:text-primary transition-colors">
                        📝 加入错题本
                      </span>
                    </div>
                  </div>
                </div>
                <div class="bg-gray-50 rounded-2xl rounded-tl-sm px-5 py-4" v-else>
                  <div class="flex gap-2">
                    <span class="w-2 h-2 bg-primary rounded-full animate-bounce" style="animation-delay:0ms"></span>
                    <span class="w-2 h-2 bg-primary rounded-full animate-bounce" style="animation-delay:150ms"></span>
                    <span class="w-2 h-2 bg-primary rounded-full animate-bounce" style="animation-delay:300ms"></span>
                  </div>
                </div>
                <div class="flex items-center gap-4 mt-2 text-xs text-gray-400">
                  <span v-if="!msg.loading">{{ formatTime(msg.createdAt) }}</span>
                  <template v-if="!msg.loading">
                    <button class="hover:text-primary" title="复制" @click="copyMsg(msg.content)">
                      <i class="far fa-copy"></i>
                    </button>
                    <button class="hover:text-primary" title="有用">
                      <i class="far fa-thumbs-up"></i>
                    </button>
                    <button class="hover:text-danger" title="反馈">
                      <i class="far fa-thumbs-down"></i>
                    </button>
                    <button class="hover:text-primary" title="重新回答" @click="regenMessage(msg.id)">
                      <i class="fas fa-redo"></i>
                    </button>
                  </template>
                </div>
              </div>
            </div>
          </template>

          <!-- 快捷问法 -->
          <div v-if="!messages.length" class="h-full flex flex-col items-center justify-center">
            <div class="w-20 h-20 bg-primary-light rounded-full flex items-center justify-center mb-6">
              <i class="fas fa-robot text-4xl text-primary"></i>
            </div>
            <h3 class="text-2xl font-bold text-gray-800 mb-2">你好，我是你的 AI 学习助手</h3>
            <p class="text-sm text-gray-500 mb-8">关于四六级备考，有什么想知道的？试试下面的快捷问法</p>
            <div class="grid grid-cols-2 gap-3 w-full max-w-2xl">
              <div v-for="q in quickQuestions" :key="q" class="border border-gray-100 rounded-xl p-4 hover:border-primary hover:bg-primary-light/30 cursor-pointer transition-colors" @click="sendQuick(q)">
                <div class="text-sm text-gray-700">{{ q }}</div>
              </div>
            </div>
          </div>
        </div>

        <!-- 输入区 -->
        <div class="border-t border-gray-100 p-5">
          <div class="border border-gray-200 rounded-2xl focus-within:border-primary transition-colors">
            <textarea
              v-model="inputText"
              rows="3"
              placeholder="输入你的问题，支持图片上传... （Enter发送，Ctrl+Enter换行）"
              class="w-full p-4 text-sm focus:outline-none bg-transparent resize-none"
              @keydown.enter.exact.prevent="sendMessage"
            ></textarea>
            <div class="flex items-center justify-between px-4 pb-3">
              <div class="flex gap-3">
                <button class="text-gray-400 hover:text-primary" @click="imageInput?.click()" title="上传图片">
                  <i class="far fa-image"></i>
                </button>
                <button class="text-gray-400 hover:text-primary" title="语音输入">
                  <i class="fas fa-microphone"></i>
                </button>
                <button class="text-gray-400 hover:text-primary" title="公式">
                  <i class="fas fa-square-root-alt"></i>
                </button>
              </div>
              <div class="flex items-center gap-3">
                <span class="text-xs text-gray-400">{{ inputText.length }} / 2000</span>
                <button class="btn-primary px-6 py-2 rounded-xl text-sm" @click="sendMessage" :disabled="!inputText.trim() && !uploadedImage || loading">
                  <i v-if="loading" class="fas fa-spinner fa-spin mr-1"></i>发送
                </button>
              </div>
            </div>
          </div>
          <input type="file" accept="image/*" ref="imageInput" style="display:none" @change="onImageUpload" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, nextTick, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import {
  getChatHistory,
  sendMessage as apiSendMessage,
  sendChatImage as apiSendChatImage,
  stripDataUrlPrefix,
  type ChatMessage,
  type AiChat
} from '@/api/aiChat'

const userStore = useUserStore()
const avatar = computed(() => userStore.user?.avatar || 'https://picsum.photos/id/64/36/36')

const searchKeyword = ref('')
const currentChatId = ref<number | null>(null)
const chatHistory = ref<AiChat[]>([])
const messages = ref<ChatMessage[]>([])
const inputText = ref('')
const loading = ref(false)
const uploadedImage = ref<string | null>(null)
const uploadedFile = ref<File | null>(null)
const imageInput = ref<HTMLInputElement | null>(null)
const chatContainer = ref<HTMLElement | null>(null)

const quickQuestions = [
  '帮我分析一下这篇作文的语法错误',
  '六级阅读有什么提分技巧？',
  '最近的写作热点话题预测一下',
  '制定一个45天冲刺备考计划'
]

const filteredHistory = computed(() => {
  if (!searchKeyword.value) return chatHistory.value
  const kw = searchKeyword.value.toLowerCase()
  return chatHistory.value.filter(c => c.title?.toLowerCase().includes(kw))
})

function formatTime(t?: any) {
  if (!t) return ''
  const d = typeof t === 'string' ? new Date(t) : new Date(t)
  const now = new Date()
  if (d.toDateString() === now.toDateString()) {
    return `${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
  }
  return `${d.getMonth() + 1}/${d.getDate()}`
}

async function scrollToBottom() {
  await nextTick()
  if (chatContainer.value) {
    chatContainer.value.scrollTop = chatContainer.value.scrollHeight
  }
}

async function loadChat(chat: AiChat) {
  currentChatId.value = chat.id
  try {
    const res = await getChatHistory(chat.id)
    messages.value = res.data || []
  } catch (e) {
    console.error(e)
  }
  scrollToBottom()
}

function newChat() {
  currentChatId.value = null
  messages.value = []
  inputText.value = ''
  uploadedImage.value = null
  uploadedFile.value = null
}

function sendQuick(text: string) {
  inputText.value = text
  sendMessage()
}

function onImageUpload(e: Event) {
  const inp = (e.target as HTMLInputElement)
  const file = inp.files?.[0]
  if (file) {
    uploadedFile.value = file
    const reader = new FileReader()
    reader.onload = () => {
      uploadedImage.value = reader.result as string
    }
    reader.readAsDataURL(file)
    nextTick(() => { if (inp) inp.value = '' })
  }
}

function stripBase64Prefix(dataUrl: string): string {
  return stripDataUrlPrefix(dataUrl)
}

function copyMsg(text: string) {
  navigator.clipboard?.writeText(text).then(() => {
    alert('已复制到剪贴板')
  })
}

async function sendMessage() {
  const text = inputText.value.trim()
  const hasImage = !!uploadedImage.value
  const hasFile = !!uploadedFile.value
  if (!text && !hasImage) return
  if (loading.value) return

  const userMsg: ChatMessage = {
    id: Date.now(),
    role: 'user',
    content: text || '[图片]',
    createdAt: new Date()
  }
  messages.value.push(userMsg)

  const aiMsg: ChatMessage = {
    id: Date.now() + 1,
    role: 'ai',
    content: '',
    loading: true,
    createdAt: new Date()
  }
  messages.value.push(aiMsg)

  loading.value = true
  scrollToBottom()

  try {
    let res
    if (hasImage && hasFile) {
      res = await apiSendChatImage(uploadedFile.value!, text || undefined, currentChatId.value ?? undefined)
    } else {
      res = await apiSendMessage({
        chatId: currentChatId.value ?? undefined,
        content: text,
        messageType: 'text'
      })
    }
    aiMsg.content = res.data?.content || getMockReply(text)
    aiMsg.loading = false
    aiMsg.createdAt = new Date()
    if (res.data?.relatedQuestionId) {
      aiMsg.relatedQuestionId = res.data.relatedQuestionId
    } else {
      if (text.includes('作文') || text.includes('翻译') || text.includes('题目')) {
        aiMsg.relatedQuestionId = 1
      }
    }

    if (!currentChatId.value) {
      const newChatId = Date.now()
      currentChatId.value = newChatId
      chatHistory.value.unshift({
        id: newChatId,
        title: text.slice(0, 20) || '[图片消息]',
        createdAt: new Date()
      })
    }
  } catch (e) {
    console.error(e)
    aiMsg.content = getMockReply(text)
    aiMsg.loading = false
  } finally {
    loading.value = false
    inputText.value = ''
    uploadedImage.value = null
    uploadedFile.value = null
    scrollToBottom()
  }
}

function regenMessage(id: number) {
  const idx = messages.value.findIndex(m => m.id === id)
  if (idx > 0) {
    const userMsg = messages.value[idx - 1]
    messages.value.splice(idx, 1)
    const aiMsg: ChatMessage = {
      id: Date.now(),
      role: 'ai',
      content: '',
      loading: true,
      createdAt: new Date()
    }
    messages.value.push(aiMsg)
    scrollToBottom()
    setTimeout(() => {
      aiMsg.content = getMockReply(userMsg.content) + '\n\n（重新生成内容）'
      aiMsg.loading = false
      scrollToBottom()
    }, 1500)
  }
}

function getMockReply(text: string) {
  const replies: Record<string, string> = {
    '作文': '好的！根据四六级写作评分标准，我来帮你分析一下：\n\n1️⃣ **切题度**：首先看文章是否紧扣主题，观点是否明确。\n2️⃣ **篇章结构**：一般采用三段式（引入-论证-总结），使用衔接词提升连贯性。\n3️⃣ **语言表达**：注意语法正确性，适当使用复合句和高级词汇提升文采。\n4️⃣ **书写规范**：字迹工整，字数达标（四级120-180词，六级150-200词）。\n\n建议你把作文发给我，我可以进行详细批改！',
    '阅读': '阅读提分的核心技巧：\n\n📌 **主旨大意题**：重点关注首尾段和每段首句\n📌 **细节题**：定位关键词，在原文中找依据\n📌 **推断题**：合理推断，避免主观臆断\n📌 **词汇题**：根据上下文语境推测词义\n\n每天坚持2-3篇精读训练，注意积累生词和长难句分析！',
    '预测': '近期写作热点话题预测：\n\n🌱 **科技类**：AI对生活的影响、线上学习\n🌱 **环保类**：碳中和、可持续生活方式\n🌱 **社会类**：健康生活方式、终身学习\n🌱 **文化类**：传统文化传承与传播\n\n建议每个话题准备2-3个高分句型和万能论点！',
    '计划': '45天六级冲刺计划：\n\n📅 **基础巩固期（第1-2周）**\n• 每天：单词100个 + 长难句10句\n• 每3天：一套真题阅读\n\n📅 **强化提升期（第3-4周）**\n• 隔天：一套完整真题（限时）\n• 重点：听力专项 + 写作模板\n\n📅 **冲刺模拟期（第5-6周）**\n• 每周：2套完整模拟考\n• 复盘：错题整理 + 高频考点回顾\n\n剩余的时间要加油哦！💪'
  }
  for (const k in replies) {
    if (text.includes(k)) return replies[k]
  }
  return '我理解你的问题了！关于这个话题，我建议：\n\n1. 先从基础概念入手，掌握核心知识点\n2. 结合真题练习，巩固学习效果\n3. 做好错题整理，定期复习回顾\n\n如果需要更详细的指导，可以把具体的题目或内容发给我，我来帮你详细分析！'
}

onMounted(async () => {
  try {
    const res = await getChatHistory()
    chatHistory.value = res.data || []
  } catch (e) {
    chatHistory.value = [
      { id: 1, title: '作文批改：如何提高切题度', createdAt: new Date(Date.now() - 3600000) },
      { id: 2, title: '阅读理解长难句分析', createdAt: new Date(Date.now() - 86400000) },
      { id: 3, title: '翻译技巧：中国文化类话题', createdAt: new Date(Date.now() - 86400000 * 3) }
    ]
  }
})
</script>
