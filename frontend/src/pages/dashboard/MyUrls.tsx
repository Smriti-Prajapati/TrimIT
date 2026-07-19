import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { Plus, Search, Link2 } from 'lucide-react'
import toast from 'react-hot-toast'
import { urlService } from '@/services/url.service'
import { UrlTable } from '@/components/tables/UrlTable'
import { Modal } from '@/components/ui/Modal'
import { Pagination } from '@/components/ui/Pagination'
import { Spinner } from '@/components/ui/Spinner'
import { EmptyState } from '@/components/ui/EmptyState'
import { useDebounce } from '@/hooks/useDebounce'
import type { ShortUrl } from '@/types'
import { useNavigate } from 'react-router-dom'

export default function MyUrls() {
  const queryClient = useQueryClient()
  const navigate = useNavigate()

  const [page, setPage] = useState(0)
  const [query, setQuery] = useState('')
  const [statusFilter, setStatusFilter] = useState('')
  const [createOpen, setCreateOpen] = useState(false)
  const [deleteTarget, setDeleteTarget] = useState<ShortUrl | null>(null)
  const [createForm, setCreateForm] = useState({ originalUrl: '', title: '', customAlias: '', expiresAt: '' })

  const debouncedQuery = useDebounce(query, 350)

  const isSearching = debouncedQuery || statusFilter

  const { data, isLoading } = useQuery({
    queryKey: ['urls', page, debouncedQuery, statusFilter],
    queryFn: () =>
      isSearching
        ? urlService.search({ q: debouncedQuery, status: statusFilter, page, size: 10 })
        : urlService.list({ page, size: 10, sort: 'createdAt' }),
  })

  const createMutation = useMutation({
    mutationFn: urlService.create,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['urls'] })
      queryClient.invalidateQueries({ queryKey: ['dashboard'] })
      toast.success('Short link created')
      setCreateOpen(false)
      setCreateForm({ originalUrl: '', title: '', customAlias: '', expiresAt: '' })
    },
    onError: (err: any) => toast.error(err.response?.data?.message ?? 'Failed to create link'),
  })

  const toggleMutation = useMutation({
    mutationFn: (url: ShortUrl) =>
      url.status === 'ACTIVE' ? urlService.disable(url.id) : urlService.enable(url.id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['urls'] })
      toast.success('Status updated')
    },
    onError: (err: any) => toast.error(err.response?.data?.message ?? 'Failed to update status'),
  })

  const deleteMutation = useMutation({
    mutationFn: (id: string) => urlService.delete(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['urls'] })
      queryClient.invalidateQueries({ queryKey: ['dashboard'] })
      toast.success('Link deleted')
      setDeleteTarget(null)
    },
    onError: () => toast.error('Failed to delete link'),
  })

  function handleCreateSubmit(e: React.FormEvent) {
    e.preventDefault()
    createMutation.mutate({
      originalUrl: createForm.originalUrl,
      title: createForm.title || undefined,
      customAlias: createForm.customAlias || undefined,
      expiresAt: createForm.expiresAt || undefined,
    })
  }

  function handleDownloadQr(url: ShortUrl) {
    const a = document.createElement('a')
    a.href = urlService.getQrUrl(url.id)
    a.download = `qr-${url.shortCode}.png`
    a.click()
  }

  return (
    <div className="space-y-5 animate-fade-in">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-lg font-semibold text-gray-900">My URLs</h1>
          <p className="text-sm text-gray-500 mt-0.5">
            {data ? `${data.totalElements} links total` : 'Manage your short links'}
          </p>
        </div>
        <button onClick={() => setCreateOpen(true)} className="btn-primary">
          <Plus className="w-4 h-4" />
          New link
        </button>
      </div>

      <div className="flex items-center gap-3">
        <div className="relative flex-1 max-w-sm">
          <Search className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400" />
          <input
            className="input pl-9"
            placeholder="Search links…"
            value={query}
            onChange={(e) => { setQuery(e.target.value); setPage(0) }}
          />
        </div>
        <select
          className="input w-36"
          value={statusFilter}
          onChange={(e) => { setStatusFilter(e.target.value); setPage(0) }}
        >
          <option value="">All statuses</option>
          <option value="ACTIVE">Active</option>
          <option value="DISABLED">Disabled</option>
          <option value="EXPIRED">Expired</option>
        </select>
      </div>

      <div className="card p-5">
        {isLoading ? (
          <div className="flex justify-center py-12">
            <Spinner />
          </div>
        ) : !data?.content.length ? (
          <EmptyState
            icon={Link2}
            title="No links found"
            description={isSearching ? 'Try adjusting your search or filters.' : 'Create your first short link to get started.'}
            action={
              !isSearching ? (
                <button onClick={() => setCreateOpen(true)} className="btn-primary">
                  <Plus className="w-4 h-4" /> New link
                </button>
              ) : undefined
            }
          />
        ) : (
          <>
            <UrlTable
              urls={data.content}
              onDelete={setDeleteTarget}
              onToggleStatus={(url) => toggleMutation.mutate(url)}
              onViewAnalytics={(url) => navigate(`/analytics?urlId=${url.id}`)}
              onDownloadQr={handleDownloadQr}
            />
            <Pagination page={data.page} totalPages={data.totalPages} onPageChange={setPage} />
          </>
        )}
      </div>

      <Modal open={createOpen} onClose={() => setCreateOpen(false)} title="Create short link">
        <form onSubmit={handleCreateSubmit} className="space-y-4">
          <div>
            <label className="label" htmlFor="originalUrl">Destination URL</label>
            <input
              id="originalUrl"
              type="url"
              className="input"
              placeholder="https://example.com/long-url"
              value={createForm.originalUrl}
              onChange={(e) => setCreateForm({ ...createForm, originalUrl: e.target.value })}
              required
            />
          </div>
          <div>
            <label className="label" htmlFor="title">Title (optional)</label>
            <input
              id="title"
              type="text"
              className="input"
              placeholder="My awesome link"
              value={createForm.title}
              onChange={(e) => setCreateForm({ ...createForm, title: e.target.value })}
            />
          </div>
          <div>
            <label className="label" htmlFor="customAlias">Custom alias (optional)</label>
            <input
              id="customAlias"
              type="text"
              className="input"
              placeholder="my-link"
              value={createForm.customAlias}
              onChange={(e) => setCreateForm({ ...createForm, customAlias: e.target.value })}
            />
          </div>
          <div>
            <label className="label" htmlFor="expiresAt">Expiry date (optional)</label>
            <input
              id="expiresAt"
              type="datetime-local"
              className="input"
              value={createForm.expiresAt}
              onChange={(e) => setCreateForm({ ...createForm, expiresAt: e.target.value })}
            />
          </div>
          <div className="flex justify-end gap-2 pt-1">
            <button type="button" onClick={() => setCreateOpen(false)} className="btn-secondary">
              Cancel
            </button>
            <button type="submit" className="btn-primary" disabled={createMutation.isPending}>
              {createMutation.isPending ? <Spinner size="sm" /> : 'Create link'}
            </button>
          </div>
        </form>
      </Modal>

      <Modal open={!!deleteTarget} onClose={() => setDeleteTarget(null)} title="Delete link" size="sm">
        <p className="text-sm text-gray-600 mb-5">
          Are you sure you want to delete <span className="font-medium text-gray-800">{deleteTarget?.shortCode}</span>?
          This action cannot be undone.
        </p>
        <div className="flex justify-end gap-2">
          <button onClick={() => setDeleteTarget(null)} className="btn-secondary">Cancel</button>
          <button
            onClick={() => deleteTarget && deleteMutation.mutate(deleteTarget.id)}
            className="btn-danger"
            disabled={deleteMutation.isPending}
          >
            {deleteMutation.isPending ? <Spinner size="sm" /> : 'Delete'}
          </button>
        </div>
      </Modal>
    </div>
  )
}
