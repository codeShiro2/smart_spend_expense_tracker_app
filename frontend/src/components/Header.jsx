import Router from '../router/Router'
import NotificationBell from './NotificationBell'
import useAuth from '../context/useAuth'
import React from 'react'

function NavLink({ to, children, className }) {
  const { navigate } = Router.useRouter()
  return (
    <a href={to} onClick={(e) => { e.preventDefault(); navigate(to) }} className={className}>
      {children}
    </a>
  )
}

export default function Header() {
  const { path } = Router.useRouter()
  const [hasRoute, setHasRoute] = React.useState(false)

  React.useEffect(() => {
    setHasRoute(false)
  }, [path])

  return (
    <>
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
          <div className="ml-4">
            <AuthActions />
          </div>
        </div>
      </div>
      
    </header>
    </>
  )
}

function AuthActions() {
  const { user, logout } = useAuth()
  const { navigate } = Router.useRouter()

  if (user) {
    return (
      <div className="flex items-center gap-3">
        <span className="text-sm text-gray-700">{user.name || user.email}</span>
        <button className="text-sm text-indigo-600" onClick={() => { logout(); navigate('/auth/login') }}>Logout</button>
      </div>
    )
  }

  return (
    <div className="flex items-center gap-3">
      <button className="text-sm text-indigo-600" onClick={() => navigate('/auth/login')}>Sign in</button>
      <button className="text-sm text-indigo-600" onClick={() => navigate('/auth/register')}>Register</button>
    </div>
  )
}
