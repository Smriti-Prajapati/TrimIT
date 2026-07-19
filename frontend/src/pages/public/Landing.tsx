import { Link } from 'react-router-dom'
import { Link2, BarChart2, Zap, Shield, QrCode, Clock } from 'lucide-react'

const features = [
  { icon: Link2, title: 'Short links that work', description: 'Generate clean short URLs instantly with custom aliases or random codes.' },
  { icon: BarChart2, title: 'Detailed analytics', description: 'Track every click with browser, device, OS, and geographic breakdowns.' },
  { icon: Zap, title: 'Fast redirects', description: 'Redis-cached lookups ensure your links resolve in milliseconds.' },
  { icon: QrCode, title: 'QR codes', description: 'Every link automatically gets a downloadable QR code.' },
  { icon: Clock, title: 'Link expiration', description: 'Set optional expiry dates and manage your link lifecycle.' },
  { icon: Shield, title: 'Secure by default', description: 'JWT auth, rate limiting, and role-based access keep your data safe.' },
]

export default function Landing() {
  return (
    <div className="min-h-screen bg-surface-50">
      <header className="border-b border-surface-200 bg-white">
        <div className="max-w-5xl mx-auto px-6 h-14 flex items-center justify-between">
          <span className="text-base font-semibold text-brand-700">TrimIT</span>
          <div className="flex items-center gap-3">
            <Link to="/login" className="btn-ghost text-sm">Sign in</Link>
            <Link to="/register" className="btn-primary text-sm">Get started</Link>
          </div>
        </div>
      </header>

      <main>
        <section className="max-w-5xl mx-auto px-6 py-24 text-center">
          <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-brand-50 border border-brand-100 text-brand-700 text-xs font-medium mb-6">
            <Zap className="w-3 h-3" />
            Fast. Reliable. Insightful.
          </div>
          <h1 className="text-4xl font-bold text-gray-900 leading-tight tracking-tight">
            Shorten URLs.<br />
            <span className="text-brand-600">Understand your audience.</span>
          </h1>
          <p className="text-gray-500 mt-4 max-w-lg mx-auto text-base leading-relaxed">
            TrimIT gives you clean short links with powerful analytics. Track clicks, understand traffic, and share links that work.
          </p>
          <div className="flex items-center justify-center gap-3 mt-8">
            <Link to="/register" className="btn-primary px-6 py-2.5">Start for free</Link>
            <Link to="/login" className="btn-secondary px-6 py-2.5">Sign in</Link>
          </div>
        </section>

        <section className="max-w-5xl mx-auto px-6 py-16">
          <div className="grid sm:grid-cols-2 lg:grid-cols-3 gap-5">
            {features.map(({ icon: Icon, title, description }) => (
              <div key={title} className="card p-5">
                <div className="w-9 h-9 rounded-lg bg-brand-50 flex items-center justify-center mb-3">
                  <Icon className="w-4 h-4 text-brand-600" />
                </div>
                <h3 className="text-sm font-semibold text-gray-800 mb-1">{title}</h3>
                <p className="text-sm text-gray-500 leading-relaxed">{description}</p>
              </div>
            ))}
          </div>
        </section>

        <section className="border-t border-surface-200 bg-white">
          <div className="max-w-5xl mx-auto px-6 py-16 text-center">
            <h2 className="text-2xl font-bold text-gray-900">Ready to trim your links?</h2>
            <p className="text-gray-500 mt-2 text-sm">Create your free account in seconds.</p>
            <Link to="/register" className="btn-primary mt-6 inline-flex px-8 py-2.5">Get started free</Link>
          </div>
        </section>
      </main>

      <footer className="border-t border-surface-200 py-6">
        <div className="max-w-5xl mx-auto px-6 text-center text-xs text-gray-400">
          © {new Date().getFullYear()} TrimIT. Built with Java & React.
        </div>
      </footer>
    </div>
  )
}
