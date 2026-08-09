import { useEffect, useState } from 'react'
import { getExpense, updateExpense, deleteExpense } from '../../api/expenses'
import { listCategories } from '../../api/categories'
import useAuth from '../../context/useAuth'
import ExpenseForm from '../../components/ExpenseForm'
import LoadingState from '../../components/LoadingState'
import Router from '../../router/Router'

function getIdFromPath() {
  const p = window.location.pathname.split('/').filter(Boolean)
  return p[1] // /expenses/:id -> ['expenses','id']
}

export default function ExpenseDetail() {
  const { user } = useAuth()
  const { navigate } = Router.useRouter()
  const id = getIdFromPath()
  const [expense, setExpense] = useState(null)
  const [categories, setCategories] = useState([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  async function loadExpense() {
    if (!user || !user.id) return setError('No authenticated user')
    setLoading(true)
    try {
      const res = await getExpense(id, user.id)
      setExpense(res)
    } catch (err) {
      setError(err.message || 'Failed to load expense')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    if (!user || !user.id) return
    const t = setTimeout(() => {
      loadExpense()
    }, 0)
    listCategories(user.id).then((c) => setCategories(c || [])).catch(() => {})
    return () => clearTimeout(t)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [user, id])

  async function handleUpdate(dto) {
    setLoading(true)
    try {
      const payload = { ...expense, ...dto, userId: user.id }
      const updated = await updateExpense(id, payload)
      setExpense(updated)
      navigate('/expenses')
    } catch (err) {
      setError(err.message || 'Update failed')
    } finally {
      setLoading(false)
    }
  }

  async function handleDelete() {
    if (!confirm('Delete this expense?')) return
    try {
      await deleteExpense(id, user.id)
      navigate('/expenses')
    } catch (err) {
      setError(err.message || 'Delete failed')
    }
  }

  if (loading && !expense) return <LoadingState />
  if (error) return <div className="p-6 text-red-600">{error}</div>
  if (!expense) return <div className="p-6">No expense found</div>

  return (
    <div className="p-6">
      <div className="flex items-center justify-between mb-4">
        <h2 className="text-lg font-semibold">Edit Expense</h2>
        <div>
          <button className="mr-2 px-3 py-1 bg-red-600 text-white rounded" onClick={handleDelete}>Delete</button>
          <button className="px-3 py-1 border rounded" onClick={() => navigate('/expenses')}>Back</button>
        </div>
      </div>
      <div className="max-w-lg">
        <ExpenseForm initial={expense} categories={categories} onSubmit={handleUpdate} submitting={loading} />
      </div>
    </div>
  )
}
