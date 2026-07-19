import api from './api'
import type { UrlAnalytics, UserDashboard, AdminDashboard } from '@/types'

export const analyticsService = {
  async getUrlAnalytics(urlId: string) {
    const res = await api.get<UrlAnalytics>(`/analytics/urls/${urlId}`)
    return res.data
  },

  async getUserDashboard() {
    const res = await api.get<UserDashboard>('/dashboard')
    return res.data
  },

  async getAdminDashboard() {
    const res = await api.get<AdminDashboard>('/dashboard/admin')
    return res.data
  },
}
