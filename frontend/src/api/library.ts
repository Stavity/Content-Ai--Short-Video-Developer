import { request, type ApiResponse } from './request'

export interface SavedItem {
  id: number
  taskId: string
  itemType: string
  sectionTitle: string
  title: string
  content: string
  tags: string
}

export async function saveItem(data: { taskId: string; sectionTitle?: string; title?: string; content?: string; itemType?: string; tags?: string }) {
  const resp = await request.post<ApiResponse<SavedItem>>('/library/items', data)
  return resp.data.data
}

export async function listItems(limit = 20, itemType?: string) {
  const resp = await request.get<ApiResponse<SavedItem[]>>('/library/items', { params: { limit, itemType } })
  return resp.data.data
}

export async function deleteItem(taskId: string, sectionTitle?: string) {
  const params = sectionTitle ? { sectionTitle } : undefined
  await request.delete(`/library/items/${taskId}`, { params })
}

export async function isItemSaved(taskId: string, sectionTitle?: string): Promise<boolean> {
  const params = sectionTitle ? { sectionTitle } : undefined
  const resp = await request.get<ApiResponse<boolean>>(`/library/items/${taskId}/saved`, { params })
  return resp.data.data
}
