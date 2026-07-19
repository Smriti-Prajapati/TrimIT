import { NavLink } from 'react-router-dom'
import { LayoutDashboard, Link2, BarChart2, Settings, ShieldCheck } from 'lucide-react'
import { clsx } from 'clsx'
import { useAuthStore } from '@/store/auth'

const navItems = [
  { to: '/dashboard', icon: LayoutDashboard, label: 'Dashboard' },
  { to: '/urls', icon: Link2, label: 'My URLs' },
  { to: '/analytics', icon: BarChart2, label: 'Analytics' },
  { to: '/profile', icon: Settings, label: 'Profile' },
]

export function Sidebar() {
  const user = useAuthStore((s) => s.user)

  return (
    <aside className="w-56 shrink-0 bg-white border-r border-surface-200 flex flex-col">
      <div className="h-14 flex items-center px-5 border-b border-surface-200">
        <span className="text-base font-semibold text-brand-700 tracking-tight">TrimIT</span>
      </div>

      <nav className="flex-1 px-3 py-4 space-y-0.5">
        {navItems.map(({ to, icon: Icon, label }) => (
          <NavLink
            key={to}
            to={to}
            className={({ isActive }) =>
              clsx(
                'flex items-center gap-2.5 px-3 py-2 rounded-lg text-sm font-medium transition-colors duration-100',
                isActive
                  ? 'bg-brand-50 text-brand-700'
                  : 'text-gray-600 hover:bg-surface-100 hover:text-gray-800'
              )
            }
          >
            <Icon className="w-4 h-4 shrink-0" />
            {label}
          </NavLink>
        ))}

        {user?.role === 'ADMIN' && (
          <NavLink
            to="/admin"
            className={({ isActive }) =>
              clsx(
                'flex items-center gap-2.5 px-3 py-2 rounded-lg text-sm font-medium transition-colors duration-100',
                isActive
                  ? 'bg-brand-50 text-brand-700'
                  : 'text-gray-600 hover:bg-surface-100 hover:text-gray-800'
              )
            }
          >
            <ShieldCheck className="w-4 h-4 shrink-0" />
            Admin
          </NavLink>
        )}
      </nav>

      <div className="px-4 py-3 border-t border-surface-200">
        <p className="text-xs text-gray-400 truncate">{user?.email}</p>
      </div>
    </aside>
  )
}
