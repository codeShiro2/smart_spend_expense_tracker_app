export default function Alert({ message, type = 'error' }) {
  if (!message) return null
  const base = 'p-3 rounded mb-4'
  const cls = type === 'error' ? 'bg-red-100 text-red-800' : 'bg-green-100 text-green-800'
  return <div className={`${base} ${cls}`}>{message}</div>
}
