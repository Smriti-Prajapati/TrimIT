import { useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { useQuery } from '@tanstack/react-query'
import { BarChart2, AlertTriangle } from 'lucide-react'
import { analyticsService } from '@/services/analytics.service'
import { urlService } from '@/services/url.service'
import { ClickTrendChart } from '@/components/charts/ClickTrendChart'
import { BreakdownChart } from '@/components/charts/BreakdownChart'
import { StatCard } from '@/components/ui/StatCard'
import { Spinner } from '@/components/ui/Spinner'
import { EmptyState } from '@/components/ui/EmptyState'
import { fullDate } from '@/utils/format'
import { MousePointerClick, Calendar } from 'lucide-react'

export default function Analytics() {
  const [searchParams] = useSearchParams()
  const preselectedId = searchParams.get('urlId') ?? ''
  const [selectedUrlId, setSelectedUrlId] = useState(preselectedId)

  const { data: urlsData } = useQuery({
    queryKey: ['urls-list-analytics'],
    queryFn: () => urlService.list({ size: 100 }),
  })

  const { data: analytics, isLoading, isError } = useQuery({
    queryKey: ['analytics', selectedUrlId],
    queryFn: () => analyticsService.getUrlAnalytics(selectedUrlId),
    enabled: !!selectedUrlId,
  })

  return (
    <div className="space-y-5 animate-fade-in">
      <div>
        <h1 className="text-lg font-semibold text-gray-900">Analytics</h1>
        <p className="text-sm text-gray-500 mt-0.5">Deep dive into link performance</p>
      </div>

      <div>
        <label className="label" htmlFor="urlSelect">Select a link</label>
        <select
          id="urlSelect"
          className="input max-w-xs"
          value={selectedUrlId}
          onChange={(e) => setSelectedUrlId(e.target.value)}
        >
          <option value="">Choose a link…</option>
          {urlsData?.content.map((url) => (
            <option key={url.id} value={url.id}>
              {url.shortCode} — {url.originalUrl.slice(0, 50)}
            </option>
          ))}
        </select>
      </div>

      {!selectedUrlId && (
        <EmptyState icon={BarChart2} title="Select a link" description="Choose a short link above to view its analytics." />
      )}

      {selectedUrlId && isLoading && (
        <div className="flex justify-center py-16">
          <Spinner size="lg" />
        </div>
      )}

      {selectedUrlId && isError && (
        <EmptyState icon={AlertTriangle} title="Failed to load analytics" description="Please try again later." />
      )}

      {analytics && (
        <div className="space-y-5">
          <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
            <StatCard label="Total Clicks" value={analytics.totalClicks} icon={MousePointerClick} color="brand" />
            <StatCard label="Today" value={analytics.todayClicks} icon={Calendar} color="green" />
            <StatCard label="This Week" value={analytics.weekClicks} icon={Calendar} color="brand" />
            <StatCard label="This Month" value={analytics.monthClicks} icon={Calendar} color="amber" />
          </div>

          <div className="card p-5">
            <h2 className="text-sm font-semibold text-gray-700 mb-1">Click trend (last 30 days)</h2>
            {analytics.lastAccessedAt && (
              <p className="text-xs text-gray-400 mb-4">Last accessed {fullDate(analytics.lastAccessedAt)}</p>
            )}
            {analytics.dailyClicks.length === 0 ? (
              <p className="text-sm text-gray-400 py-8 text-center">No click data yet</p>
            ) : (
              <ClickTrendChart data={analytics.dailyClicks} />
            )}
          </div>

          <div className="grid lg:grid-cols-3 gap-5">
            <div className="card p-5">
              <h2 className="text-sm font-semibold text-gray-700 mb-4">Browsers</h2>
              {analytics.browserBreakdown.length === 0
                ? <p className="text-sm text-gray-400">No data</p>
                : <BreakdownChart data={analytics.browserBreakdown} />
              }
            </div>
            <div className="card p-5">
              <h2 className="text-sm font-semibold text-gray-700 mb-4">Devices</h2>
              {analytics.deviceBreakdown.length === 0
                ? <p className="text-sm text-gray-400">No data</p>
                : <BreakdownChart data={analytics.deviceBreakdown} color="#10b981" />
              }
            </div>
            <div className="card p-5">
              <h2 className="text-sm font-semibold text-gray-700 mb-4">Operating Systems</h2>
              {analytics.osBreakdown.length === 0
                ? <p className="text-sm text-gray-400">No data</p>
                : <BreakdownChart data={analytics.osBreakdown} color="#f59e0b" />
              }
            </div>
          </div>

          {analytics.clicksByDayOfWeek.length > 0 && (
            <div className="card p-5">
              <h2 className="text-sm font-semibold text-gray-700 mb-4">Clicks by day of week</h2>
              <BreakdownChart data={analytics.clicksByDayOfWeek.map((d) => ({ name: d.day, count: d.count }))} />
            </div>
          )}
        </div>
      )}
    </div>
  )
}
