export default function RecentExpenses({ items = [] }) {
  if (!items || items.length === 0) return <div className="text-gray-500">No recent expenses</div>
  return (
    <div className="bg-white shadow rounded p-4 overflow-x-auto">
      <div className="text-sm text-gray-500 mb-3">Recent expenses</div>
      <table className="w-full text-sm">
        <thead>
          <tr className="text-left text-gray-600">
            <th className="pb-2">Date</th>
            <th className="pb-2">Category</th>
            <th className="pb-2">Description</th>
            <th className="pb-2">Amount</th>
          </tr>
        </thead>
        <tbody>
          {items.map((it) => (
            <tr key={it.id} className="border-t">
              <td className="py-2">{it.date}</td>
              <td className="py-2">{it.categoryName || it.categoryId}</td>
              <td className="py-2">{it.description || '-'}</td>
              <td className="py-2">{it.amount}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
