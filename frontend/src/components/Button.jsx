export default function Button({ children, onClick, type = 'button', disabled }) {
  return (
    <button
      type={type}
      onClick={onClick}
      disabled={disabled}
      className={`px-4 py-2 rounded bg-indigo-600 text-white hover:bg-indigo-700 disabled:opacity-50`}
    >
      {children}
    </button>
  )
}
