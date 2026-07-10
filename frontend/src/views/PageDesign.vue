<template>
  <div>
    <h2 class="text-2xl font-bold text-gray-800 mb-8">设计规范</h2>

    <!-- 1. 色彩规范 -->
    <section class="bg-white rounded-card shadow-soft p-8 mb-6">
      <h3 class="font-medium text-lg mb-6 pb-4 border-b border-gray-100">1. 色彩规范 · Color System</h3>
      <div class="mb-8">
        <h4 class="text-sm font-medium mb-4 text-gray-700">主色板 · Brand Colors</h4>
        <div class="grid grid-cols-5 gap-4">
          <div v-for="c in brandColors" :key="c.name">
            <div class="h-24 rounded-xl mb-3 shadow-sm" :style="{ background: c.hex }"></div>
            <div class="text-sm font-medium">{{ c.name }}</div>
            <div class="text-xs text-gray-500 font-mono mt-0.5">{{ c.hex }}</div>
          </div>
        </div>
      </div>
      <div>
        <h4 class="text-sm font-medium mb-4 text-gray-700">中性色板 · Neutral Colors</h4>
        <div class="grid grid-cols-8 gap-3">
          <div v-for="c in neutralColors" :key="c.name">
            <div class="h-20 rounded-xl mb-2 shadow-sm" :style="{ background: c.hex, border: c.hex === '#FFFFFF' ? '1px solid #f3f4f6' : '' }"></div>
            <div class="text-xs font-medium">{{ c.name }}</div>
            <div class="text-xs text-gray-400 font-mono">{{ c.hex }}</div>
          </div>
        </div>
      </div>
    </section>

    <!-- 2. 字体规范 -->
    <section class="bg-white rounded-card shadow-soft p-8 mb-6">
      <h3 class="font-medium text-lg mb-6 pb-4 border-b border-gray-100">2. 字体规范 · Typography</h3>
      <div class="space-y-6">
        <div v-for="t in typographySamples" :key="t.size">
          <div class="flex items-start gap-6">
            <div class="w-36 pt-1">
              <div class="text-xs text-gray-400">字号</div>
              <div class="text-sm font-mono text-gray-600 mt-0.5">{{ t.size }}px</div>
              <div class="text-xs text-gray-400 mt-2">字重</div>
              <div class="text-sm text-gray-600 mt-0.5">{{ t.weight }}</div>
              <div class="text-xs text-gray-400 mt-2">行高</div>
              <div class="text-sm font-mono text-gray-600 mt-0.5">{{ t.lineHeight }}</div>
            </div>
            <div class="flex-1 text-gray-800" :style="{ fontSize: t.size + 'px', fontWeight: t.weightMap, lineHeight: t.lineHeight }">
              {{ t.text }}
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 3. 间距规范 -->
    <section class="bg-white rounded-card shadow-soft p-8 mb-6">
      <h3 class="font-medium text-lg mb-6 pb-4 border-b border-gray-100">3. 间距规范 · Spacing Scale</h3>
      <div class="space-y-4">
        <div v-for="s in spacingList" :key="s.size">
          <div class="flex items-center gap-4">
            <div class="w-16 text-sm font-mono text-gray-500">{{ s.size }}px</div>
            <div class="bg-primary-light rounded" :style="{ height: '24px', width: s.size + 'px' }"></div>
            <div class="text-xs text-gray-400">{{ s.label }}</div>
          </div>
        </div>
      </div>
    </section>

    <!-- 4. 组件规范 -->
    <section class="bg-white rounded-card shadow-soft p-8 mb-6">
      <h3 class="font-medium text-lg mb-6 pb-4 border-b border-gray-100">4. 组件规范 · Components</h3>

      <div class="mb-10">
        <h4 class="text-sm font-medium mb-4 text-gray-700">按钮 Buttons</h4>
        <div class="space-y-4">
          <div class="flex items-center gap-4">
            <span class="w-24 text-xs text-gray-400">主要按钮</span>
            <button class="btn-primary px-6 py-2.5 rounded-xl text-sm">主要操作</button>
            <button class="btn-primary px-6 py-2.5 rounded-xl text-sm opacity-50 cursor-not-allowed" disabled>禁用状态</button>
          </div>
          <div class="flex items-center gap-4">
            <span class="w-24 text-xs text-gray-400">次要按钮</span>
            <button class="border border-gray-200 bg-white px-6 py-2.5 rounded-xl text-sm text-gray-700 hover:border-primary hover:text-primary transition-colors">次要操作</button>
          </div>
          <div class="flex items-center gap-4">
            <span class="w-24 text-xs text-gray-400">尺寸</span>
            <button class="btn-primary px-4 py-1.5 rounded-lg text-xs">小按钮</button>
            <button class="btn-primary px-6 py-2.5 rounded-xl text-sm">默认按钮</button>
            <button class="btn-primary px-8 py-3.5 rounded-2xl text-base">大按钮</button>
          </div>
        </div>
      </div>

      <div class="mb-10">
        <h4 class="text-sm font-medium mb-4 text-gray-700">输入框 Inputs</h4>
        <div class="space-y-4 max-w-md">
          <div>
            <div class="text-xs text-gray-400 mb-1">默认状态</div>
            <input type="text" placeholder="请输入内容" class="w-full border border-gray-200 rounded-xl px-4 py-3 text-sm focus:outline-none bg-gray-50">
          </div>
          <div>
            <div class="text-xs text-gray-400 mb-1">聚焦状态</div>
            <input type="text" placeholder="聚焦边框变色" class="w-full border border-primary rounded-xl px-4 py-3 text-sm focus:outline-none bg-gray-50">
          </div>
          <div>
            <div class="text-xs text-gray-400 mb-1">错误状态</div>
            <input type="text" placeholder="错误提示" value="输入不合法" class="w-full border border-danger rounded-xl px-4 py-3 text-sm focus:outline-none bg-danger/5">
          </div>
        </div>
      </div>

      <div class="mb-10">
        <h4 class="text-sm font-medium mb-4 text-gray-700">卡片 Cards</h4>
        <div class="grid grid-cols-3 gap-4">
          <div class="bg-white rounded-card shadow-soft p-5">
            <div class="font-medium mb-1">基础卡片</div>
            <div class="text-sm text-gray-500">圆角 16px / 阴影 soft</div>
          </div>
          <div class="bg-white rounded-card shadow-soft p-5 card-hover cursor-pointer">
            <div class="font-medium mb-1">悬停卡片</div>
            <div class="text-sm text-gray-500">鼠标悬浮上升效果</div>
          </div>
          <div class="bg-white rounded-card shadow-dropdown p-5">
            <div class="font-medium mb-1">强调卡片</div>
            <div class="text-sm text-gray-500">更强阴影层级</div>
          </div>
        </div>
      </div>

      <div>
        <h4 class="text-sm font-medium mb-4 text-gray-700">状态标签 Tags</h4>
        <div class="flex flex-wrap gap-3">
          <span class="px-4 py-1.5 text-xs rounded-full bg-primary-light text-primary font-medium">主色标签</span>
          <span class="px-4 py-1.5 text-xs rounded-full bg-success/10 text-success font-medium">成功状态</span>
          <span class="px-4 py-1.5 text-xs rounded-full bg-warning/10 text-warning font-medium">警告提示</span>
          <span class="px-4 py-1.5 text-xs rounded-full bg-danger/10 text-danger font-medium">错误提示</span>
          <span class="px-4 py-1.5 text-xs rounded-full bg-gray-100 text-gray-500">默认标签</span>
        </div>
      </div>
    </section>

    <!-- 5. 个人信息区 -->
    <section class="bg-white rounded-card shadow-soft p-8">
      <h3 class="font-medium text-lg mb-6 pb-4 border-b border-gray-100">5. 个人中心 · Profile</h3>
      <div class="grid grid-cols-2 gap-12">
        <div>
          <div class="flex items-center gap-6 mb-8">
            <img :src="userStore.user?.avatar || 'https://picsum.photos/id/64/96/96'" alt="头像" class="w-24 h-24 rounded-2xl object-cover">
            <div>
              <h4 class="text-xl font-bold">{{ userStore.user?.nickname || '同学小王' }}</h4>
              <div class="text-sm text-gray-500 mt-1">备考等级：六级备考中</div>
              <button class="mt-3 text-sm text-primary hover:underline">更换头像</button>
            </div>
          </div>
          <div class="space-y-4">
            <div class="flex items-center justify-between py-3 border-b border-gray-100">
              <span class="text-sm text-gray-500">用户名</span>
              <span class="text-sm font-medium">{{ userStore.user?.username || 'student001' }}</span>
            </div>
            <div class="flex items-center justify-between py-3 border-b border-gray-100">
              <span class="text-sm text-gray-500">邮箱</span>
              <span class="text-sm font-medium">{{ userStore.user?.email || 'student@cet.edu' }}</span>
            </div>
            <div class="flex items-center justify-between py-3 border-b border-gray-100">
              <span class="text-sm text-gray-500">备考等级</span>
              <span class="text-sm font-medium">{{ userStore.user?.examType === 1 ? '四级' : '六级' }}</span>
            </div>
          </div>
        </div>
        <div>
          <h4 class="font-medium mb-4">学习数据</h4>
          <div class="grid grid-cols-2 gap-4">
            <div class="bg-blue-50/50 rounded-xl p-4">
              <div class="text-xs text-gray-500 mb-1">累计学习天数</div>
              <div class="text-2xl font-bold text-primary">128 <span class="text-xs font-normal">天</span></div>
            </div>
            <div class="bg-blue-50/50 rounded-xl p-4">
              <div class="text-xs text-gray-500 mb-1">累计做题数</div>
              <div class="text-2xl font-bold text-primary">2,486 <span class="text-xs font-normal">道</span></div>
            </div>
            <div class="bg-blue-50/50 rounded-xl p-4">
              <div class="text-xs text-gray-500 mb-1">作文批改次数</div>
              <div class="text-2xl font-bold text-primary">64 <span class="text-xs font-normal">篇</span></div>
            </div>
            <div class="bg-blue-50/50 rounded-xl p-4">
              <div class="text-xs text-gray-500 mb-1">错题本收录</div>
              <div class="text-2xl font-bold text-primary">128 <span class="text-xs font-normal">题</span></div>
            </div>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { useUserStore } from '@/stores/user'
const userStore = useUserStore()

const brandColors = [
  { name: '主色 Primary', hex: '#2563EB' },
  { name: '浅主色 Primary-Light', hex: '#DBEAFE' },
  { name: '辅助色 Success', hex: '#34D399' },
  { name: '辅助色 Warning', hex: '#FF9A3C' },
  { name: '辅助色 Danger', hex: '#F87171' }
]

const neutralColors = [
  { name: '灰900', hex: '#1F2937' },
  { name: '灰700', hex: '#374151' },
  { name: '灰500', hex: '#6B7280' },
  { name: '灰400', hex: '#9CA3AF' },
  { name: '灰200', hex: '#E5E7EB' },
  { name: '灰100', hex: '#F3F4F6' },
  { name: '灰50', hex: '#F9FAFB' },
  { name: '白', hex: '#FFFFFF' }
]

const typographySamples = [
  { size: 28, weight: 'Bold 700', weightMap: 700, lineHeight: 1.4, text: '页面大标题 H1' },
  { size: 20, weight: 'Bold 700', weightMap: 700, lineHeight: 1.5, text: '卡片标题 / 模块标题 H2' },
  { size: 16, weight: 'Medium 500', weightMap: 500, lineHeight: 1.6, text: '正文加粗 Body Bold' },
  { size: 14, weight: 'Regular 400', weightMap: 400, lineHeight: 1.7, text: '正文内容 / 普通段落 Body Regular' },
  { size: 12, weight: 'Regular 400', weightMap: 400, lineHeight: 1.6, text: '辅助信息 / 标签提示 Caption' }
]

const spacingList = [
  { size: 4, label: '紧凑间距' },
  { size: 8, label: '小间距' },
  { size: 16, label: '常规间距' },
  { size: 24, label: '模块间距' },
  { size: 32, label: '区块间距' },
  { size: 48, label: '大间距' },
  { size: 64, label: '页面间距' }
]
</script>
