import { request, type ApiResponse } from './request'

export interface FeedbackItem {
  id: number
  taskId: string
  rating: string
  comment: string
}

export async function submitFeedback(taskId: string, rating: string, comment?: string) {
  const resp = await request.post<ApiResponse<FeedbackItem>>('/feedback', { taskId, rating, comment })
  return resp.data.data
}

export async function getFeedbackStats(taskId: string) {
  const resp = await request.get<ApiResponse<{ useful: number; useless: number }>>(`/feedback/stats/${taskId}`)
  return resp.data.data
}
