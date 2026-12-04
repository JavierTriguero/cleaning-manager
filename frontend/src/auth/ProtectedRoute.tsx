import { Navigate, Outlet, useLocation } from 'react-router-dom'

import { FullPageSpinner } from '@/components/FullPageSpinner'
import { useAuth } from './useAuth'

/**
 * Envuelve las rutas que exigen sesion. Guarda la ruta de origen en el state de la
 * navegacion para poder devolver al usuario ahi despues del login.
 */
export function ProtectedRoute() {
  const { isAuthenticated, isLoading } = useAuth()
  const location = useLocation()

  if (isLoading) {
    return <FullPageSpinner label="Comprobando la sesion..." />
  }

  if (!isAuthenticated) {
    return <Navigate to="/login" replace state={{ from: location.pathname }} />
  }

  return <Outlet />
}

/**
 * Rutas de oficina. Un operario que llegue aqui (un enlace antiguo, por ejemplo) va a su
 * propia pantalla. Es solo comodidad: quien protege los datos es el backend, que responde
 * 403 a cualquier llamada de oficina hecha con un token de operario.
 */
export function AdminRoute() {
  const { isAdmin } = useAuth()
  return isAdmin ? <Outlet /> : <Navigate to="/mi-jornada" replace />
}
