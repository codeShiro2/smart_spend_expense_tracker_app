import './App.css'
import AuthProvider from './context/AuthContext'
import Router from './router/Router'
import Login from './pages/auth/Login'
import Register from './pages/auth/Register'
import VerifyOtp from './pages/auth/VerifyOtp'
import ForgotPassword from './pages/auth/ForgotPassword'
import ResetPassword from './pages/auth/ResetPassword'
import Dashboard from './pages/Dashboard'
import ExpensesList from './pages/expenses/ExpensesList'
import ExpenseCreate from './pages/expenses/ExpenseCreate'
import ExpenseDetail from './pages/expenses/ExpenseDetail'
import Categories from './pages/Categories'
import Budgets from './pages/Budgets'
import Reports from './pages/Reports'
import Header from './components/Header'

function App() {
  return (
    <AuthProvider>
      <Router>
        <Header />

        <Router.Route path="/auth/login" element={<Login />} />
        <Router.Route path="/auth/register" element={<Register />} />
        <Router.Route path="/auth/verify-otp" element={<VerifyOtp />} />
        <Router.Route path="/auth/forgot-password" element={<ForgotPassword />} />
        <Router.Route path="/auth/reset-password" element={<ResetPassword />} />
        <Router.Route path="/dashboard" element={<Dashboard />} />
        <Router.Route path="/expenses" element={<ExpensesList />} />
        <Router.Route path="/expenses/new" element={<ExpenseCreate />} />
        <Router.Route path="/expenses/:id" element={<ExpenseDetail />} />
        <Router.Route path="/categories" element={<Categories />} />
        <Router.Route path="/budgets" element={<Budgets />} />
        <Router.Route path="/reports" element={<Reports />} />
        <Router.Route path="/" element={<Dashboard />} />
        <Router.Route path="*" element={<div className="p-8">Page not found.</div>} />
      </Router>
    </AuthProvider>
  )
}

export default App
