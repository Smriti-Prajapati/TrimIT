import {
  AreaChart, Area, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer
} from 'recharts'
import { format, parseISO } from 'date-fns'

interface Props {
  data: { date: string; count: number }[]
}

export function ClickTrendChart({ data }: Props) {
  const formatted = data.map((d) => ({
    date: format(parseISO(d.date.split('T')[0]), 'MMM d'),
    clicks: d.count,
  }))

  return (
    <ResponsiveContainer width="100%" height={220}>
      <AreaChart data={formatted} margin={{ top: 4, right: 8, left: -20, bottom: 0 }}>
        <defs>
          <linearGradient id="clickGrad" x1="0" y1="0" x2="0" y2="1">
            <stop offset="0%" stopColor="#6272f3" stopOpacity={0.18} />
            <stop offset="100%" stopColor="#6272f3" stopOpacity={0} />
          </linearGradient>
        </defs>
        <CartesianGrid strokeDasharray="3 3" stroke="#e4e7f0" vertical={false} />
        <XAxis dataKey="date" tick={{ fontSize: 11, fill: '#9ca3af' }} axisLine={false} tickLine={false} />
        <YAxis tick={{ fontSize: 11, fill: '#9ca3af' }} axisLine={false} tickLine={false} allowDecimals={false} />
        <Tooltip
          contentStyle={{ borderRadius: 8, border: '1px solid #e4e7f0', boxShadow: 'none', fontSize: 12 }}
          labelStyle={{ color: '#6b7280' }}
          itemStyle={{ color: '#4f55e7' }}
        />
        <Area
          type="monotone"
          dataKey="clicks"
          stroke="#6272f3"
          strokeWidth={2}
          fill="url(#clickGrad)"
          dot={false}
        />
      </AreaChart>
    </ResponsiveContainer>
  )
}
