import { useState } from 'react'
import { useMutation } from '@tanstack/react-query'
import toast from 'react-hot-toast'
import api from '@/services/api'
import { useAuthStore } from '@/store/auth'
import { Spinner } from '@/components/ui/Spinner'
import { shortDate } from '@/utils/format'
import type { User } from '@/types'

export default function Profile() {
  const { user, setUser } = useAuthStore()
  const [form, setForm] = useState({
    fullName: user?.fullName ?? '',
    currentPassword: '',
    newPassword: '',
  })

  const mutation = useMutation({
    mutationFn: (data: typeof form) => api.put<User>('/users/me', data).then((r) => r.data),
    onSuccess: (updated) => {
      setUser(updated)
      toast.success('Profile updated')
      setForm((f) => ({ ...f, currentPassword: '', newPassword: '' }))
    },
    onError: (err: any) => toast.error(err.response?.data?.message ?? 'Update failed'),
  })

  function handleSubmit(e: React.FormEvent) {
    e.preventDefault()
    mutation.mutate(form)
  }

  return (
    <div className="max-w-lg space-y-6 animate-fade-in">
      <div>
        <h1 className="text-lg font-semibold text-gray-900">Profile</h1>
        <p className="text-sm text-gray-500 mt-0.5">Manage your account settings</p>
      </div>

      <div className="card p-5">
        <div className="flex items-center gap-4 mb-5 pb-5 border-b border-surface-100">
          <div className="w-12 h-12 rounded-full bg-brand-100 flex items-center justify-center text-brand-700 font-semibold text-lg">
            {user?.username?.[0]?.toUpperCase()}
          </div>
          <div>
            <p className="text-sm font-semibold text-gray-800">{user?.username}</p>
            <p className="text-xs text-gray-500">{user?.email}</p>
            <p className="text-xs text-gray-400 mt-0.5">Member since {shortDate(user?.createdAt ?? null)}</p>
          </div>
        </div>

        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label className="label" htmlFor="fullName">Full name</label>
            <input
              id="fullName"
              type="text"
              className="input"
              value={form.fullName}
              onChange={(e) => setForm({ ...form, fullName: e.target.value })}
              placeholder="Your full name"
            />
          </div>

          <div className="pt-2 border-t border-surface-100">
            <p className="text-xs font-medium text-gray-500 mb-3">Change password</p>
            <div className="space-y-3">
              <div>
                <label className="label" htmlFor="currentPassword">Current password</label>
                <input
                  id="currentPassword"
                  type="password"
                  className="input"
                  value={form.currentPassword}
                  onChange={(e) => setForm({ ...form, currentPassword: e.target.value })}
                  placeholder="Leave blank to keep current"
                  autoComplete="current-password"
                />
              </div>
              <div>
                <label className="label" htmlFor="newPassword">New password</label>
                <input
                  id="newPassword"
                  type="password"
                  className="input"
                  value={form.newPassword}
                  onChange={(e) => setForm({ ...form, newPassword: e.target.value })}
                  placeholder="Min 8 characters"
                  autoComplete="new-password"
                  minLength={8}
                />
              </div>
            </div>
          </div>

          <div className="flex justify-end pt-1">
            <button type="submit" className="btn-primary" disabled={mutation.isPending}>
              {mutation.isPending ? <Spinner size="sm" /> : 'Save changes'}
            </button>
          </div>
        </form>
      </div>

      <div className="card p-5">
        <h2 className="text-sm font-semibold text-gray-700 mb-3">Account info</h2>
        <dl className="space-y-2">
          {[
            { label: 'Role', value: user?.role },
            { label: 'Status', value: user?.active ? 'Active' : 'Inactive' },
            { label: 'User ID', value: user?.id },
          ].map(({ label, value }) => (
            <div key={label} className="flex justify-between text-sm">
              <dt className="text-gray-500">{label}</dt>
              <dd className="text-gray-700 font-medium truncate max-w-[200px]">{value}</dd>
            </div>
          ))}
        </dl>
      </div>
    </div>
  )
}
