import { Copy, ExternalLink, Trash2, PauseCircle, PlayCircle, BarChart2, QrCode } from 'lucide-react'
import toast from 'react-hot-toast'
import { StatusBadge } from '@/components/ui/Badge'
import type { ShortUrl } from '@/types'
import { relativeTime, truncate } from '@/utils/format'
import { compactNumber } from '@/utils/format'

interface Props {
  urls: ShortUrl[]
  onDelete: (url: ShortUrl) => void
  onToggleStatus: (url: ShortUrl) => void
  onViewAnalytics: (url: ShortUrl) => void
  onDownloadQr: (url: ShortUrl) => void
}

export function UrlTable({ urls, onDelete, onToggleStatus, onViewAnalytics, onDownloadQr }: Props) {
  function copyToClipboard(text: string) {
    navigator.clipboard.writeText(text)
    toast.success('Copied to clipboard')
  }

  return (
    <div className="overflow-x-auto">
      <table className="w-full text-sm">
        <thead>
          <tr className="border-b border-surface-200">
            <th className="text-left text-xs font-medium text-gray-500 pb-3 pr-4">Link</th>
            <th className="text-left text-xs font-medium text-gray-500 pb-3 pr-4">Status</th>
            <th className="text-right text-xs font-medium text-gray-500 pb-3 pr-4">Clicks</th>
            <th className="text-left text-xs font-medium text-gray-500 pb-3 pr-4">Created</th>
            <th className="text-right text-xs font-medium text-gray-500 pb-3">Actions</th>
          </tr>
        </thead>
        <tbody className="divide-y divide-surface-100">
          {urls.map((url) => (
            <tr key={url.id} className="group hover:bg-surface-50 transition-colors duration-100">
              <td className="py-3 pr-4">
                <div className="flex flex-col">
                  <div className="flex items-center gap-1.5">
                    <a
                      href={url.shortUrl}
                      target="_blank"
                      rel="noreferrer"
                      className="text-brand-600 font-medium hover:underline"
                    >
                      {url.shortCode}
                    </a>
                    <button
                      onClick={() => copyToClipboard(url.shortUrl)}
                      className="opacity-0 group-hover:opacity-100 p-0.5 rounded text-gray-400 hover:text-gray-600 transition-opacity"
                      aria-label="Copy short URL"
                    >
                      <Copy className="w-3 h-3" />
                    </button>
                  </div>
                  <span className="text-xs text-gray-400 mt-0.5">
                    {truncate(url.originalUrl, 55)}
                  </span>
                </div>
              </td>
              <td className="py-3 pr-4">
                <StatusBadge status={url.status} />
              </td>
              <td className="py-3 pr-4 text-right font-medium text-gray-700">
                {compactNumber(url.totalClicks)}
              </td>
              <td className="py-3 pr-4 text-gray-500 whitespace-nowrap">
                {relativeTime(url.createdAt)}
              </td>
              <td className="py-3">
                <div className="flex items-center justify-end gap-0.5 opacity-0 group-hover:opacity-100 transition-opacity">
                  <button
                    onClick={() => onViewAnalytics(url)}
                    className="btn-ghost p-1.5"
                    aria-label="View analytics"
                  >
                    <BarChart2 className="w-4 h-4" />
                  </button>
                  <button
                    onClick={() => onDownloadQr(url)}
                    className="btn-ghost p-1.5"
                    aria-label="Download QR code"
                  >
                    <QrCode className="w-4 h-4" />
                  </button>
                  <a
                    href={url.originalUrl}
                    target="_blank"
                    rel="noreferrer"
                    className="btn-ghost p-1.5"
                    aria-label="Open original URL"
                  >
                    <ExternalLink className="w-4 h-4" />
                  </a>
                  {url.status !== 'EXPIRED' && (
                    <button
                      onClick={() => onToggleStatus(url)}
                      className="btn-ghost p-1.5"
                      aria-label={url.status === 'ACTIVE' ? 'Disable' : 'Enable'}
                    >
                      {url.status === 'ACTIVE'
                        ? <PauseCircle className="w-4 h-4 text-amber-500" />
                        : <PlayCircle className="w-4 h-4 text-emerald-500" />
                      }
                    </button>
                  )}
                  <button
                    onClick={() => onDelete(url)}
                    className="btn-ghost p-1.5 text-red-400 hover:text-red-600"
                    aria-label="Delete"
                  >
                    <Trash2 className="w-4 h-4" />
                  </button>
                </div>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
