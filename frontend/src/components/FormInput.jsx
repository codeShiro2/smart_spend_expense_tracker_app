export default function FormInput({ label, type = 'text', value, onChange, name, placeholder }) {
  return (
    <label className="block mb-4">
      <div className="text-sm font-medium mb-1">{label}</div>
      <input
        name={name}
        type={type}
        value={value}
        onChange={onChange}
        placeholder={placeholder}
        className="w-full px-3 py-2 border rounded focus:outline-none focus:ring"
      />
    </label>
  )
}
