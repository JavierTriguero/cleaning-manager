import { createContext } from 'react'

import type { LoginRequest, User } from '@/api/types'

export interface AuthContextValue {
  user: User | null
  isAuthenticated: boolean
  isAdmin: boolean
  /** True mientras se valida el token guardado al arrancar la aplicacion. */
  isLoading: boolean
  signIn: (credentials: LoginRequest) => Promise<User>
  signOut: () => void
}

// El contexto vive en su propio modulo para que los ficheros .tsx solo exporten
// componentes y react-refresh pueda recargarlos en caliente.
export const AuthContext = createContext<AuthContextValue | null>(null)
