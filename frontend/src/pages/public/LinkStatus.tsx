import { useSearchParams, Link } from 'react-router-dom'
import { AlertTriangle, Clock } from 'lucide-react'

export default function LinkStatus() {
  const [params] = useSearchParams()
  const status = params.get('reason')

  const isExpired = status === 'expired'

  return (
    <div className="min-h-screen bg-surface-50 flex items-center justify-center p-4">
      <div className="text-center max-w-sm">
        <div className={`w-14 h-14 rounded-xl mx-auto mb-4 flex items-center justify-center
          ${isExpired ? 'bg-amber-50' : 'bg-gray-100'}`}>
          {isExpired
            ? <Clock className="w-7 h-7 text-amber-500" />
            : <AlertTriangle className="w-7 h-7 text-gray-400" />
          }
        </div>
        <h1 className="text-lg font-semibold text-gray-800">
          {isExpired ? 'This link has expired' : 'This link is unavailable'}
        </h1>
        <p className="text-sm text-gray-500 mt-1.5">
          {isExpired
            ? 'The short link you followed has passed its expiry date.'
            : 'The short link you followed has been disabled by its owner.'}
        </p>
        <Link to="/" className="btn-secondary mt-6 inline-flex">Go to TrimIT</Link>
      </div>
    </div>
  )
}
