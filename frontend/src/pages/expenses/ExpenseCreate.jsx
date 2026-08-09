import { useState, useEffect } from 'react'
import ExpenseForm from '../../components/ExpenseForm'
import { createExpense } from '../../api/expenses'
import { listCategories } from '../../api/categories'
import useAuth from '../../context/useAuth'

import Router from '../../router/Router'

export default function ExpenseCreate() {
  const { user } = useAuth()
  const { navigate } = Router.useRouter()
  const [categories, setCategories] = useState([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    if (!user || !user.id) return
    listCategories(user.id).then((c) => setCategories(c || [])).catch(() => {})
  }, [user])

  async function handleCreate(dto) {
    if (!user || !user.id) return setError('No authenticated user')
    setLoading(true)
    try {
      const payload = { ...dto, userId: user.id }
      await createExpense(payload)
      navigate('/expenses')
    } catch (err) {
      setError(err.message || 'Create failed')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="p-6">
      <h2 className="text-lg font-semibold mb-4">Add Expense</h2>
      <div className="max-w-lg">
        <ExpenseForm categories={categories} onSubmit={handleCreate} submitting={loading} />
        {error && <div className="text-red-600 mt-2">{error}</div>}
      </div>
    </div>
  )
}
