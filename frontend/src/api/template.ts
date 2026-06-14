import { request, type ApiResponse } from './request'

export interface TemplateItem {
  id: number
  category: string
  title: string
  description: string
  content: string
  usageCount: number
  premium: boolean
}

export async function listTemplates(category?: string) {
  const resp = await request.get<ApiResponse<TemplateItem[]>>('/templates', { params: { category } })
  return resp.data.data
}

export async function getTemplate(id: number) {
  const resp = await request.get<ApiResponse<TemplateItem>>(`/templates/${id}`)
  return resp.data.data
}
