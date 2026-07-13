import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { CorrectionResult } from '@/api/correction'

export const useAppStore = defineStore('app', () => {
  const currentPage = ref('page1')
  const lastCorrection = ref<CorrectionResult | null>(null)
  const pageTitleMap: Record<string, string> = {
    page1: '拍照作业台',
    page2: '智能批改',
    page3: '智能错题本',
    page4: '目标设定与复习计划',
    page5: '我的题库',
    page6: 'AI助教',
    page7: '批改结果',
    page8: '错题详情',
    page10: '错题重做',
    page9: '设计规范'
  }

  function setCurrentPage(page: string) {
    currentPage.value = page
  }

  function getPageTitle(page: string) {
    return pageTitleMap[page] || '四六级备考平台'
  }

  function setLastCorrection(data: CorrectionResult | null) {
    lastCorrection.value = data
  }

  return { currentPage, lastCorrection, pageTitleMap, setCurrentPage, getPageTitle, setLastCorrection }
})
