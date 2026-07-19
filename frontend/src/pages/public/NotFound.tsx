import { Link } from 'react-router-dom'
import { useAuthStore } from '@/store/auth'

export default function NotFound() {
  const isAuthenticated = useAuthStore((s) => s.isAuthenticated)

  return (
    <div className="min-h-screen bg-surface-50 flex items-center justify-center p-4">
      <div className="text-center">
        <p className="text-7xl font-bold text-brand-100 select-none">404</p>
        <h1 className="text-xl font-semibold text-gray-800 mt-2">Page not found</h1>
        <p className="text-sm text-gray-500 mt-1 max-w-xs mx-auto">
          The page you're looking for doesn't exist or has been moved.
        </p>
        <Link
          to={isAuthenticated ? '/dashboard' : '/'}
          className="btn-primary mt-6 inline-flex"
        >
          {isAuthenticated ? 'Back to dashboard' : 'Back to home'}
        </Link>
      </div>
    </div>
  )
}
