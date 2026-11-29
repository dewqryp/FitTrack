
import {
  createContext,
  useContext,
  useEffect,
  useState,
  type ReactNode,
} from 'react'
import api from '../services/api'
import type {
  LoginRequest,
  LoginResponse,
  RegisterRequest,
  User,
} from '../types/auth'

interface AuthContextType {
  user: User | null
  isLoading: boolean
  login: (data: LoginRequest) => Promise<void>
  register: (data: RegisterRequest) => Promise<void>
  logout: () => void
}

const AuthContext = createContext<AuthContextType | undefined>(undefined)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null)
  const [isLoading, setIsLoading] = useState(true)

  useEffect(() => {
    const loadUser = async () => {
      const token = localStorage.getItem('accessToken')

      if (!token) {
        setIsLoading(false)
        return
      }

      try {
        const response = await api.get<User>('/users/me')
        setUser(response.data)
      } catch {
        localStorage.removeItem('accessToken')
        setUser(null)
      } finally {
        setIsLoading(false)
      }
    }

    void loadUser()
  }, [])

  const login = async (data: LoginRequest) => {
    const response = await api.post<LoginResponse>('/auth/login', data)

    localStorage.setItem('accessToken', response.data.accessToken)

    try {
      const userResponse = await api.get<User>('/users/me')
      setUser(userResponse.data)
    } catch (error) {
      localStorage.removeItem('accessToken')
      throw error
    }
  }

  const register = async (data: RegisterRequest) => {
    await api.post('/users', data)
  }

  const logout = () => {
    localStorage.removeItem('accessToken')
    setUser(null)
  }

  return (
    <AuthContext.Provider
      value={{ user, isLoading, login, register, logout }}
    >
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  const context = useContext(AuthContext)

  if (!context) {
    throw new Error('useAuth must be used within AuthProvider')
  }

  return context
}
