import { useQuery } from '@tanstack/react-query'
import { Link2, MousePointerClick, Clock, TrendingUp, AlertTriangle } from 'lucide-react'
import { analyticsService } from '@/services/analytics.service'
import { StatCard } from '@/components/ui/StatCard'
import { Spinner } from '@/components/ui/Spinner'
import { EmptyState } from '@/components/ui/EmptyState'
import { StatusBadge } from '@/components/ui/Badge'
import { relativeTime, truncate } from '@/utils/format'

export default function Dashboard() {
  const { data, isLoading, isError } = useQuery({
    queryKey: ['dashboard'],
    queryFn: analyticsService.getUserDashboard,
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
        title="Failed to load dashboard"
        description="There was a problem fetching your data. Please try again."
      />
    )
  }

  return (
    <div className="space-y-6 animate-fade-in">
      <div>
        <h1 className="text-lg font-semibold text-gray-900">Dashboard</h1>
        <p className="text-sm text-gray-500 mt-0.5">An overview of your activity</p>
      </div>

      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard label="Total Links" value={data.totalUrls} icon={Link2} color="brand" />
        <StatCard label="Total Clicks" value={data.totalClicks} icon={MousePointerClick} color="green" />
        <StatCard label="Active Links" value={data.activeUrls} icon={TrendingUp} color="green" />
        <StatCard label="Today's Clicks" value={data.todayClicks} icon={Clock} color="brand" />
      </div>

      <div className="grid lg:grid-cols-2 gap-6">
        <div className="card p-5">
          <h2 className="text-sm font-semibold text-gray-700 mb-4">Recent URLs</h2>
          {data.recentUrls.length === 0 ? (
            <EmptyState icon={Link2} title="No links yet" description="Create your first short link to get started." />
          ) : (
            <div className="space-y-2">
              {data.recentUrls.map((url) => (
                <div key={url.id} className="flex items-center justify-between py-2 border-b border-surface-100 last:border-0">
                  <div>
                    <p className="text-sm font-medium text-brand-600">{url.shortCode}</p>
                    <p className="text-xs text-gray-400">{truncate(url.originalUrl, 45)}</p>
                  </div>
                  <div className="flex items-center gap-3 text-right">
                    <StatusBadge status={url.status} />
                    <span className="text-xs text-gray-400">{relativeTime(url.createdAt)}</span>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>

        <div className="card p-5">
          <h2 className="text-sm font-semibold text-gray-700 mb-4">Summary</h2>
          <div className="space-y-3">
            {[
              { label: 'Active', value: data.activeUrls, color: 'text-emerald-600' },
              { label: 'Expired', value: data.expiredUrls, color: 'text-amber-600' },
              { label: 'Disabled', value: data.disabledUrls, color: 'text-gray-500' },
              { label: 'Clicks this week', value: data.weekClicks, color: 'text-brand-600' },
            ].map(({ label, value, color }) => (
              <div key={label} className="flex items-center justify-between">
                <span className="text-sm text-gray-500">{label}</span>
                <span className={`text-sm font-semibold ${color}`}>{value}</span>
              </div>
            ))}
          </div>
          {data.mostClickedLink && (
            <div className="mt-4 pt-4 border-t border-surface-100">
              <p className="text-xs text-gray-400 mb-1">Most clicked</p>
              <p className="text-sm font-medium text-brand-600">{data.mostClickedLink.shortCode}</p>
              <p className="text-xs text-gray-500">{data.mostClickedLink.totalClicks} clicks</p>
            </div>
          )}
        </div>
      </div>
    </div>
  )
}
