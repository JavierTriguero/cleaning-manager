import { useState, type FormEvent } from 'react'
import { Navigate, useLocation, useNavigate } from 'react-router-dom'

import { useAuth } from '@/auth/useAuth'
import { TextField } from '@/components/TextField'
import { errorMessage, fieldErrorsOf } from '@/lib/errors'
import { ui } from '@/lib/ui'

export function LoginPage() {
  const { signIn, isAuthenticated } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()

  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [pending, setPending] = useState(false)
  const [error, setError] = useState<unknown>(null)

  // La ruta que pedia sesion, guardada por ProtectedRoute.
  const from = (location.state as { from?: string } | null)?.from ?? '/'

  if (isAuthenticated) {
    return <Navigate to={from} replace />
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setPending(true)
    setError(null)
    try {
      await signIn({ username, password })
      navigate(from, { replace: true })
    } catch (caught) {
      setError(caught)
    } finally {
      setPending(false)
    }
  }

  const fieldErrors = fieldErrorsOf(error)

  return (
    <div className="flex min-h-screen items-center justify-center bg-slate-50 px-4 dark:bg-slate-950">
      <div className="w-full max-w-sm">
        <div className="mb-6 text-center">
          <div className="mx-auto mb-3 flex size-12 items-center justify-center rounded-xl bg-brand text-2xl text-white">
            ✦
          </div>
          <h1 className="text-xl font-semibold text-slate-900 dark:text-slate-100">Gestion de limpiezas</h1>
        </div>

        <div className={ui.card}>
          <form onSubmit={handleSubmit} className="flex flex-col gap-4">
            <TextField
              label="Usuario"
              name="username"
              autoComplete="username"
              autoCapitalize="none"
              required
              value={username}
              error={fieldErrors.username}
              onChange={(event) => setUsername(event.target.value)}
            />
            <TextField
              label="Contrasena"
              type="password"
              name="password"
              autoComplete="current-password"
              required
              value={password}
              error={fieldErrors.password}
              onChange={(event) => setPassword(event.target.value)}
            />

            {error !== null && Object.keys(fieldErrors).length === 0 && (
              <p role="alert" className="text-sm text-red-600 dark:text-red-400">
                {errorMessage(error)}
              </p>
            )}

            <button type="submit" disabled={pending} className={ui.btnPrimary}>
              {pending ? 'Entrando...' : 'Entrar'}
            </button>
          </form>
        </div>

        <p className="mt-4 text-center text-sm text-slate-500 dark:text-slate-400">
          Si no tienes usuario o has olvidado la contrasena, pidela en la oficina.
        </p>
      </div>
    </div>
  )
}
