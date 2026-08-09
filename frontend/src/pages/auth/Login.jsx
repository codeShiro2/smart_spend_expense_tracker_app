import { useState, useEffect } from 'react'
import useAuth from '../../context/useAuth'
import { login as apiLogin } from '../../api/auth'
import FormInput from '../../components/FormInput'
import Button from '../../components/Button'
import Alert from '../../components/Alert'
import Router from '../../router/Router'

export default function Login() {
  const { login } = useAuth()
  const { navigate } = Router.useRouter()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  async function handleSubmit(e) {
    e.preventDefault()
    setError('')
    if (!email || !password) {
      setError('Email and password are required')
      return
    }
    setLoading(true)
    try {
      const user = await apiLogin({ email, password })
      login(user)
      // successful login: navigate to root (no dashboard implemented)
      navigate('/')
    } catch (err) {
      setError(err.message || 'Login failed')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    // component mounted
  }, [])

  return (
    <div className="max-w-md mx-auto mt-20 p-6 border rounded bg-white" style={{borderColor:'#cbd5e1'}}>
      <h2 className="text-2xl mb-4">Sign in</h2>
      <Alert message={error} />
      <form onSubmit={handleSubmit}>
        <FormInput label="Email" name="email" value={email} onChange={(e) => setEmail(e.target.value)} />
        <FormInput label="Password" name="password" type="password" value={password} onChange={(e) => setPassword(e.target.value)} />
        <div className="flex items-center justify-between">
          <Button type="submit" disabled={loading}>{loading ? 'Signing in...' : 'Sign in'}</Button>
          <button type="button" className="text-sm text-indigo-600" onClick={() => navigate('/auth/forgot-password')}>Forgot?</button>
        </div>
      </form>
      <div className="mt-4 text-sm">
        Don't have an account? <button className="text-indigo-600" onClick={() => navigate('/auth/register')}>Register</button>
      </div>
    </div>
  )
}
