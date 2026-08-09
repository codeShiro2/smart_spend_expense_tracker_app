import { useEffect, useState } from 'react'
import useAuth from '../context/useAuth'
import { listBudgets, setBudget, getBudgetForMonth, getBudgetAlert } from '../api/budgets'
import LoadingState from '../components/LoadingState'
import ErrorState from '../components/ErrorState'
import Button from '../components/Button'

function formatCurrency(v) {
  if (v == null) return '-'
  return v.toLocaleString(undefined, { style: 'currency', currency: 'USD' })
}

export default function Budgets() {
  const { user } = useAuth()
  const [month, setMonth] = useState(() => {
    const d = new Date()
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`
  })
  const [budgets, setBudgets] = useState([])
  const [current, setCurrent] = useState(null)
  const [alert, setAlert] = useState(null)
  const [amount, setAmount] = useState('')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  useEffect(() => {
    if (!user || !user.id) return
    fetchAll()
    fetchForMonth()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [user, month])

  async function fetchAll() {
    setLoading(true)
    setError('')
    try {
      const list = await listBudgets(user.id)
      setBudgets(list || [])
    } catch (err) {
      setError(err.message || 'Failed to load budgets')
    } finally {
      setLoading(false)
    }
  }

  async function fetchForMonth() {
    if (!user || !user.id) return
    try {
      const b = await getBudgetForMonth(month, user.id)
      setCurrent(b || null)
      const a = await getBudgetAlert(month, user.id)
      setAlert(a)
      setAmount(b?.amount ?? '')
    } catch (err) {
      setError(err.message || 'Failed to load budget for month')
    }
  }

  async function handleSet(e) {
    e.preventDefault()
    setError('')
    setSuccess('')
    const num = parseFloat(amount)
    if (Number.isNaN(num) || num < 0.01) return setError('Amount must be at least 0.01')
    try {
      await setBudget({ month, amount: num, userId: user.id })
      setSuccess('Budget saved')
      fetchAll()
      fetchForMonth()
    } catch (err) {
      setError(err.message || 'Save failed')
    }
  }

  if (!user || !user.id) return <div className="p-6">Please sign in to manage budgets.</div>

  return (
    <div className="p-6 space-y-4">
      <div className="flex items-center justify-between">
        <h2 className="text-lg font-semibold">Budgets</h2>
        <div>
          <label className="text-sm text-gray-600 mr-2">Month</label>
          <input type="month" value={month} onChange={(e) => setMonth(e.target.value)} className="border px-2 py-1 rounded" />
        </div>
      </div>

      {loading && <LoadingState />}
      {error && <ErrorState message={error} onRetry={() => { fetchAll(); fetchForMonth(); }} />}

      {!loading && (
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          <div className="md:col-span-2 space-y-4">
            <div className="bg-white shadow rounded p-4">
              <div className="text-sm text-gray-500">Current Budget ({month})</div>
              <div className="text-2xl font-semibold mt-2">{formatCurrency(current?.amount)}</div>
            </div>

            <div className="bg-white shadow rounded p-4">
              <h3 className="font-medium mb-2">Set / Update Budget</h3>
              {success && <div className="p-2 bg-green-50 text-green-700 rounded mb-2">{success}</div>}
              <form onSubmit={handleSet} className="flex gap-2 items-center">
                <input value={amount} onChange={(e) => setAmount(e.target.value)} placeholder="Amount" className="border px-3 py-2 rounded" />
                <Button type="submit">Save</Button>
              </form>
            </div>

            <div className="bg-white shadow rounded p-4">
              <h3 className="font-medium mb-2">Budget list</h3>
              {budgets.length === 0 && <div className="text-gray-500">No budgets set.</div>}
              {budgets.map((b) => (
                <div key={b.month} className="flex items-center justify-between py-2 border-t">
                  <div>{b.month}</div>
                  <div>{formatCurrency(b.amount)}</div>
                </div>
              ))}
            </div>
          </div>

          <div>
            <div className="bg-white shadow rounded p-4">
              <h3 className="font-medium mb-2">Alert Info</h3>
              {!alert && <div className="text-gray-500">No alert data.</div>}
              {alert && <pre className="whitespace-pre-wrap text-sm text-gray-700">{JSON.stringify(alert, null, 2)}</pre>}
            </div>
          </div>
        </div>
      )}
    </div>
  )
}
