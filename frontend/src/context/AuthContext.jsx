import { useState } from 'react'
import AuthContext from './context'

export default function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try {
      const raw = localStorage.getItem('ss_user')
      return raw ? JSON.parse(raw) : null
    } catch (e) {
      return null
    }
  })

  const login = (userObj) => {
    setUser(userObj)
    try { localStorage.setItem('ss_user', JSON.stringify(userObj)) } catch (e) {}
  }
  const logout = () => {
    setUser(null)
    try { localStorage.removeItem('ss_user') } catch (e) {}
  }

  return (
    <AuthContext.Provider value={{ user, login, logout }}>
      {children}
    </AuthContext.Provider>
  )
}
