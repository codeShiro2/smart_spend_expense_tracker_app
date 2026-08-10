export default function CategoryBreakdown({ items = [] }) {
  const normalizedItems = Array.isArray(items)
    ? items
    : items && typeof items === 'object'
    ? Object.entries(items).map(([name, total]) => ({ name, total }))
    : []

  if (normalizedItems.length === 0) return <div className="text-gray-500">No category data</div>
  const total = normalizedItems.reduce((s, i) => s + (Number(i.total) || 0), 0) || 1
  return (
    <div className="bg-white shadow rounded p-4">
      <div className="text-sm text-gray-500 mb-3">Category-wise spending</div>
      <div className="space-y-3">
        {normalizedItems.map((it) => {
          const pct = Math.round(((Number(it.total) || 0) / total) * 100)
          return (
            <div key={it.categoryId || it.name}>
              <div className="flex justify-between text-sm mb-1"><div>{it.name}</div><div>{it.total}</div></div>
              <div className="w-full bg-gray-200 h-2 rounded overflow-hidden">
                <div className="bg-indigo-500 h-2" style={{ width: `${pct}%` }} />
              </div>
            </div>
          )
        })}
      </div>
    </div>
  )
}
