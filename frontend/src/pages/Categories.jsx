import { useCallback, useEffect, useState } from 'react'
import useAuth from '../context/useAuth'
import { listCategories, createCategory, updateCategory, deleteCategory } from '../api/categories'
import LoadingState from '../components/LoadingState'
import ErrorState from '../components/ErrorState'
// FormInput not used; using simple inputs
import Button from '../components/Button'

export default function Categories() {
  const { user } = useAuth()
  const [categories, setCategories] = useState([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [name, setName] = useState('')
  const [success, setSuccess] = useState('')
  const [editingId, setEditingId] = useState(null)
  const [editingName, setEditingName] = useState('')

  const fetchCategories = useCallback(async () => {
    if (!user || !user.id) return
    setLoading(true)
    setError('')
    try {
      const res = await listCategories(user.id)
      setCategories(res || [])
    } catch (err) {
      setError(err.message || 'Failed to load categories')
    } finally {
      setLoading(false)
    }
  }, [user])

  useEffect(() => {
    if (!user || !user.id) return
    Promise.resolve().then(fetchCategories)
  }, [fetchCategories, user])


  async function handleCreate(e) {
    e.preventDefault()
    setError('')
    setSuccess('')
    if (!name) return setError('Name is required')
    try {
      await createCategory({ name, userId: user.id })
      setName('')
      setSuccess('Category created')
      fetchCategories()
    } catch (err) {
      setError(err.message || 'Create failed')
    }
  }

  function startEdit(cat) {
    setEditingId(cat.id)
    setEditingName(cat.name)
    setSuccess('')
    setError('')
  }

  async function handleSaveEdit() {
    if (!editingName) return setError('Name is required')
    try {
      await updateCategory(editingId, { id: editingId, name: editingName, userId: user.id })
      setEditingId(null)
      setEditingName('')
      setSuccess('Category updated')
      fetchCategories()
    } catch (err) {
      setError(err.message || 'Update failed')
    }
  }

  async function handleDelete(id) {
    if (!confirm('Delete this category?')) return
    try {
      await deleteCategory(id, user.id)
      setSuccess('Category deleted')
      fetchCategories()
    } catch (err) {
      setError(err.message || 'Delete failed')
    }
  }

  if (!user || !user.id) return <div className="p-6">Please sign in to manage categories.</div>

  return (
    <div className="p-6">
      <div className="flex items-center justify-between mb-4">
        <h2 className="text-lg font-semibold">Categories</h2>
      </div>

      <div className="max-w-md mb-6">
        {error && <ErrorState message={error} onRetry={fetchCategories} />}
        {success && <div className="p-3 bg-green-50 text-green-700 rounded mb-2">{success}</div>}
        <form onSubmit={handleCreate} className="flex gap-2">
          <input value={name} onChange={(e) => setName(e.target.value)} placeholder="New category" className="flex-1 border px-3 py-2 rounded" />
          <Button type="submit">Add</Button>
        </form>
      </div>

      {loading && <LoadingState />}

      {!loading && categories.length === 0 && <div className="text-gray-500">No categories yet.</div>}

      {!loading && categories.length > 0 && (
        <div className="space-y-2 max-w-md">
          {categories.map((c) => (
            <div key={c.id} className="flex items-center justify-between bg-white p-3 rounded shadow">
              <div>
                {editingId === c.id ? (
                  <input value={editingName} onChange={(e) => setEditingName(e.target.value)} className="border px-2 py-1 rounded" />
                ) : (
                  <div className="font-medium">{c.name}</div>
                )}
                <div className="text-xs text-gray-400">ID: {c.id}</div>
              </div>
              <div className="flex items-center gap-2">
                {editingId === c.id ? (
                  <>
                    <button className="px-3 py-1 bg-indigo-600 text-white rounded" onClick={handleSaveEdit}>Save</button>
                    <button className="px-3 py-1 border rounded" onClick={() => setEditingId(null)}>Cancel</button>
                  </>
                ) : (
                  <>
                    <button className="px-3 py-1 border rounded" onClick={() => startEdit(c)}>Edit</button>
                    <button className="px-3 py-1 bg-red-600 text-white rounded" onClick={() => handleDelete(c.id)}>Delete</button>
                  </>
                )}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
