import api from './api'
import type { PagedResponse, ShortUrl } from '@/types'

export const urlService = {
  async create(data: { originalUrl: string; title?: string; customAlias?: string; expiresAt?: string }) {
    const res = await api.post<ShortUrl>('/urls', data)
    return res.data
  },

  async list(params: { page?: number; size?: number; sort?: string } = {}) {
    const res = await api.get<PagedResponse<ShortUrl>>('/urls', { params })
    return res.data
  },

  async search(params: { q?: string; status?: string; page?: number; size?: number }) {
    const res = await api.get<PagedResponse<ShortUrl>>('/urls/search', { params })
    return res.data
  },

  async getById(id: string) {
    const res = await api.get<ShortUrl>(`/urls/${id}`)
    return res.data
  },

  async update(id: string, data: { originalUrl?: string; title?: string; expiresAt?: string }) {
    const res = await api.put<ShortUrl>(`/urls/${id}`, data)
    return res.data
  },

  async disable(id: string) {
    const res = await api.patch<ShortUrl>(`/urls/${id}/disable`)
    return res.data
  },

  async enable(id: string) {
    const res = await api.patch<ShortUrl>(`/urls/${id}/enable`)
    return res.data
  },

  async delete(id: string) {
    await api.delete(`/urls/${id}`)
  },

  getQrUrl(id: string) {
    return `/api/urls/${id}/qr`
  },
}
