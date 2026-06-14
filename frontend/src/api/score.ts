import { request, type ApiResponse } from './request'

export async function scoreContent(content: string, contentType: string) {
  const resp = await request.post<ApiResponse<Record<string, any>>>('/score', { content, contentType })
  return resp.data.data
}
