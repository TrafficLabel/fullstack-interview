import { createContext, useContext, useState, useEffect, ReactNode } from 'react'
import client from '../api/client'

interface AuthCtx {
  user: { email: string } | null
  login: (email: string, password: string) => Promise<void>
  logout: () => Promise<void>
  loading: boolean
}

const AuthContext = createContext<AuthCtx>(null!)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<{ email: string } | null>(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    client.get('/api/auth/me').then(r => setUser(r.data)).catch(() => setUser(null)).finally(() => setLoading(false))
  }, [])

  const login = async (email: string, password: string) => {
    const r = await client.post('/api/auth/login', { email, password })
    setUser(r.data)
  }

  const logout = async () => {
    await client.post('/api/auth/logout')
    setUser(null)
  }

  return <AuthContext.Provider value={{ user, login, logout, loading }}>{children}</AuthContext.Provider>
}

export const useAuth = () => useContext(AuthContext)
