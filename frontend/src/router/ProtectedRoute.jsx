import useAuth from '../context/useAuth'
import Router from './Router'
import { useEffect } from 'react'

export default function ProtectedRoute({ element, requireAuth = true }) {
  const { user } = useAuth()
  const { navigate } = Router.useRouter()

  useEffect(() => {
    if (requireAuth && (!user || !user.id)) {
      // navigate in effect to avoid calling during render
      navigate('/auth/login')
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [user])

  if (requireAuth && (!user || !user.id)) return null
  return element
}
