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

export interface QuestionItem {
  index: number
  title: string
  category: string
  userAnswer: string
  correctAnswer: string
  status: 'correct' | 'wrong' | 'pending'
  questionContent: string
  knowledgePoint: string
  errorAnalysis: string
  solutionLogic: string
  addedToErrorBook: boolean
  questionId: number
}

export interface CorrectionResult {
  id: number
  paperTitle: string
  score: number
  scoreTotal: number
  correctRate: number
  timeUsedMinutes: number
  correctCount: number
  wrongCount: number
  pendingCount: number
  totalCount: number
  level: string
  correctedAt: string
  questions: QuestionItem[]
  userAnswerId: number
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

export function correctByPhoto(file: File): Promise<ApiResult<CorrectionResult>> {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/correction/photo/correct', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function getCorrectionResult(id: number): Promise<ApiResult<CorrectionResult>> {
  return request.get(`/correction/result/${id}`)
}

export function getLatestCorrectionResult(): Promise<ApiResult<CorrectionResult>> {
  return request.get('/correction/result/latest')
}

export function addQuestionToMistake(payload: {
  questionId?: number
  userAnswer: string
  correctAnswer: string
  errorType?: string
}): Promise<ApiResult<any>> {
  return request.post('/correction/result/addMistake', payload)
}

export function getCorrectionHistory(type?: string): Promise<ApiResult<Correction[]>> {
  return request.get('/correction/list', { params: { type } })
}

export function getLatestCorrection(): Promise<ApiResult<Correction>> {
  return request.get('/correction/latest')
}
