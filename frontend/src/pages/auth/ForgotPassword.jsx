import { useState } from 'react'
import { forgotPassword } from '../../api/auth'
import FormInput from '../../components/FormInput'
import Button from '../../components/Button'
import Alert from '../../components/Alert'
import Router from '../../router/Router'

export default function ForgotPassword() {
  const { navigate } = Router.useRouter()
  const [email, setEmail] = useState('')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  async function handleSubmit(e) {
    e.preventDefault()
    setError('')
    setSuccess('')
    if (!email) {
      setError('Email is required')
      return
    }
    setLoading(true)
    try {
      await forgotPassword(email)
      setSuccess('If the email exists, an OTP was sent for password reset')
      navigate(`/auth/verify-otp?email=${encodeURIComponent(email)}&purpose=RESET_PASSWORD`)
    } catch (err) {
      setError(err.message || 'Request failed')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="max-w-md mx-auto mt-20 p-6 border rounded">
      <h2 className="text-2xl mb-4">Forgot Password</h2>
      <Alert message={error} />
      <Alert message={success} type="success" />
      <form onSubmit={handleSubmit}>
        <FormInput label="Email" name="email" value={email} onChange={(e) => setEmail(e.target.value)} />
        <div className="flex items-center justify-between">
          <Button type="submit" disabled={loading}>{loading ? 'Sending...' : 'Send OTP'}</Button>
        </div>
      </form>
      <div className="mt-4 text-sm">
        <button className="text-indigo-600" onClick={() => navigate('/auth/login')}>Back to login</button>
      </div>
    </div>
  )
}
