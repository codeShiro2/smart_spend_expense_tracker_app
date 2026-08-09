import { useState } from 'react'
import Button from './Button'
import FormInput from './FormInput'
import Alert from './Alert'

export default function ExpenseForm({ initial = {}, categories = [], onSubmit, submitting }) {
  const [amount, setAmount] = useState(initial.amount || '')
  const [categoryId, setCategoryId] = useState(initial.categoryId || '')
  const [description, setDescription] = useState(initial.description || '')
  const [expenseDate, setExpenseDate] = useState(initial.expenseDate || '')
  const [error, setError] = useState('')

  function validate() {
    setError('')
    const a = parseFloat(amount)
    if (!categoryId) return 'Category is required'
    if (!expenseDate) return 'Expense date is required'
    if (Number.isNaN(a) || a < 0.01) return 'Amount must be at least 0.01'
    return ''
  }

  async function handleSubmit(e) {
    e.preventDefault()
    const v = validate()
    if (v) return setError(v)
    await onSubmit({ amount: parseFloat(amount), categoryId, description, expenseDate })
  }

  return (
    <form onSubmit={handleSubmit} className="space-y-4">
      <Alert message={error} />
      <FormInput label="Amount" name="amount" value={amount} onChange={(e) => setAmount(e.target.value)} placeholder="0.00" />
      <div>
        <div className="text-sm font-medium mb-1">Category</div>
        <select value={categoryId} onChange={(e) => setCategoryId(e.target.value)} className="w-full px-3 py-2 border rounded">
          <option value="">Select category</option>
          {categories.map((c) => (
            <option key={c.id} value={c.id}>{c.name}</option>
          ))}
        </select>
      </div>
      <FormInput label="Expense Date" name="expenseDate" type="date" value={expenseDate} onChange={(e) => setExpenseDate(e.target.value)} />
      <div>
        <div className="text-sm font-medium mb-1">Description</div>
        <textarea value={description} onChange={(e) => setDescription(e.target.value)} className="w-full px-3 py-2 border rounded" />
      </div>
      <div className="flex items-center justify-end">
        <Button type="submit" disabled={submitting}>{submitting ? 'Saving...' : 'Save'}</Button>
      </div>
    </form>
  )
}
