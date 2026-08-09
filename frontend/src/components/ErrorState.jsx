export default function ErrorState({ message, onRetry }) {
  return (
    <div className="bg-red-50 border border-red-200 text-red-800 p-4 rounded">
      <div className="mb-2">{message || 'Something went wrong'}</div>
      {onRetry && <button className="px-3 py-1 bg-red-600 text-white rounded" onClick={onRetry}>Retry</button>}
    </div>
  )
}
