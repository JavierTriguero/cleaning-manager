import { useCallback, useEffect, useMemo, useState, type ReactNode } from 'react'
import { useQuery, useQueryClient } from '@tanstack/react-query'

import { fetchCurrentUser, login } from '@/api/auth'
import { setToken, setUnauthorizedHandler } from '@/api/client'
import { queryKeys } from '@/api/queryKeys'
import type { LoginRequest, User } from '@/api/types'
import { AuthContext, type AuthContextValue } from './authContext'

interface AuthProviderProps {
  children: ReactNode
  /** Token inicial; se lee del almacenamiento en `main.tsx`. */
  initialToken: string | null
}

/**
 * Mantiene la sesion. El token vive en localStorage para sobrevivir a una recarga, y al
 * arrancar se valida contra /api/auth/me: asi un token caducado se descarta antes de
 * pintar nada en lugar de fallar en la primera peticion real.
 */
export function AuthProvider({ children, initialToken }: AuthProviderProps) {
  const queryClient = useQueryClient()
  const [token, setTokenState] = useState<string | null>(initialToken)

  const signOut = useCallback(() => {
    setToken(null)
    setTokenState(null)
    queryClient.clear()
  }, [queryClient])

  // Un 401 en cualquier peticion significa que el token ya no sirve: cerramos sesion.
  useEffect(() => {
    setUnauthorizedHandler(signOut)
    return () => setUnauthorizedHandler(() => {})
  }, [signOut])

  const currentUser = useQuery({
    queryKey: queryKeys.currentUser,
    queryFn: ({ signal }) => fetchCurrentUser(signal),
    enabled: token !== null,
    retry: false,
    staleTime: Infinity,
  })

  // Si /auth/me falla por algo que no sea un 401 (token de otro entorno, por ejemplo),
  // el manejador de arriba no salta: descartamos igualmente la sesion.
  useEffect(() => {
    if (currentUser.isError) {
      signOut()
    }
  }, [currentUser.isError, signOut])

  const applySession = useCallback(
    (newToken: string, user: User) => {
      setToken(newToken)
      setTokenState(newToken)
      queryClient.setQueryData(queryKeys.currentUser, user)
    },
    [queryClient],
  )

  const signIn = useCallback(
    async (credentials: LoginRequest) => {
      const response = await login(credentials)
      applySession(response.token, response.user)
      return response.user
    },
    [applySession],
  )

  const value = useMemo<AuthContextValue>(
    () => ({
      user: currentUser.data ?? null,
      isAuthenticated: token !== null && currentUser.data !== undefined,
      isAdmin: currentUser.data?.roles.includes('ADMIN') ?? false,
      isLoading: token !== null && currentUser.isLoading,
      signIn,
      signOut,
    }),
    [currentUser.data, currentUser.isLoading, signIn, signOut, token],
  )

  return <AuthContext value={value}>{children}</AuthContext>
}
