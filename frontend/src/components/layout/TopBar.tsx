import { LogOut, User } from 'lucide-react'
import { useNavigate } from 'react-router-dom'
import { useAuthStore } from '@/store/auth'

export function TopBar() {
  const { user, logout } = useAuthStore()
  const navigate = useNavigate()

  function handleLogout() {
    logout()
    navigate('/login')
  }

  return (
    <header className="h-14 bg-white border-b border-surface-200 flex items-center justify-between px-6 shrink-0">
      <div />
      <div className="flex items-center gap-3">
        <div className="flex items-center gap-2 text-sm text-gray-600">
          <div className="w-7 h-7 rounded-full bg-brand-100 flex items-center justify-center">
            <User className="w-3.5 h-3.5 text-brand-700" />
          </div>
          <span className="font-medium text-gray-700">{user?.username}</span>
        </div>
        <button onClick={handleLogout} className="btn-ghost p-1.5 text-gray-400 hover:text-gray-600" aria-label="Log out">
          <LogOut className="w-4 h-4" />
        </button>
      </div>
    </header>
  )
}
