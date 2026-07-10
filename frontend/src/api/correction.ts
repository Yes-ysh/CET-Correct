import request from '@/utils/request'
import type { ApiResult } from '@/utils/request'

export interface Correction {
  id: number
  userId: number
  correctionType: 'essay' | 'translation' | 'objective'
  inputType: string
  originalContent: string
  correctedContent: string
  score: number
  scoreTotal: number
  level: string
  errorMarks: string
  dimensions: string
  suggestions: string
  createdAt: string
}

export function correctEssay(content: string, inputType = 'manual'): Promise<ApiResult<Correction>> {
  return request.post('/correction/essay', { content, inputType })
}

export function correctTranslation(content: string, inputType = 'manual'): Promise<ApiResult<Correction>> {
  return request.post('/correction/translation', { content, inputType })
}

export function correctObjective(answers: string, correctAnswers: string): Promise<ApiResult<Correction>> {
  return request.post('/correction/objective', { answers, correctAnswers })
}

export function uploadCorrectionImage(file: File): Promise<ApiResult<any>> {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/correction/upload/image', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function getCorrectionHistory(type?: string): Promise<ApiResult<Correction[]>> {
  return request.get('/correction/list', { params: { type } })
}

export function getLatestCorrection(): Promise<ApiResult<Correction>> {
  return request.get('/correction/latest')
}
