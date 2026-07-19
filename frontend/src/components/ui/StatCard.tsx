import { type LucideIcon } from 'lucide-react'
import { compactNumber } from '@/utils/format'

interface Props {
  label: string
  value: number | string
  icon: LucideIcon
  trend?: { value: number; label: string }
  color?: 'default' | 'brand' | 'green' | 'amber' | 'red'
}

const iconColors = {
  default: 'bg-surface-100 text-gray-500',
  brand: 'bg-brand-50 text-brand-600',
  green: 'bg-emerald-50 text-emerald-600',
  amber: 'bg-amber-50 text-amber-600',
  red: 'bg-red-50 text-red-600',
}

export function StatCard({ label, value, icon: Icon, trend, color = 'default' }: Props) {
  const displayValue = typeof value === 'number' ? compactNumber(value) : value

  return (
    <div className="stat-card animate-fade-in">
      <div className="flex items-start justify-between">
        <div>
          <p className="text-xs font-medium text-gray-500 uppercase tracking-wide">{label}</p>
          <p className="text-2xl font-semibold text-gray-900 mt-1">{displayValue}</p>
          {trend && (
            <p className="text-xs text-gray-500 mt-0.5">
              <span className={trend.value >= 0 ? 'text-emerald-600' : 'text-red-500'}>
                {trend.value >= 0 ? '+' : ''}{trend.value}
              </span>
              {' '}{trend.label}
            </p>
          )}
        </div>
        <div className={`w-10 h-10 rounded-lg flex items-center justify-center shrink-0 ${iconColors[color]}`}>
          <Icon className="w-5 h-5" />
        </div>
      </div>
    </div>
  )
}
