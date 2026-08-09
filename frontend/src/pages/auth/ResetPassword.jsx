import { useState } from 'react'
import { resetPassword } from '../../api/auth'
import FormInput from '../../components/FormInput'
import Button from '../../components/Button'
import Alert from '../../components/Alert'
import Router from '../../router/Router'

function useQuery() {
  return new URLSearchParams(window.location.search)
}

export default function ResetPassword() {
  const { navigate } = Router.useRouter()
  const q = useQuery()
  const otp = q.get('otp') || ''
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [confirmPassword, setConfirmPassword] = useState('')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  async function handleSubmit(e) {
    e.preventDefault()
    setError('')
    setSuccess('')
    if (!email || !password || !confirmPassword) {
      setError('All fields are required')
      return
    }
    if (password.length < 6) {
      setError('Password must be at least 6 characters')
      return
    }
    if (password !== confirmPassword) {
      setError('Passwords do not match')
      return
    }
    if (!otp) {
      setError('OTP query param is required')
      return
    }
    setLoading(true)
    try {
      await resetPassword(otp, { email, password, confirmPassword })
      setSuccess('Password reset successful. Please login.')
      navigate('/auth/login')
    } catch (err) {
      setError(err.message || 'Reset failed')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="max-w-md mx-auto mt-20 p-6 border rounded">
      <h2 className="text-2xl mb-4">Reset Password</h2>
      <Alert message={error} />
      <Alert message={success} type="success" />
      <form onSubmit={handleSubmit}>
        <FormInput label="Email" name="email" value={email} onChange={(e) => setEmail(e.target.value)} />
        <FormInput label="New Password" name="password" type="password" value={password} onChange={(e) => setPassword(e.target.value)} />
        <FormInput label="Confirm Password" name="confirmPassword" type="password" value={confirmPassword} onChange={(e) => setConfirmPassword(e.target.value)} />
        <div className="flex items-center justify-between">
          <Button type="submit" disabled={loading}>{loading ? 'Resetting...' : 'Reset Password'}</Button>
        </div>
      </form>
      <div className="mt-4 text-sm">
        <button className="text-indigo-600" onClick={() => navigate('/auth/login')}>Back to login</button>
      </div>
    </div>
  )
}
