import { request, type ApiResponse } from './request'

export interface RecommendQuestion {
  question: string
  scenario: string
}

export interface NextAction {
  type: string
  message: string
  scenario: string
}

export async function getRecommendedQuestions() {
  const resp = await request.get<ApiResponse<RecommendQuestion[]>>('/recommend/questions')
  return resp.data.data
}

export async function getNextAction() {
  const resp = await request.get<ApiResponse<NextAction>>('/recommend/next-action')
  return resp.data.data
}
