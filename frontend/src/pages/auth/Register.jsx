import { useState, useEffect } from 'react'
import { register as apiRegister } from '../../api/auth'
import FormInput from '../../components/FormInput'
import Button from '../../components/Button'
import Alert from '../../components/Alert'
import Router from '../../router/Router'

export default function Register() {
  const { navigate } = Router.useRouter()
  const [name, setName] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  async function handleSubmit(e) {
    e.preventDefault()
    setError('')
    setSuccess('')
    if (!name || !email || !password) {
      setError('All fields are required')
      return
    }
    if (password.length < 6) {
      setError('Password must be at least 6 characters')
      return
    }
    setLoading(true)
    try {
      await apiRegister({ name, email, password })
      setSuccess('Registered successfully. Proceed to verify OTP.')
      // pre-fill email on verify-otp page via query param
      navigate(`/auth/verify-otp?email=${encodeURIComponent(email)}&purpose=REGISTER`)
    } catch (err) {
      setError(err.message || 'Registration failed')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    // component mounted
  }, [])

  return (
    <div className="max-w-md mx-auto mt-20 p-6 border rounded bg-white" style={{borderColor:'#cbd5e1'}}>
      <h2 className="text-2xl mb-4">Register</h2>
      <Alert message={error} />
      <Alert message={success} type="success" />
      <form onSubmit={handleSubmit}>
        <FormInput label="Name" name="name" value={name} onChange={(e) => setName(e.target.value)} />
        <FormInput label="Email" name="email" value={email} onChange={(e) => setEmail(e.target.value)} />
        <FormInput label="Password" name="password" type="password" value={password} onChange={(e) => setPassword(e.target.value)} />
        <div className="flex items-center justify-between">
          <Button type="submit" disabled={loading}>{loading ? 'Registering...' : 'Register'}</Button>
        </div>
      </form>
      <div className="mt-4 text-sm">
        Already have an account? <button className="text-indigo-600" onClick={() => navigate('/auth/login')}>Sign in</button>
      </div>
    </div>
  )
}
