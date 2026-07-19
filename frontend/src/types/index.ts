export interface User {
  id: string
  email: string
  username: string
  fullName: string | null
  role: 'USER' | 'ADMIN'
  active: boolean
  createdAt: string
}

export interface AuthResponse {
  accessToken: string
  tokenType: string
  expiresIn: number
  user: User
}

export interface ShortUrl {
  id: string
  originalUrl: string
  shortCode: string
  customAlias: string | null
  shortUrl: string
  title: string | null
  status: 'ACTIVE' | 'DISABLED' | 'EXPIRED'
  totalClicks: number
  expiresAt: string | null
  lastAccessedAt: string | null
  createdAt: string
  updatedAt: string
}

export interface PagedResponse<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
  last: boolean
}

export interface UrlAnalytics {
  urlId: string
  shortCode: string
  originalUrl: string
  totalClicks: number
  todayClicks: number
  weekClicks: number
  monthClicks: number
  lastAccessedAt: string | null
  browserBreakdown: { name: string; count: number }[]
  deviceBreakdown: { name: string; count: number }[]
  osBreakdown: { name: string; count: number }[]
  dailyClicks: { date: string; count: number }[]
  clicksByDayOfWeek: { day: string; count: number }[]
}

export interface UserDashboard {
  totalUrls: number
  activeUrls: number
  expiredUrls: number
  disabledUrls: number
  totalClicks: number
  todayClicks: number
  weekClicks: number
  mostClickedLink: ShortUrl | null
  recentUrls: ShortUrl[]
}

export interface AdminDashboard {
  totalUsers: number
  totalUrls: number
  totalRedirects: number
  newUsersThisWeek: number
  newUrlsThisWeek: number
  redirectsThisWeek: number
  topUsers: { userId: string; username: string; email: string; urlCount: number }[]
  topLinks: ShortUrl[]
  recentRegistrations: User[]
  platformGrowth: { date: string; count: number }[]
}

export interface ApiError {
  status: number
  error: string
  message: string
  path: string
  timestamp: string
  violations?: { field: string; message: string }[]
}

export type UrlStatus = 'ACTIVE' | 'DISABLED' | 'EXPIRED'
