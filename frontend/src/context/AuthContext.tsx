import { createContext, useContext, useState, useCallback, useEffect, type ReactNode } from 'react'
import { getToken, setToken, removeToken, parseJwt } from '@/lib/auth'

interface AuthContextType {
  token: string | null
  username: string | null
  role: string | null
  isAuthenticated: boolean
  isLoading: boolean
  login: (username: string, password: string) => Promise<void>
  logout: () => void
}

const AuthContext = createContext<AuthContextType | null>(null)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [token, setTokenState] = useState<string | null>(null)
  const [username, setUsername] = useState<string | null>(null)
  const [role, setRole] = useState<string | null>(null)
  const [isLoading, setIsLoading] = useState(true)

  useEffect(() => {
    const stored = getToken()
    if (stored) {
      const decoded = parseJwt(stored)
      if (decoded) {
        setTokenState(stored)
        setUsername(decoded.sub)
        setRole(decoded.role)
      } else {
        removeToken()
      }
    }
    setIsLoading(false)
  }, [])

  const login = useCallback(async (username: string, password: string) => {
    const response = await fetch('/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username, password }),
    })

    if (!response.ok) {
      const error = await response.json()
      throw new Error(error.error || 'Falha na autenticação')
    }

    const data = await response.json()
    const jwtToken = data.token

    setToken(jwtToken)
    setTokenState(jwtToken)

    const decoded = parseJwt(jwtToken)
    if (decoded) {
      setUsername(decoded.sub)
      setRole(decoded.role)
    }
  }, [])

  const logout = useCallback(() => {
    removeToken()
    setTokenState(null)
    setUsername(null)
    setRole(null)
  }, [])

  return (
    <AuthContext.Provider
      value={{
        token,
        username,
        role,
        isAuthenticated: !!token,
        isLoading,
        login,
        logout,
      }}
    >
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth must be used within AuthProvider')
  return ctx
}
