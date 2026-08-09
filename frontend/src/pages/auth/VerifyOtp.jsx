import { useState } from 'react'
import { verifyOtp, resendOtp } from '../../api/auth'
import FormInput from '../../components/FormInput'
import Button from '../../components/Button'
import Alert from '../../components/Alert'
import Router from '../../router/Router'

function useQuery() {
  return new URLSearchParams(window.location.search)
}

export default function VerifyOtp() {
  const { navigate } = Router.useRouter()
  const q = useQuery()
  const preEmail = q.get('email') || ''
  const prePurpose = q.get('purpose') || 'REGISTER'
  const [email, setEmail] = useState(preEmail)
  const [code, setCode] = useState('')
  const [purpose, setPurpose] = useState(prePurpose)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')


  async function handleSubmit(e) {
    e.preventDefault()
    setError('')
    setSuccess('')
    if (!email || !code) {
      setError('Email and code are required')
      return
    }
    if (!/^\d{6}$/.test(code)) {
      setError('Code must be exactly 6 digits')
      return
    }
    if (!(purpose === 'REGISTER' || purpose === 'RESET_PASSWORD')) {
      setError('Invalid purpose')
      return
    }
    setLoading(true)
    try {
      await verifyOtp({ email, code, purpose })
      setSuccess('Verification successful')
      // On REGISTER, user may be logged in — but do not assume tokens
      navigate('/')
    } catch (err) {
      setError(err.message || 'Verification failed')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="max-w-md mx-auto mt-20 p-6 border rounded">
      <h2 className="text-2xl mb-4">Verify OTP</h2>
      <Alert message={error} />
      <Alert message={success} type="success" />
      <form onSubmit={handleSubmit}>
        <FormInput label="Email" name="email" value={email} onChange={(e) => setEmail(e.target.value)} />
        <FormInput label="Code" name="code" value={code} onChange={(e) => setCode(e.target.value)} placeholder="6-digit code" />
        <div className="mb-4">
          <div className="text-sm mb-1">Purpose</div>
          <select value={purpose} onChange={(e) => setPurpose(e.target.value)} className="w-full px-3 py-2 border rounded">
            <option value="REGISTER">REGISTER</option>
            <option value="RESET_PASSWORD">RESET_PASSWORD</option>
          </select>
        </div>
        <div className="flex items-center justify-between">
          <Button type="submit" disabled={loading}>{loading ? 'Verifying...' : 'Verify'}</Button>
          <button
            type="button"
            className="text-sm text-indigo-600"
            onClick={async () => {
              setError('')
              setSuccess('')
              try {
                await resendOtp(email, purpose)
                setSuccess('OTP resent')
              } catch (err) {
                setError(err.message || 'Failed to resend OTP')
              }
            }}
          >
            Resend OTP
          </button>
        </div>
      </form>
      <div className="mt-4 text-sm">
        <button className="text-indigo-600" onClick={() => navigate('/auth/login')}>Back to login</button>
      </div>
    </div>
  )
}
