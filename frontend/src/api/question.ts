import request from '@/utils/request'
import type { ApiResult } from '@/utils/request'

export interface Question {
  id: number
  type: string
  category: string
  examType: number
  title: string
  content: string
  options: string
  answer: string
  analysis: string
  difficulty: number
  source: string
  score: number
  status: number
  userId: number
  createdAt: string
}

export interface PageResult<T> {
  records: T[]
  total: number
  current: number
  size: number
  pages: number
}

export function getQuestionPage(params: {
  current?: number
  size?: number
  type?: string
  category?: string
  examType?: number
  difficulty?: number
  status?: number
  keyword?: string
}): Promise<ApiResult<PageResult<Question>>> {
  return request.get('/question/page', { params })
}

export function getQuestionList(type?: string, examType?: number): Promise<ApiResult<Question[]>> {
  return request.get('/question/list', { params: { type, examType } })
}

export function getQuestion(id: number): Promise<ApiResult<Question>> {
  return request.get(`/question/${id}`)
}

export function saveQuestion(data: Partial<Question>): Promise<ApiResult<Question>> {
  return request.post('/question', data)
}

export function getMyUploaded(): Promise<ApiResult<Question[]>> {
  return request.get('/question/my-uploaded')
}

export interface ComposeQuestionPageResult {
  page: PageResult<Question>
  totalCount: number
}

export function getComposeQuestionPage(params: {
  current?: number
  size?: number
  examType?: number
  categories?: string[]
  difficultyLevel?: string
  knowledgeTag?: string
  keyword?: string
}): Promise<ApiResult<ComposeQuestionPageResult>> {
  return request.get('/question/compose-page', { params })
}
