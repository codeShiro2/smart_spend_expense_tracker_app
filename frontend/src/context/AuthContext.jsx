import { useState } from 'react'
import AuthContext from './context'

export default function AuthProvider({ children }) {
  const [user, setUser] = useState(null)

  const login = (userObj) => setUser(userObj)
  const logout = () => setUser(null)

  return (
    <AuthContext.Provider value={{ user, login, logout }}>
      {children}
    </AuthContext.Provider>
  )
}
