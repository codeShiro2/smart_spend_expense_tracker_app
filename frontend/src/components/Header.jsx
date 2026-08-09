import Router from '../router/Router'
import NotificationBell from './NotificationBell'

function NavLink({ to, children, className }) {
  const { navigate } = Router.useRouter()
  return (
    <a href={to} onClick={(e) => { e.preventDefault(); navigate(to) }} className={className}>
      {children}
    </a>
  )
}

export default function Header() {
  return (
    <header className="bg-white border-b">
      <div className="max-w-6xl mx-auto px-4 py-3 flex items-center justify-between">
        <div className="flex items-center gap-4">
          <NavLink to="/dashboard" className="text-lg font-semibold">SmartSpend</NavLink>
          <nav className="hidden sm:flex items-center gap-3 text-sm text-gray-600">
            <NavLink to="/dashboard" className="hover:text-gray-900">Dashboard</NavLink>
            <NavLink to="/expenses" className="hover:text-gray-900">Expenses</NavLink>
            <NavLink to="/categories" className="hover:text-gray-900">Categories</NavLink>
            <NavLink to="/budgets" className="hover:text-gray-900">Budgets</NavLink>
            <NavLink to="/reports" className="hover:text-gray-900">Reports</NavLink>
          </nav>
        </div>

        <div className="flex items-center gap-3">
          <NotificationBell />
        </div>
      </div>
    </header>
  )
}
