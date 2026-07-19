import { useQuery } from '@tanstack/react-query'
import { Users, Link2, MousePointerClick, TrendingUp, AlertTriangle } from 'lucide-react'
import { analyticsService } from '@/services/analytics.service'
import { StatCard } from '@/components/ui/StatCard'
import { Spinner } from '@/components/ui/Spinner'
import { EmptyState } from '@/components/ui/EmptyState'
import { ClickTrendChart } from '@/components/charts/ClickTrendChart'
import { shortDate, truncate, compactNumber } from '@/utils/format'

export default function AdminDashboard() {
  const { data, isLoading, isError } = useQuery({
    queryKey: ['admin-dashboard'],
    queryFn: analyticsService.getAdminDashboard,
  })

  if (isLoading) {
    return (
      <div className="flex items-center justify-center h-64">
        <Spinner size="lg" />
      </div>
    )
  }

  if (isError || !data) {
    return (
      <EmptyState
        icon={AlertTriangle}
        title="Failed to load admin dashboard"
        description="You may not have access to this page."
      />
    )
  }

  return (
    <div className="space-y-6 animate-fade-in">
      <div>
        <h1 className="text-lg font-semibold text-gray-900">Admin Overview</h1>
        <p className="text-sm text-gray-500 mt-0.5">Platform-wide statistics and activity</p>
      </div>

      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard label="Total Users" value={data.totalUsers} icon={Users} color="brand"
          trend={{ value: data.newUsersThisWeek, label: 'this week' }} />
        <StatCard label="Total URLs" value={data.totalUrls} icon={Link2} color="green"
          trend={{ value: data.newUrlsThisWeek, label: 'this week' }} />
        <StatCard label="Total Redirects" value={data.totalRedirects} icon={MousePointerClick} color="amber" />
        <StatCard label="Redirects This Week" value={data.redirectsThisWeek} icon={TrendingUp} color="green" />
      </div>

      {data.platformGrowth.length > 0 && (
        <div className="card p-5">
          <h2 className="text-sm font-semibold text-gray-700 mb-4">Platform click activity (last 30 days)</h2>
          <ClickTrendChart data={data.platformGrowth} />
        </div>
      )}

      <div className="grid lg:grid-cols-2 gap-6">
        <div className="card p-5">
          <h2 className="text-sm font-semibold text-gray-700 mb-4">Top users by links</h2>
          {data.topUsers.length === 0 ? (
            <p className="text-sm text-gray-400">No data yet</p>
          ) : (
            <div className="space-y-2">
              {data.topUsers.map((u, i) => (
                <div key={u.userId} className="flex items-center justify-between py-2 border-b border-surface-100 last:border-0">
                  <div className="flex items-center gap-3">
                    <span className="text-xs text-gray-400 w-4">{i + 1}</span>
                    <div>
                      <p className="text-sm font-medium text-gray-800">{u.username}</p>
                      <p className="text-xs text-gray-400">{u.email}</p>
                    </div>
                  </div>
                  <span className="text-sm font-semibold text-brand-600">{compactNumber(u.urlCount)} links</span>
                </div>
              ))}
            </div>
          )}
        </div>

        <div className="card p-5">
          <h2 className="text-sm font-semibold text-gray-700 mb-4">Top links by clicks</h2>
          {data.topLinks.length === 0 ? (
            <p className="text-sm text-gray-400">No data yet</p>
          ) : (
            <div className="space-y-2">
              {data.topLinks.map((link, i) => (
                <div key={link.id} className="flex items-center justify-between py-2 border-b border-surface-100 last:border-0">
                  <div className="flex items-center gap-3">
                    <span className="text-xs text-gray-400 w-4">{i + 1}</span>
                    <div>
                      <p className="text-sm font-medium text-brand-600">{link.shortCode}</p>
                      <p className="text-xs text-gray-400">{truncate(link.originalUrl, 40)}</p>
                    </div>
                  </div>
                  <span className="text-sm font-semibold text-gray-700">{compactNumber(link.totalClicks)}</span>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>

      <div className="card p-5">
        <h2 className="text-sm font-semibold text-gray-700 mb-4">Recent registrations</h2>
        {data.recentRegistrations.length === 0 ? (
          <p className="text-sm text-gray-400">No recent registrations</p>
        ) : (
          <table className="w-full text-sm">
            <thead>
              <tr className="border-b border-surface-200">
                <th className="text-left text-xs font-medium text-gray-500 pb-2">User</th>
                <th className="text-left text-xs font-medium text-gray-500 pb-2">Email</th>
                <th className="text-left text-xs font-medium text-gray-500 pb-2">Role</th>
                <th className="text-left text-xs font-medium text-gray-500 pb-2">Joined</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-surface-100">
              {data.recentRegistrations.map((u) => (
                <tr key={u.id}>
                  <td className="py-2.5 font-medium text-gray-800">{u.username}</td>
                  <td className="py-2.5 text-gray-500">{u.email}</td>
                  <td className="py-2.5">
                    <span className={u.role === 'ADMIN' ? 'badge badge-red' : 'badge badge-gray'}>{u.role}</span>
                  </td>
                  <td className="py-2.5 text-gray-400">{shortDate(u.createdAt)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  )
}
