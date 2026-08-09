import { useEffect, useState } from 'react'
import { listExpenses } from '../../api/expenses'
import { listCategories } from '../../api/categories'
import useAuth from '../../context/useAuth'
import LoadingState from '../../components/LoadingState'
import ErrorState from '../../components/ErrorState'
import Router from '../../router/Router'
import { deleteExpense } from '../../api/expenses'

export default function ExpensesList() {
  const { user } = useAuth()
  const { navigate } = Router.useRouter()
  const [keyword, setKeyword] = useState('')
  const [categoryId, setCategoryId] = useState('')
  const [startDate, setStartDate] = useState('')
  const [endDate, setEndDate] = useState('')
  const [sortBy, setSortBy] = useState('expenseDate')
  const [direction, setDirection] = useState('desc')
  const [page, setPage] = useState(0)
  const [size, setSize] = useState(10)
  const [data, setData] = useState(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [categories, setCategories] = useState([])

  useEffect(() => {
    if (!user || !user.id) return
    fetchCategories()
    fetchList()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [user, page, size])

  async function fetchCategories() {
    try {
      const cats = await listCategories(user.id)
      setCategories(cats || [])
    } catch {
      // ignore category load errors for now
    }
  }

  async function fetchList() {
    if (!user || !user.id) {
      setError('No authenticated user')
      return
    }
    setLoading(true)
    setError('')
    try {
      const params = { userId: user.id, keyword: keyword || undefined, categoryId: categoryId || undefined, startDate: startDate || undefined, endDate: endDate || undefined, sortBy, direction, page, size }
      const res = await listExpenses(params)
      setData(res)
    } catch (err) {
      setError(err.message || 'Failed to load expenses')
    } finally {
      setLoading(false)
    }
  }

  function gotoCreate() {
    navigate('/expenses/new')
  }

  if (!user || !user.id) return <div className="p-6">Please sign in to view expenses.</div>

  return (
    <div className="p-6 space-y-4">
      <div className="flex items-center justify-between">
        <h2 className="text-lg font-semibold">Expenses</h2>
        <div>
          <button className="px-3 py-1 bg-indigo-600 text-white rounded" onClick={gotoCreate}>Add Expense</button>
        </div>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-4 gap-2">
        <input placeholder="Search" value={keyword} onChange={(e) => setKeyword(e.target.value)} className="border px-2 py-1" />
        <select value={categoryId} onChange={(e) => setCategoryId(e.target.value)} className="border px-2 py-1">
          <option value="">All categories</option>
          {categories.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
        </select>
        <input type="date" value={startDate} onChange={(e) => setStartDate(e.target.value)} className="border px-2 py-1" />
        <input type="date" value={endDate} onChange={(e) => setEndDate(e.target.value)} className="border px-2 py-1" />
      </div>

      <div className="flex items-center gap-2">
        <label className="text-sm">Sort</label>
        <select value={sortBy} onChange={(e) => setSortBy(e.target.value)} className="border px-2 py-1">
          <option value="expenseDate">Date</option>
          <option value="amount">Amount</option>
        </select>
        <select value={direction} onChange={(e) => setDirection(e.target.value)} className="border px-2 py-1">
          <option value="desc">Desc</option>
          <option value="asc">Asc</option>
        </select>
        <label className="ml-4 text-sm">Page size</label>
        <select value={size} onChange={(e) => { setSize(parseInt(e.target.value, 10)); setPage(0); }} className="border px-2 py-1">
          <option value={5}>5</option>
          <option value={10}>10</option>
          <option value={20}>20</option>
        </select>
        <button className="ml-auto px-3 py-1 bg-gray-200 rounded" onClick={() => { setPage(0); fetchList(); }}>Apply</button>
      </div>

      {loading && <LoadingState />}
      {error && <ErrorState message={error} onRetry={fetchList} />}

      {!loading && !error && data && (
        <div>
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead>
                <tr className="text-left text-gray-600">
                  <th className="pb-2">Date</th>
                  <th className="pb-2">Category</th>
                  <th className="pb-2">Description</th>
                  <th className="pb-2">Amount</th>
                  <th className="pb-2">Actions</th>
                </tr>
              </thead>
              <tbody>
                {(data.content || []).map((it) => (
                  <tr key={it.id} className="border-t">
                    <td className="py-2">{it.expenseDate}</td>
                    <td className="py-2">{it.categoryName || it.categoryId}</td>
                    <td className="py-2">{it.description}</td>
                    <td className="py-2">{it.amount}</td>
                    <td className="py-2">
                      <button className="mr-2 text-indigo-600" onClick={() => navigate(`/expenses/${it.id}`)}>Edit</button>
                      <button className="text-red-600" onClick={async () => {
                        if (!confirm('Delete this expense?')) return
                        try {
                          await deleteExpense(it.id, user.id)
                          fetchList()
                        } catch (err) {
                          alert(err.message || 'Delete failed')
                        }
                      }}>Delete</button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <div className="flex items-center justify-between mt-4">
            <div className="text-sm">Total: {data.totalElements}</div>
            <div className="space-x-2">
              <button disabled={data.first} className="px-2 py-1 border rounded" onClick={() => { setPage(Math.max(0, page - 1)); fetchList(); }}>Prev</button>
              <span className="px-2">Page {data.number + 1} of {data.totalPages}</span>
              <button disabled={data.last} className="px-2 py-1 border rounded" onClick={() => { setPage(Math.min(data.totalPages - 1, page + 1)); fetchList(); }}>Next</button>
            </div>
          </div>
        </div>
      )}

      {!loading && !error && data && data.empty && <div className="text-gray-500">No expenses found.</div>}
    </div>
  )
}
