export default function LoadingState({ message = 'Loading...' }) {
  return (
    <div className="flex items-center justify-center p-6">
      <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-gray-900 mr-3" />
      <div className="text-gray-600">{message}</div>
    </div>
  )
}
