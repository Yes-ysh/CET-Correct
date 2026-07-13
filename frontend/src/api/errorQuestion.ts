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
  source?: string
  examType?: number
  category?: string
  question?: Question
}

export interface MistakeVocab {
  word: string
  pos: string
  meaning: string
}

export interface MistakeAbility {
  name: string
  score: number
}

export interface MistakeDetail {
  id: number
  mistakeId: number
  questionId: number
  examType: string
  questionType: string
  errorCount: number
  masteryLevel: string
  lastErrorDate: string
  source: string
  ocrStatus: string
  passageTitle: string
  passageContent: string
  questionStem: string
  options: string[]
  userAnswer: string
  correctAnswer: string
  errorType: string
  errorReason: string
  userFocus: string
  passageFocus: string
  longSentence: string
  longSentenceAnalysis: string
  longSentenceCore: string
  vocabList: MistakeVocab[]
  abilities: MistakeAbility[]
  suggestion: string
}

export interface RetryHint {
  phrase: string
  meaning: string
}

export interface RetryQuestion {
  mistakeId: number
  questionId: number
  taskTitle: string
  taskSubtitle: string
  currentIndex: number
  totalCount: number
  progress: number
  passageTitle: string
  passageContent: string
  vocabHints: RetryHint[]
  questionStem: string
  options: string[]
  correctAnswer: string
  originalUserAnswer: string
  submitted: boolean
  retryUserAnswer: string | null
  retryCorrect: boolean | null
  masteryLevel: string
  abilityGain: number
  aiSuggestion: string
}

export interface RetrySubmitResult {
  mistakeId: number
  userAnswer: string
  correct: boolean
  correctAnswer: string
  scoreGain: number
  masteryLevel: string
  abilityGain: number
  aiSuggestion: string
  removedFromBook: boolean
}

export const errorBookRouter = {
  currentMistakeId: 0 as number
}

export function getErrorQuestionPage(params: {
  current?: number
  size?: number
  category?: string
  examType?: number
  errorCount?: number
  keyword?: string
  activeCategory?: string
}): Promise<ApiResult<PageResult<ErrorQuestion>>> {
  return request.get('/error-question/page', { params })
}

export function getErrorQuestionList(): Promise<ApiResult<ErrorQuestion[]>> {
  return request.get('/error-question/list')
}

export function getMistakeDetail(id: number): Promise<ApiResult<MistakeDetail>> {
  return request.get(`/error-question/${id}/detail`)
}

export function startRetryMistake(id: number): Promise<ApiResult<RetryQuestion>> {
  return request.get(`/error-question/${id}/retry/start`)
}

export function retryMistake(id: number): Promise<ApiResult<RetryQuestion>> {
  return startRetryMistake(id)
}

export function submitRetryMistake(id: number, userAnswer: string): Promise<ApiResult<RetrySubmitResult>> {
  return request.post(`/error-question/${id}/retry/submit`, { userAnswer })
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
