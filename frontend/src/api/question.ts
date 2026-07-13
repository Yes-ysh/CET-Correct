import request from '@/utils/request'
import type { ApiResult } from '@/utils/request'

export interface Question {
  id: number
  type: string
  category: string
  examType: number
  title: string
  knowledgePoint?: string
  content: string
  options: string
  answer: string
  analysis: string
  difficulty: number
  source: string
  score: number
  status: number
  userId: number
  createdAt?: string
  updatedAt?: string
}

export interface UploadQuestionsResp {
  fileName?: string
  fileSize?: number
  fileUrl?: string | null
  message: string
  recognized?: boolean
  parsed?: boolean
  questionCount: number
  savedQuestions: Question[]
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

export function deleteQuestion(id: number): Promise<ApiResult<void>> {
  return request.delete(`/question/${id}`)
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

export function uploadQuestionImage(file: File): Promise<ApiResult<UploadQuestionsResp>> {
  const fd = new FormData()
  fd.append('file', file)
  return request.post('/question/upload/image', fd, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function uploadQuestionDocFile(file: File): Promise<ApiResult<UploadQuestionsResp>> {
  const fd = new FormData()
  fd.append('file', file)
  return request.post('/question/upload/file', fd, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function batchSaveQuestions(questions: Partial<Question>[]): Promise<ApiResult<{ count: number; savedQuestions: Question[] }>> {
  return request.post('/question/save-batch', questions)
}
