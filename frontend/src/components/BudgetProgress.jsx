export default function BudgetProgress({ percent, budgetAmount, remaining }) {
  const p = Math.max(0, Math.min(100, Math.round(percent)))
  const barColor = p > 100 ? 'bg-red-500' : 'bg-green-500'
  return (
    <div className="bg-white shadow rounded p-4">
      <div className="flex items-center justify-between">
        <div>
          <div className="text-sm text-gray-500">Budget Usage</div>
          <div className="text-lg font-semibold">{p}%</div>
        </div>
        <div className="text-right">
          <div className="text-sm text-gray-500">Budget</div>
          <div className="font-medium">{budgetAmount}</div>
          <div className="text-xs text-gray-400">Remaining: {remaining}</div>
        </div>
      </div>
      <div className="mt-4 bg-gray-200 h-3 rounded overflow-hidden">
        <div className={`${barColor} h-3`} style={{ width: `${Math.min(100, p)}%` }} />
      </div>
      {p > 100 && <div className="text-sm text-red-600 mt-2">Budget exceeded</div>}
    </div>
  )
}
