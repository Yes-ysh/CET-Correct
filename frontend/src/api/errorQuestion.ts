import request from '@/utils/request'
import type { ApiResult } from '@/utils/request'
import type { PageResult, Question } from './question'

export interface ErrorQuestion {
  id: number
  userId: number
  questionId: number
  userAnswer: string
  correctAnswer: string
  errorCount: number
  errorType: string
  scoreGot: number
  scoreTotal: number
  lastErrorAt: string
  question?: Question
}

export function getErrorQuestionPage(params: {
  current?: number
  size?: number
  category?: string
  examType?: number
  errorCount?: number
  keyword?: string
}): Promise<ApiResult<PageResult<ErrorQuestion>>> {
  return request.get('/error-question/page', { params })
}

export function getErrorQuestionList(): Promise<ApiResult<ErrorQuestion[]>> {
  return request.get('/error-question/list')
}

export function addToErrorBook(data: {
  questionId: number
  userAnswer: string
  correctAnswer: string
  errorType: string
}): Promise<ApiResult<ErrorQuestion>> {
  return request.post('/error-question', data)
}

export function removeErrorQuestion(id: number): Promise<ApiResult<void>> {
  return request.delete(`/error-question/${id}`)
}

export function getErrorStats(): Promise<ApiResult<Record<string, number>>> {
  return request.get('/error-question/stats')
}

export function exportErrorBook(): Promise<ApiResult<any>> {
  return request.post('/error-question/export')
}

export function generateErrorQuiz(): Promise<ApiResult<any>> {
  return request.post('/error-question/generate-quiz')
}
