import { useEffect, useState } from 'react'
import { getStats } from '../api/dashboard'
import useAuth from '../context/useAuth'
import Router from '../router/Router'
import StatCard from '../components/StatCard'
import BudgetProgress from '../components/BudgetProgress'
import CategoryBreakdown from '../components/CategoryBreakdown'
import RecentExpenses from '../components/RecentExpenses'
import LoadingState from '../components/LoadingState'
import ErrorState from '../components/ErrorState'

function formatCurrency(v) {
  if (v == null) return '-'
  return v.toLocaleString(undefined, { style: 'currency', currency: 'USD' })
}

export default function Dashboard() {
  const { user } = useAuth()
  const [month, setMonth] = useState(() => {
    const d = new Date()
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}` // YYYY-MM
  })
  const [data, setData] = useState(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    if (!user || !user.id) return
    fetchStats()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [user, month])

  const { navigate } = Router.useRouter()

  useEffect(() => {
    if (!user || !user.id) {
      navigate('/auth/login')
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [user])

  async function fetchStats() {
    if (!user || !user.id) {
      setError('No authenticated user')
      return
    }
    setLoading(true)
    setError('')
    try {
      const res = await getStats(user.id, month)
      setData(res)
    } catch (err) {
      setError(err.message || 'Failed to load dashboard')
    } finally {
      setLoading(false)
    }
  }

  if (!user || !user.id) return null

  return (
    <div className="p-6 space-y-6">
      <div className="flex items-center justify-between">
        <h2 className="text-xl font-semibold">Dashboard</h2>
        <div>
          <label className="text-sm text-gray-600 mr-2">Month</label>
          <input type="month" value={month} onChange={(e) => setMonth(e.target.value)} className="border px-2 py-1 rounded" />
        </div>
      </div>

      {loading && <LoadingState />}
      {error && <ErrorState message={error} onRetry={fetchStats} />}

      {!loading && !error && data && (
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          <div className="md:col-span-2 space-y-4">
            <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
              <StatCard title="Total Spent" value={formatCurrency(data.totalSpent)} />
              <StatCard title="Budget Amount" value={formatCurrency(data.budgetAmount)} />
              <StatCard title="Remaining" value={formatCurrency(data.remainingBudget)} subtitle={data.budgetExceeded ? 'Exceeded' : ''} />
            </div>

            <div className="mt-4">
              <BudgetProgress percent={data.budgetUsedPercent} budgetAmount={formatCurrency(data.budgetAmount)} remaining={formatCurrency(data.remainingBudget)} />
            </div>

            <div className="mt-4">
              <RecentExpenses items={data.recentExpenses} />
            </div>
          </div>

          <div className="space-y-4">
            <div className="bg-white shadow rounded p-4">
              <div className="text-sm text-gray-500">Expense Count</div>
              <div className="text-2xl font-semibold mt-2">{data.expenseCount}</div>
            </div>

            <CategoryBreakdown items={data.categoryWiseTotal} />

            <div className="bg-white shadow rounded p-4">
              <div className="text-sm text-gray-500">Budget Exceeded</div>
              <div className={`mt-2 font-semibold ${data.budgetExceeded ? 'text-red-600' : 'text-green-600'}`}>{data.budgetExceeded ? 'Yes' : 'No'}</div>
            </div>
          </div>
        </div>
      )}

      {!loading && !error && !data && <div className="text-gray-500">No data available for the selected month.</div>}
    </div>
  )
}
