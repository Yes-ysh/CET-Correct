import request from '@/utils/request'
import type { ApiResult } from '@/utils/request'
import type { Question } from './question'

export interface Paper {
  id: number
  userId: number
  name: string
  examType: number
  difficulty: number
  totalScore: number
  duration: number
  mode: string
  questionIds: string
  config: string
  createdAt: string
}

export function getPaperList(): Promise<ApiResult<Paper[]>> {
  return request.get('/paper/list')
}

export function getPaper(id: number): Promise<ApiResult<Paper>> {
  return request.get(`/paper/${id}`)
}

export function getPaperQuestions(id: number): Promise<ApiResult<Question[]>> {
  return request.get(`/paper/${id}/questions`)
}

export function savePaper(data: Partial<Paper>): Promise<ApiResult<Paper>> {
  return request.post('/paper', data)
}

export function composePaper(config: Partial<Paper>): Promise<ApiResult<Paper>> {
  return request.post('/paper/compose', config)
}

export function submitPaper(id: number, answers: Record<string, any>): Promise<ApiResult<any>> {
  return request.post(`/paper/${id}/submit`, answers)
}

export interface ManualComposeResult {
  paperId: number
  paperName: string
  examType: number
  mode: string
  totalScore: number
  questionCount: number
}

export function composeManualPaper(data: {
  title: string
  examType: number
  questionIds: number[]
}): Promise<ApiResult<ManualComposeResult>> {
  return request.post('/paper/compose-manual', data)
}
