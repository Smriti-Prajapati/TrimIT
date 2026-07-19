import { clsx } from 'clsx'
import type { UrlStatus } from '@/types'

interface Props {
  status: UrlStatus
}

const variants: Record<UrlStatus, string> = {
  ACTIVE: 'badge-green',
  DISABLED: 'badge-gray',
  EXPIRED: 'badge-yellow',
}

const labels: Record<UrlStatus, string> = {
  ACTIVE: 'Active',
  DISABLED: 'Disabled',
  EXPIRED: 'Expired',
}

export function StatusBadge({ status }: Props) {
  return <span className={clsx('badge', variants[status])}>{labels[status]}</span>
}
