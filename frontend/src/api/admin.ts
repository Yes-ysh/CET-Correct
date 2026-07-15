import adminRequest from '@/utils/adminRequest'
import type { ApiResult } from '@/utils/request'
import type { Question } from '@/api/question'

export interface AdminDashboard {
  userCount: number
  paperCount: number
  totalCorrectionCount: number
  questionTypeCounts: Record<string, number>
}

export interface AdminUser {
  id: number
  avatar?: string
  username: string
  phone?: string
  examType?: string
  userTarget?: number
  examTime?: string
  answerCount: number
  mistakeCount: number
  lastActiveTime?: string
}

export interface AdminPaper {
  id: number
  title: string
  paperType: string
  isCet4: number
  questionCount: number
  typeSummary: Record<string, number>
}

export function adminLogin(password: string) {
  return adminRequest.post<any, ApiResult<{ token: string; expireSeconds: number }>>('/auth/login', { password })
}

export function getDashboard() {
  return adminRequest.get<any, ApiResult<AdminDashboard>>('/dashboard/stats')
}

export function getUsers() {
  return adminRequest.get<any, ApiResult<AdminUser[]>>('/users')
}

export function updateUserAvatar(id: number, avatar: string) {
  return adminRequest.put(`/users/${id}/avatar`, { avatar })
}

export function updateUserUsername(id: number, username: string) {
  return adminRequest.put(`/users/${id}/username`, { username })
}

export function deleteUser(id: number) {
  return adminRequest.delete(`/users/${id}`)
}

export function getPapers() {
  return adminRequest.get<any, ApiResult<AdminPaper[]>>('/papers')
}

export function createPaper(data: { title: string; paperType?: string; isCet4?: number }) {
  return adminRequest.post<any, ApiResult<AdminPaper>>('/papers', data)
}

export function deletePaper(id: number) {
  return adminRequest.delete(`/papers/${id}`)
}

export function getPaperQuestions(paperId: number) {
  return adminRequest.get<any, ApiResult<Question[]>>(`/papers/${paperId}/questions`)
}

export function addPaperQuestion(paperId: number, question: Partial<Question>) {
  return adminRequest.post(`/papers/${paperId}/questions`, question)
}

export function updateQuestion(id: number, question: Partial<Question>) {
  return adminRequest.put(`/questions/${id}`, question)
}

export function getCetTypes() {
  return adminRequest.get<any, ApiResult<string[]>>('/meta/cet-types')
}
