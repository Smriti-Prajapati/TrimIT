import api from './api'
import type { AuthResponse, User } from '@/types'

export const authService = {
  async register(data: { email: string; username: string; password: string; fullName?: string }) {
    const res = await api.post<AuthResponse>('/auth/register', data)
    return res.data
  },

  async login(data: { email: string; password: string }) {
    const res = await api.post<AuthResponse>('/auth/login', data)
    return res.data
  },

  async getMe() {
    const res = await api.get<User>('/auth/me')
    return res.data
  },
}
